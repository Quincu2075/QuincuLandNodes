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

public class NodeMainMenu extends Menu {

    public static final String GUI_TITLE = StringUtil.color("&9My Nodes");

    @Override
    public String name() {
        return "nodesMain";
    }

    @Override
    public Inventory open(Player player, String data) {
        Inventory inv = Bukkit.createInventory(player, 27, GUI_TITLE);

        int i = 0;

        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            if (!n.getOwner().equals(player.getUniqueId()) && !n.getPlayers().contains(player.getUniqueId())) continue;

            String title = StringUtil.color("&9Node &2" + n.getName());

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
            list.add(StringUtil.color("&cTime Until &f" + timeLeft));

            String r = "&4Owner";
            if (n.getPlayers().contains(player.getUniqueId())){
                r = "&eMember";
            }

            list.add(StringUtil.color("&f"));
            list.add(StringUtil.color("&7Your Rank&f: " + r));
            list.add(StringUtil.color("&7Click to open menu"));

            Material material = n.getNodePayout().getMaterial();

            ItemStack item = new IB(material, title, list, ItemFlag.HIDE_ATTRIBUTES).b("GuiAction", "openNode");
            NBTItem nbtItem = new NBTItem(item);
            nbtItem.setString("NodeID", n.getName().toLowerCase());

            inv.setItem(i, nbtItem.getItem());

            i++;
        }

        return (inv);
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        return view.getTitle().equalsIgnoreCase(GUI_TITLE);
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        HashMap<String, Consumer<Player>> hashMap = new HashMap<>();

        hashMap.put("openNode", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                NBTItem nbtItem = new NBTItem(clicked);
                String nodeID = nbtItem.getString("NodeID");
                Node n = QuincuLandNodes.t.getNodeManager().getNode(nodeID);
                String title = StringUtil.color("&9Node Menu &2" + n.getName());
                ItemStack[] contents = MenuManager.get("nodeMenu").open(player, nodeID).getContents();

                player.getOpenInventory().setTitle(title);
                player.getOpenInventory().getTopInventory().setContents(contents);
            }
        });

        return hashMap;
    }

    @Override
    public Consumer<Player> onClose() {
        return null;
    }
}
