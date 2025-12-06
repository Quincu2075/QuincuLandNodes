package me.quincu.quinculandnodes.node.gui;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class NodePlayerMenu extends Menu {
    @Override
    public String name() {
        return "nodePlayer";
    }

    @Override
    public Inventory open(Player player, String data) {
        Inventory inv = Bukkit.createInventory(player, 45, StringUtil.color("&9Node&f-&ePlayer &f" + Bukkit.getOfflinePlayer(UUID.fromString(data)).getName()));
        inv.setItem(22, get(UUID.fromString(data)));
        return inv;
    }

    private ItemStack get(UUID playerViewed){
        String title = StringUtil.color("&8" + Bukkit.getOfflinePlayer(playerViewed).getName());

        List<String> list = new ArrayList<>();
        list.add(StringUtil.color("&7 "));
        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            if (n.getRank(playerViewed) == Node.Rank.NONE) continue;
            list.add(StringUtil.color("&7" + n.getName() + "&f - " + n.getRank(playerViewed).getDisplay()));
        }
        if (list.size() == 1){
            list.add(StringUtil.color("&cNone"));
        }

        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) item.getItemMeta();
        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(playerViewed));
        skullMeta.setDisplayName(title);
        skullMeta.setLore(list);
        skullMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(skullMeta);
        return item;
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        return view.getTitle().startsWith(StringUtil.color("&9Node&f-&ePlayer"));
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
