package me.quincu.quinculandnodes.node.gui;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.IB;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.node.Node;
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
import java.util.UUID;
import java.util.function.Consumer;

public class NodeInfoMenu extends Menu {

    @Override
    public String name() {
        return "nodeInfo";
    }

    @Override
    public Inventory open(Player player, String data) {
        Node n = QuincuLandNodes.t.getNodeManager().getNode(data);
        Inventory inv = Bukkit.createInventory(player, 45, ChatColor.translateAlternateColorCodes('&', "&9Node Info &2" + n.getName()));

        String title = StringUtil.color("&9Node Info");

        List<String> list = new ArrayList<>();
        list.add(StringUtil.color("&7"));
        list.add(StringUtil.color("&4Owner &f" + n.getOwnerUsername()));
        list.add(StringUtil.color("&6Reward &f" + n.getNodePayout().getAmount() + "x " + n.getNodePayout().getMaterial().toString()));
        list.add(StringUtil.color("&cNext War &f" + n.getNextWar()));
        if (n.getNodeEffect() != null){
            int level = n.getNodeEffect().getAmplifier() + 1;
            String effect = "&f" + n.getNodeEffect().getPotionEffectType().getName() + " " + level;
            list.add(StringUtil.color("&5Effect " + effect));
        }
        list.add(StringUtil.color("&aChunks &f") + n.getChunks().size());
        list.add(StringUtil.color("&eMembers &f" + n.getPlayers().size()));
        for (UUID u : n.getPlayers()){
            Node.Rank r = n.getRank(u);
            list.add(StringUtil.color("  " +  r.getDisplay() + "&7 " + Bukkit.getOfflinePlayer(u).getName()));
        }

        inv.setItem(22, new IB(Material.PAPER, title, list, ItemFlag.HIDE_ATTRIBUTES).b(1));

        return inv;
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        if (view == null) return false;
        return view.getTitle().contains(StringUtil.color("&9Node Info "));
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        return new HashMap<>();
    }

    @Override
    public Consumer<Player> onClose() {
        return null;
    }
}
