package me.quincu.quinculandnodes.node.war.listeners;

import de.tr7zw.nbtapi.NBTItem;
import me.angeschossen.lands.api.land.Land;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.discord.DiscordWebhook;
import me.quincu.quinculandnodes.node.war.*;
import me.quincu.quinculandnodes.node.war.cap.CapturePoint;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.lushplugins.chatcolorhandler.ChatColorHandler;

import java.util.ArrayList;
import java.util.List;

public class CapListener implements Listener {

    private WarManager warManager;
    private ArrayList<Material> acceptable;
    private ArrayList<Location> recentlyPlaced;

    public CapListener(WarManager warManager){
        this.warManager = warManager;
        this.acceptable = new ArrayList<>();
        this.recentlyPlaced= new ArrayList<>();

        this.acceptable.add(Material.AIR);
        this.acceptable.add(Material.WATER);
        this.acceptable.add(Material.POPPY);
        this.acceptable.add(Material.DANDELION);
        this.acceptable.add(Material.SUNFLOWER);
        this.acceptable.add(Material.SHORT_GRASS);
        this.acceptable.add(Material.TALL_GRASS);
        this.acceptable.add(Material.SNOW);
        this.acceptable.add(Material.SEAGRASS);
        this.acceptable.add(Material.TALL_SEAGRASS);
        this.acceptable.add(Material.VINE);
        this.acceptable.add(Material.KELP_PLANT);
        this.acceptable.add(Material.KELP);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlaceTwo(BlockPlaceEvent event){
        if (event.isCancelled()) return;

        recentlyPlaced.add(event.getBlockPlaced().getLocation());

        Bukkit.getScheduler().runTaskLater(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                recentlyPlaced.remove(event.getBlockPlaced().getLocation());
            }
        }, 160L);
    }

    private CapturePoint getCap(Location loc){
        CapturePoint identified = null;

        for (NodeWar nw : warManager.getActiveWars()){
            for (CapturePoint cp : nw.getCapturePoints()){
                if (cp.isInCap(loc)) {
                    identified = cp;
                    break;
                }
            }
        }

        return identified;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onMine(BlockBreakEvent event){
        if (event.isCancelled()) return;
        Location l = event.getBlock().getLocation();
        CapturePoint cp = getCap(l);
        if (cp == null) return;
        event.setCancelled(true);
        if (event.getBlock().getType() != Material.BEACON) {
            event.getPlayer().sendMessage(ChatColor.RED + "You must mine the beacon to mine a capture flag for points!");
            return;
        }
        if (cp.getWar() == null) {
            cp.mine();
            return;
        }
        WarTeam playerTeam = cp.getWar().getTeam(event.getPlayer());
        if (playerTeam == cp.getWarTeam() || playerTeam == WarTeam.NONE){
            event.getPlayer().sendMessage(ChatColor.RED + "You cannot mine your own team's cap. You can blow it up still though.");
            return;
        }

        event.getPlayer().sendMessage(ChatColor.RED + "Mining capture flags has been disabled temporarily due to a freecam glitch. Please use tnt.");
        return;

        //for (Player player : Bukkit.getOnlinePlayers()){
        //    if (player.isOp()){
        //        player.sendMessage(ChatColor.GREEN + "Capture flag mined by " + event.getPlayer().getName());
        //    }
        //}
        //cp.mine();
        //sendDiscordMine(playerTeam, cp.getWar());
    }

    private void sendDiscordMine(WarTeam warTeam, NodeWar nodeWar){
        Bukkit.getScheduler().runTaskAsynchronously(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                if (nodeWar != null) {
                    DiscordWebhook.EmbedObject embedObject = new DiscordWebhook.EmbedObject();
                    embedObject.setColor(java.awt.Color.YELLOW);
                    embedObject.setTitle("Nodes War Score Update");
                    embedObject.setDescription(warTeam.toString() + " has just mined an enemy capture flag and acquired " + WarStats.MINE_POINTS + " pts!");
                    embedObject.addField("War", nodeWar.getAttacker().getName() + " vs. " + nodeWar.getDefender().getName(), false);
                    embedObject.addField("Attackers Score", nodeWar.getWarStats().getAttackerPoints() + "/40", false);
                    embedObject.addField("Defenders Score", nodeWar.getWarStats().getDefenderPoints() + "/40", false);

                    QuincuLandNodes.t.getDiscordManager().sendMessage(null, embedObject);
                }
            }
        });
    }

    //@EventHandler
    //public void onExplode(EntityExplodeEvent event){
    //    if (event.isCancelled()) return;
    //    CapturePoint cp = null;
    //    Location redGlass = null;
    //    for (Block b : event.blockList()){
    //        if (getCap(b.getLocation()) != null){
    //            event.setCancelled(true);
    //            if (b.getType() != Material.RED_STAINED_GLASS_PANE) {
    //                cp = getCap(b.getLocation());
    //                break;
    //            }else {
    //                if (getCap(b.getLocation()) != null){
    //                    redGlass = b.getLocation();
    //                }
    //            }
    //        }
    //    }
    //    if (cp == null && redGlass != null){
    //        for (Block b : event.blockList()){
    //            if (b.getLocation().equals(redGlass)) continue;
    //            if (b.getType() != Material.TNT) {
    //                b.setType(Material.AIR);
    //            }else {
    //                b.setType(Material.AIR);
    //                TNTPrimed tntPrimed = (TNTPrimed) b.getWorld().spawnEntity(b.getLocation(), EntityType.TNT);
    //                tntPrimed.setFuseTicks(25);
    //            }
    //        }
    //        redGlass.getWorld().spawnParticle(Particle.EXPLOSION, redGlass, 5);
    //        redGlass.getWorld().playSound(redGlass, Sound.ENTITY_GENERIC_EXPLODE, 5.0f, 1.0f);
    //        return;
    //    }
    //    if (cp != null) cp.blown();
    //}

    //new listener only breaks cap when beacon is blown
    @EventHandler
    public void onExplodeNew(EntityExplodeEvent event){
        if (event.isCancelled()) return;
        CapturePoint cp = null;
        boolean beacon = false;

        for (Block b : event.blockList()){
            if (getCap(b.getLocation()) != null){
                cp = getCap(b.getLocation());
                if (b.getType() == Material.BEACON){
                    beacon = true;
                    break;
                }
            }
        }

        if (cp != null && !beacon){
            event.setCancelled(true);
            for (Block b : event.blockList()){
                if (getCap(b.getLocation()) != null) continue;
                if (b.getType() != Material.TNT) {
                    b.setType(Material.AIR);
                }else {
                    b.setType(Material.AIR);
                    TNTPrimed tntPrimed = (TNTPrimed) b.getWorld().spawnEntity(b.getLocation(), EntityType.TNT);
                    tntPrimed.setFuseTicks(25);
                }
            }
            event.getEntity().getLocation().getWorld().spawnParticle(Particle.EXPLOSION,  event.getEntity().getLocation(), 5);
            event.getEntity().getLocation().getWorld().playSound( event.getEntity().getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 5.0f, 1.0f);
            return;
        }

        if (cp != null) {
            event.setCancelled(true);
            cp.blown();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent event){
        if (event.isCancelled()) return;
        if (event.getClickedBlock() == null) return;
        if (event.getClickedBlock().getType() != Material.BEACON) return;
        if (event.getAction().isLeftClick()) return;
        if (getCap(event.getClickedBlock().getLocation()) != null){
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;
        if (event.getBlock().getType() != Material.BEACON) return;
        ItemStack item = event.getItemInHand();
        NBTItem nbtItem = new NBTItem(item);

        if (!nbtItem.hasTag("nodesCap")) return;
        if (!nbtItem.getBoolean("nodesCap")) return;

        event.setCancelled(true);

        Player player = event.getPlayer();

        Chunk c = event.getBlock().getChunk();

        NodeWar nodeWar = null;

        Land potentialLand = QuincuLandNodes.t.getLands().getLandByChunk(player.getWorld(), c.getX(), c.getZ());
        if (potentialLand != null) {
            if (warManager.isLandAtWar(potentialLand)) {
                for (NodeWar nw : warManager.getActiveWars()) {
                    if (nw.getAttacker().getType() == WarEntity.Type.LAND) {
                        if (nw.getAttacker().getLand().getName().equalsIgnoreCase(potentialLand.getName())) {
                            nodeWar = nw;
                            break;
                        }
                    }
                }
            }
        }
        if (nodeWar == null) {
            int[] chunkArr = new int[]{c.getX(), c.getZ()};
            for (NodeWar nw : warManager.getActiveWars()) {
                if (nw.getAttacker().getType() == WarEntity.Type.NODE) {
                    if (nw.getAttacker().getNode().isClaimed(new ChunkCoords(chunkArr[0], chunkArr[1]))) {
                        nodeWar = nw;
                        break;
                    }
                }

                if (nw.getDefender().isClaimed(new ChunkCoords(chunkArr[0], chunkArr[1]))) {
                    nodeWar = nw;
                    break;
                }
            }
        }

        if (nodeWar == null) {
            player.sendMessage(ChatColor.RED + "You can't place a cap in the wilderness or uninvolved nodes/lands!");
            return;
        }

        if (nodeWar.getPhase() != NodeWar.Phase.FIGHTING) { // can't place in overtime!
            player.sendMessage(ChatColor.RED + "You can place a cap once the fighting phase has begun! (And not in OVERTIME)");
            return;
        }

        if (event.getBlock().getLocation().getBlockY() < 55) {
            player.sendMessage(ChatColor.RED + "You must place a cap at Y level 55 or higher!");
            return;
        }

        WarTeam warTeam = nodeWar.getTeam(player);

        if (warTeam == WarTeam.NONE) {
            player.sendMessage(ChatColor.RED + "You can't place a cap because you aren't in this war!");
            return;
        }

        if (isCapInChunk(c.getX(), c.getZ())) {
            player.sendMessage(ChatColor.RED + "There already is a capture point in this chunk!");
            return;
        }

        WarTeam chunkTeam = nodeWar.getTeam(c);
        if (chunkTeam == warTeam) {
            player.sendMessage(ChatColor.RED + "You can't place a cap against your own team!");
            return;
        }

        if (nodeWar.hasMaxCaps(warTeam)) {
            player.sendMessage(ChatColor.RED + "Your team has the max caps already placed! (" + WarStats.MAX_CAPS + ")");
            return;
        }

        Location l = event.getBlock().getLocation().clone();
        Location[] checks = new Location[]{
                l.clone().add(1, 0, 1),
                l.clone().add(1, 0, -1),
                l.clone().add(-1, 0, 1),
                l.clone().add(-1, 0, -1),
                l.clone().add(1, 0, 0),
                l.clone().add(0, 0, 1),
                l.clone().add(-1, 0, 0),
                l.clone().add(0, 0, -1),
                l.clone().add(0, 1, 0),
                l.clone().add(0, 2, 0),
        };

        for (int i = 0; i < 4; i++) {
            Chunk c2 = checks[i].getChunk();
            if (c2.getX() != c.getX() || c2.getZ() != c.getZ()) {
                player.sendMessage(ChatColor.RED + "You must place the cap so that all iron blocks are in the same chunk!");
                return;
            }
        }

        for (int i = 0; i < checks.length; i++) {
            Location get = checks[i];
            if (!acceptable.contains(get.getBlock().getType())) {
                player.sendMessage(ChatColor.RED + "There is not enough space for this cap!");
                return;
            }
        }

        WarEntity placedIn;
        if (warTeam == WarTeam.ATTACKER) {
            placedIn = new WarEntity(WarEntity.Type.NODE, null, nodeWar.getDefender());
        } else {
            placedIn = nodeWar.getAttacker();
        }

        boolean hasWilderness = false;

        ChunkCoords[] chunkCoordsArr = new ChunkCoords[]{
                new ChunkCoords(c.getX() + 1, c.getZ()),
                new ChunkCoords(c.getX() - 1, c.getZ()),
                new ChunkCoords(c.getX(), c.getZ() + 1),
                new ChunkCoords(c.getX(), c.getZ() - 1),
        };

        for (ChunkCoords chunkCoords : chunkCoordsArr) {
            if (!placedIn.isClaimed(chunkCoords)) {
                hasWilderness = true;
                break;
            }
        }

        if (!hasWilderness) {
            player.sendMessage(ChatColor.RED + "You must place a cap in the outskirts of the land/node!");
            return;
        }

        long lastCap = nodeWar.getLastCap(warTeam);
        long nextCap = lastCap + WarStats.CAP_COOLDOWN_MS;
        if (System.currentTimeMillis() < nextCap){
            long seconds = (nextCap - System.currentTimeMillis()) / 1000L;
            int s = (int) seconds;
            event.getPlayer().sendMessage(ChatColor.RED + "Your team is on cap cooldown for " + s + " seconds!");
            return;
        }

        Location check1 = event.getBlock().getLocation().clone().add(0, -1, 0);
        Location check2 = event.getBlock().getLocation().clone().add(0, -2, 0);

        List<String[]> list1 = QuincuLandNodes.t.coreProtectAPI.blockLookup(check1.getBlock(), 7200);
        List<String[]> list2 = QuincuLandNodes.t.coreProtectAPI.blockLookup(check2.getBlock(), 7200);

        long start = nodeWar.getStartMilli();

        boolean list1legal = true;
        for (String[] log : list1) {
            Long time = Long.parseLong(log[0]);
            time = time * 1000;
            if (time > start) {
                list1legal = false;
                break;
            }
        }

        boolean list2legal = true;
        for (String[] log : list2) {
            Long time = Long.parseLong(log[0]);
            time = time * 1000;
            if (time > start) {
                list2legal = false;
                break;
            }
        }

        for (Location l2 : recentlyPlaced){
            if (l2.equals(check1)) {
                list1legal = false;
            }
            if (l2.equals(check2)){
                list2legal = false;
            }
        }

        if (check2.getBlock().getType() == Material.AIR || check2.getBlock().getType() == Material.AIR) {
            list2legal = false;
        }

        if (!list1legal && !list2legal) {
            player.sendMessage(ChatColor.RED + "This would be an illegal sky cap!");
            return;
        }


        CapturePoint cp = new CapturePoint(l.clone().add(0, 1, 0), warTeam, nodeWar.getId(), System.currentTimeMillis(), 4);
        nodeWar.addCapturePoint(cp);

        item.setAmount(item.getAmount() - 1);
    }

    private boolean isCapInChunk(int x, int z){
        for (NodeWar nodeWar : warManager.getActiveWars()){
            for (CapturePoint cp : nodeWar.getCapturePoints()){
                if (cp.getBeaconChunk().getX() == x && cp.getBeaconChunk().getZ() == z) return true;
            }
        }
        return false;
    }

}
