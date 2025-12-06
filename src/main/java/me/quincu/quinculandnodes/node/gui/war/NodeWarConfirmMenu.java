package me.quincu.quinculandnodes.node.gui.war;

import de.tr7zw.nbtapi.NBTItem;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.IB;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.war.WarEntity;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

public class NodeWarConfirmMenu extends Menu {
    @Override
    public String name() {
        return "nodeWarConfirm";
    }

    @Override //data = attacker:defender
    public Inventory open(Player player, String data) {
        Inventory inv = Bukkit.createInventory(player, 45, StringUtil.color("&4&lWAR DECLARATION"));
        String[] d = data.split(":");
        WarEntity attacking = WarEntity.fromString(d[0]);
        Node defending = QuincuLandNodes.t.getNodeManager().getNode(d[1]);

        inv.setItem(20, accept(attacking, defending));
        inv.setItem(24, deny());

        return inv;
    }

    private ItemStack accept(WarEntity attacker, Node defender){
        String title = StringUtil.color("&a&lCONFIRM DECLARATION");

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&b&lDefender&f: " + defender.getName()));
        lore.add(StringUtil.color("&c&lAttacker&f: " + attacker.getName()));
        lore.add(" ");
        String prepTime = "&524 Hours";
        if (QuincuLandNodes.t.getNodeManager().getWarManager().isWeekend()){
            prepTime = "&590 Minutes";
        }
        lore.add("&fPrep. Time: " + prepTime);

        ItemStack it = new IB(Material.EMERALD_BLOCK, title, lore, ItemFlag.HIDE_ATTRIBUTES).b(1);
        NBTItem nbtItem = new NBTItem(it);

        nbtItem.setString("GuiAction", "confirmWar");
        nbtItem.setString("attacker", attacker.toString());
        nbtItem.setString("defender", defender.getName().toLowerCase());

        return nbtItem.getItem();
    }

    private ItemStack deny(){
        return addActionNBT(new IB(Material.REDSTONE_BLOCK, StringUtil.color("&c&lDENY DECLARATION"), new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(1), "denyWar");
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        return view.getTitle().contains("WAR DECLARATION");
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        HashMap<String, Consumer<Player>> actions = new HashMap<>();

        actions.put("denyWar", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                player.sendMessage(ChatColor.RED + "You have denied the war declaration!");
                player.closeInventory();
            }
        });

        actions.put("confirmWar", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                NBTItem nbtItem = new NBTItem(clicked);
                WarEntity attacker = WarEntity.fromString(nbtItem.getString("attacker"));
                Node defender = QuincuLandNodes.t.getNodeManager().getNode(nbtItem.getString("defender"));

                QuincuLandNodes.t.getNodeManager().getWarManager().declareWar(attacker, defender, null);

                player.sendMessage(ChatColor.GREEN + "Confirmed war declaration!");
                player.closeInventory();
            }
        });

        return actions;
    }

    @Override
    public Consumer<Player> onClose() {
        return null;
    }
}
