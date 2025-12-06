package me.quincu.quinculandnodes.node.gui.war;

import de.tr7zw.nbtapi.NBTItem;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.IB;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.menu.MenuManager;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

public class NodeAllWarsMenu extends Menu implements Listener {
    @Override
    public String name() {
        return "nodeAllWars";
    }

    @Override
    public Inventory open(Player player, String data) {
        Inventory inv = Bukkit.createInventory(player, 54, StringUtil.color("&4Node Wars"));

        int i = 0;
        for (NodeWar nodeWar : QuincuLandNodes.t.getNodeManager().getWarManager().getActiveWars()){
            inv.setItem(i, getWarItem(nodeWar));
            i++;
        }

        for (int i2 = 36; i2 < 45; i2++){
            inv.setItem(i2, getVoid());
        }

        inv.setItem(49, getDeclareItem());

        return inv;
    }

    private ItemStack getVoid(){
        return new IB(Material.GRAY_STAINED_GLASS_PANE, StringUtil.color("&7 "), new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(1);
    }

    public ItemStack getWarItem(NodeWar nodeWar){
        IB ib = new IB(Material.IRON_SWORD, StringUtil.color("&4Node War"), new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES);
        ItemStack item = ib.b(1);
        ItemMeta meta = item.getItemMeta();
        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&cPhase &f" + nodeWar.getPhase()));
        lore.add(StringUtil.color("&cTime Left &f" + nodeWar.getTimeLeft()));
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&b&lDefender &f" + nodeWar.getDefender().getName()));
        lore.add(StringUtil.color("&c&lAttacker &f" + nodeWar.getAttacker().getName()));
        lore.add(StringUtil.color("&7ID: " + nodeWar.getId()));
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&9CLICK&f: View War"));
        meta.setLore(lore);
        item.setItemMeta(meta);

        NBTItem nbtItem = new NBTItem(item);
        nbtItem.setString("GuiAction", "openWar");
        nbtItem.setString("warID", nodeWar.getId());

        return nbtItem.getItem();
    }

    public ItemStack getDeclareItem(){
        return addActionNBT(new IB(Material.STONE_SWORD, StringUtil.color("&cDeclare War"), new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(), "declareWar");
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        return view.getTitle().contains("Node Wars");
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        HashMap<String, Consumer<Player>> hashy = new HashMap<>();

        NBTItem nbtItem = new NBTItem(clicked);
        String warID = nbtItem.getString("warID");

        hashy.put("openWar", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                player.closeInventory();
                player.openInventory(MenuManager.get("nodeWar").open(player, warID));
            }
        });

        hashy.put("declareWar", new Consumer<Player>() {
            @Override
            public void accept(Player player) {

                if (!player.hasPermission("nodes.declarewar")){
                    ItemStack item = clicked.withType(Material.REDSTONE_BLOCK);
                    ItemMeta itemMeta = item.getItemMeta();
                    itemMeta.setLore(new ArrayList<>());
                    itemMeta.setDisplayName(StringUtil.color("&cNo Permission!"));
                    player.getOpenInventory().getTopInventory().setItem(49, item);
                    return;
                }

                NodeDeclareWarMenu nodeDeclareWarMenu = (NodeDeclareWarMenu) MenuManager.get("nodeDeclareWar");
                Inventory inv = nodeDeclareWarMenu.open(player, null, null);
                player.closeInventory();
                player.openInventory(inv);
            }
        });

        return hashy;
    }

    @Override
    public Consumer<Player> onClose() {
        return null;
    }
}
