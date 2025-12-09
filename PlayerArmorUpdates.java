package me.nexarisPaperCombat.armor;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import com.mojang.datafixers.util.Pair;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import me.angeschossen.lands.api.events.war.WarDeclareEvent;
import me.angeschossen.lands.api.events.war.WarStartEvent;
import me.angeschossen.lands.api.land.Land;
import me.angeschossen.lands.api.war.War;
import me.angeschossen.lands.api.war.enums.WarTeam;
import me.nexarisPaperCombat.VercorsPaperCombat;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.profiling.jfr.event.PacketSentEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.bukkit.*;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PlayerArmorUpdates implements Listener {

    private ArrayList<Player> viewingModified;

    public PlayerArmorUpdates(){
        this.viewingModified = new ArrayList<>();
        Bukkit.getScheduler().scheduleSyncRepeatingTask(VercorsPaperCombat.i, new Runnable() {
            @Override
            public void run() {
                //if (!VercorsPaperCombat.isWarActive()) return;
                for (Player player : Bukkit.getOnlinePlayers()){
                    updateView(player, true);
                }
            }
        },4L, 4L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(PlayerLoginEvent event){
        Chunk c = event.getPlayer().getLocation().getChunk();
        int z = c.getZ();
        int x = c.getX();
        World world = event.getPlayer().getLocation().getWorld();

        Land land = VercorsPaperCombat.i.getLandsIntegration().getLandByChunk(world,x,z);
        if (land == null) return;
        if (land.getWar() == null) return;

        viewingModified.add(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event){
        Player player = event.getPlayer();
        viewingModified.remove(player);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event){
        Player player = event.getPlayer();
        Channel channel = ((CraftPlayer) player).getHandle().connection.connection.channel;
        channel.pipeline().addBefore("packet_handler", "equipment_interceptor", new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {

                if (msg instanceof ClientboundAddEntityPacket packet){
                    updateView(player, viewingModified.contains(player));
                }

                if (!(msg instanceof ClientboundSetEquipmentPacket packet)) {
                    super.write(ctx, msg, promise);
                    return;
                }

                if (!viewingModified.contains(player)) {
                    super.write(ctx, msg, promise);
                    return;
                }

                // Filter only armor slots (helmet, chestplate, leggings, boots)
                List<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>> armorSlots = packet.getSlots().stream()
                        .filter(pair -> pair.getFirst() != EquipmentSlot.MAINHAND && pair.getFirst() != EquipmentSlot.OFFHAND)
                        .toList();

                boolean allLeatherSlots = armorSlots.size() == 4 && armorSlots.stream().allMatch(pair -> {
                    net.minecraft.world.item.ItemStack item = pair.getSecond();
                    return item != null && !item.isEmpty() && (
                            item.is(Items.LEATHER_HELMET) ||
                                    item.is(Items.LEATHER_CHESTPLATE) ||
                                    item.is(Items.LEATHER_LEGGINGS) ||
                                    item.is(Items.LEATHER_BOOTS)
                    );
                });

                if (allLeatherSlots) {
                    // This is your manually sent red leather packet, allow it
                    super.write(ctx, msg, promise);
                    return;
                }

                // Otherwise, block the packet
                promise.setSuccess();

                List<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>> handSlots = packet.getSlots().stream()
                        .filter(pair -> pair.getFirst() == EquipmentSlot.MAINHAND || pair.getFirst() == EquipmentSlot.OFFHAND)
                        .toList();

                if (!handSlots.isEmpty()) {
                    ClientboundSetEquipmentPacket handsOnlyPacket =
                            new ClientboundSetEquipmentPacket(packet.getEntity(), handSlots);

                    ctx.write(handsOnlyPacket, ctx.voidPromise());
                }
            }
        });
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack cursor = event.getCursor(); // Item being held with mouse
        ItemStack current = event.getCurrentItem(); // Item in the clicked slot

        // Prevent shift-clicking leather armor into armor slots
        if (event.isShiftClick() && current != null && isLeatherArmor(current.getType())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You cannot wear leather armor!");
            return;
        }

        // Prevent placing leather armor into armor slots via mouse
        if (event.getSlotType() == InventoryType.SlotType.ARMOR && cursor != null && isLeatherArmor(cursor.getType())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You cannot wear leather armor!");
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Prevent right-click equipping leather armor from hand
        if (event.getItem() != null && isLeatherArmor(event.getItem().getType())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "You cannot wear leather armor!");
        }
    }

    private boolean isLeatherArmor(Material type) {
        return type.name().startsWith("LEATHER_");
    }

    @EventHandler
    public void onWarStart(WarStartEvent event){
        War w = event.getWar();
        Bukkit.getScheduler().runTaskLater(VercorsPaperCombat.i, new Runnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()){
                    if (isInsideWarClaim(p, w)){
                        viewingModified.add(p);
                        updateView(p, true);
                    }
                }
            }
        }, 3L);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event){
        Player player = event.getPlayer();
        if (viewingModified.contains(event.getPlayer())){
            if (getWarClaim(player) == null || getWarClaim(player).getWar() == null){
                viewingModified.remove(player);
                updateView(player, false);
            }
        }else {
            if (getWarClaim(player) != null && getWarClaim(player).getWar() != null){
                viewingModified.add(player);
                updateView(player, true);
            }
        }
    }

    public static boolean isInsideWarClaim(Player person, War war){
        Chunk c = person.getLocation().getChunk();
        World w = c.getWorld();

        Land l = VercorsPaperCombat.i.getLandsIntegration().getLandByChunk(w,c.getX(),c.getZ());
        if (l == null) return false;
        return l.getName().equalsIgnoreCase(war.getDefender().getName()) || l.getName().equalsIgnoreCase(war.getAttacker().getName());
    }

    public static Land getWarClaim(Player person){
        Chunk c = person.getLocation().getChunk();
        World w = c.getWorld();

        Land l = VercorsPaperCombat.i.getLandsIntegration().getLandByChunk(w,c.getX(),c.getZ());
        return l;
    }

    public static void updateView(Player viewer, boolean modified){
        List<Player> toModify = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()){
            if (p.getName().equalsIgnoreCase(viewer.getName())) continue;
            toModify.add(p);
        }

        if (modified){
            Land land = getWarClaim(viewer);
            if (land == null){
                updateView(viewer, false);
                return;
            }
            War war = land.getWar();
            if (war == null){
                updateView(viewer, false);
                return;
            }
            for (Player other : toModify){
                if (war.getTeam(VercorsPaperCombat.i.getLandsIntegration().getLandPlayer(other.getUniqueId())) == WarTeam.NEUTRAL) continue;

                if (war.getTeam(VercorsPaperCombat.i.getLandsIntegration().getLandPlayer(other.getUniqueId())) == war.getTeam(VercorsPaperCombat.i.getLandsIntegration().getLandPlayer(viewer.getUniqueId()))){
                    PlayerArmorUtil.sendAllyPacket(viewer, other);
                }else {
                    PlayerArmorUtil.sendEnemyPacket(viewer, other);
                }
            }
        }else {
            for (Player other : toModify){
                PlayerArmorUtil.updateNormal(viewer, other);
            }
        }
        //
    }


}
