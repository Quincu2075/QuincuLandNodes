package me.quincu.quinculandnodes.node.gui;

import de.tr7zw.nbtapi.NBTItem;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.IB;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.menu.MenuManager;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

public class NodeMenu extends Menu {
    @Override
    public String name() {
        return "nodeMenu";
    }

    @Override
    public Inventory open(Player player, String data) {
        Node n = QuincuLandNodes.t.getNodeManager().getNode(data);

        Inventory inventory = Bukkit.createInventory(player, 27, StringUtil.color("&9Node Menu &2" + n.getName()));

        inventory.setItem(10, getInfoItem(n));
        inventory.setItem(13, getWarItem(n));
        inventory.setItem(16, getPlayersItem(n));

        return inventory;

    }

    public ItemStack getInfoItem(Node n){
        String title = StringUtil.color("&9Node &2" + n.getName());

        List<String> list = new ArrayList<>();
        list.add(StringUtil.color("&7"));
        list.add(StringUtil.color("&4Owner &f" + n.getOwnerUsername()));
        list.add(StringUtil.color("&6Reward &f" + n.getNodePayout().getAmount() + "x " + n.getNodePayout().getMaterial().toString()));
        list.add(StringUtil.color("&eMembers &f" + n.getPlayers().size()));

        ItemStack item = new IB(Material.PAPER, title, list, ItemFlag.HIDE_ATTRIBUTES).b(1);
        return item;
    }

    public ItemStack getWarItem(Node n){
        String title = StringUtil.color("&4Node War");

        List<String> list = new ArrayList<>();
        list.add(StringUtil.color("&7"));
        String phase = "None";
        if (n.getWar() != null){
            phase = n.getWar().getPhase().toString();
        }

        String timeLeft = "N/A";
        if (n.getWar() != null){
            timeLeft = n.getWar().getTimeLeft();
        }

        list.add(StringUtil.color("&cWar Phase &f" + phase));
        list.add(StringUtil.color("&cTime Left &f" + timeLeft));

        if (n.getName() != null){
            list.add(StringUtil.color("&7"));
            list.add(StringUtil.color("&9CLICK&f: Open War"));
        }

        ItemStack item = new IB(Material.IRON_SWORD, title, list, ItemFlag.HIDE_ATTRIBUTES).b(1);
        NBTItem nbtItem = new NBTItem(item);
        nbtItem.setString("GuiAction", "openWar");

        String id = "none";
        if (n.getWar() != null){
            id = n.getWar().getId();
        }

        nbtItem.setString("warID", id);
        return nbtItem.getItem();
    }

    public ItemStack getPlayersItem(Node n){
        String title = StringUtil.color("&9Node &eMembers");

        List<String> list = new ArrayList<>();
        list.add(StringUtil.color("&7"));
        list.add(StringUtil.color("&fClick to manage the"));
        list.add(StringUtil.color("&fnode's members."));

        ItemStack item = new IB(Material.PLAYER_HEAD, title, list, ItemFlag.HIDE_ATTRIBUTES).b(1);
        NBTItem nbtItem = new NBTItem(item);
        nbtItem.setString("NodeID", n.getName().toLowerCase());
        nbtItem.setString("GuiAction", "nodePlayers");
        return nbtItem.getItem();
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        return view.getTitle().contains(StringUtil.color("&9Node Menu"));
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        HashMap<String, Consumer<Player>> actions = new HashMap<>();

        actions.put("nodePlayers", new Consumer<Player>() {
            @Override
            public void accept(Player player) {

                NBTItem nbtItem = new NBTItem(clicked);

                Node n = QuincuLandNodes.t.getNodeManager().getNode(nbtItem.getString("NodeID"));

                player.closeInventory();

                player.openInventory(MenuManager.get("nodePlayers").open(player, n.getName().toLowerCase() + ":0"));

            }
        });

        actions.put("openWar", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                NBTItem nbtItem = new NBTItem(clicked);
                String warID = nbtItem.getString("warID");

                if (QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID) == null) {
                    return;
                }

                player.closeInventory();
                player.openInventory(MenuManager.get("nodeWar").open(player, warID));
            }
        });

        return actions;
    }

    @Override
    public Consumer<Player> onClose() {
        return null;
    }
}
