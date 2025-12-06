package me.quincu.quinculandnodes.node.gui.war;

import de.tr7zw.nbtapi.NBTItem;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.IB;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.node.war.WarStats;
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

public class NodeWarMenu extends Menu {

    private HashMap<Player, String> playersOpened;

    public NodeWarMenu(){
        this.playersOpened = new HashMap<>();
        Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                for (Player player : playersOpened.keySet()){
                    String warID = playersOpened.get(player);

                    if (QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID) == null){
                        player.closeInventory();
                        playersOpened.remove(player);
                        continue;
                    }

                    if (!isMenu(player.getOpenInventory(), player)) {
                        playersOpened.remove(player);
                        continue;
                    }

                    Inventory newInv = open(player,warID);

                    player.getOpenInventory().getTopInventory().setItem(10, newInv.getItem(10));
                    player.getOpenInventory().getTopInventory().setItem(11, newInv.getItem(11));
                    player.getOpenInventory().getTopInventory().setItem(13, newInv.getItem(13));
                    player.getOpenInventory().getTopInventory().setItem(15, newInv.getItem(15));

                    if (player.isOp()){
                        player.getOpenInventory().getTopInventory().setItem(26, newInv.getItem(26));
                    }
                }
            }
        },10L, 10L);
    }

    @Override
    public String name() {
        return "nodeWar";
    }

    @Override //data = WarID
    public Inventory open(Player player, String data) {
        this.playersOpened.put(player, data);
        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(data);

        Inventory inv = Bukkit.createInventory(player, 27, StringUtil.color("&4Node War Menu"));

        inv.setItem(10, getAttacker(nodeWar));
        inv.setItem(11, getDefender(nodeWar));
        inv.setItem(13, getCapturePoints());
        inv.setItem(15, getClock(nodeWar));

        if (player.isOp()){
            inv.setItem(26, getSkipPhase(nodeWar));
        }

        return inv;
    }

    private ItemStack getAttacker(NodeWar nodeWar){
        String title = StringUtil.color("&c&lAttacker &2" + nodeWar.getAttacker().getName());

        WarStats stats = nodeWar.getWarStats();
        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&fKills: " + stats.getAttackerKills()));
        lore.add(StringUtil.color("&fCaptures: " + stats.getAttackerCaptures()));
        lore.add(StringUtil.color("&fMined Caps: " + stats.getAttackerMines()));
        lore.add(StringUtil.color("&7 "));
        lore.add(StringUtil.color("&f(&c" + stats.getAttackerPoints() + "&f/40)"));

        return new IB(Material.IRON_SWORD, title, lore, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).b(1);
    }

    private ItemStack getDefender(NodeWar nodeWar){
        String title = StringUtil.color("&b&lDefender &2" + nodeWar.getDefender().getName());

        WarStats stats = nodeWar.getWarStats();
        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&fKills: " + stats.getDefenderKills()));
        lore.add(StringUtil.color("&fCaptures: " + stats.getDefenderCaptures()));
        lore.add(StringUtil.color("&fMined Caps: " + stats.getDefenderMines()));
        lore.add(StringUtil.color("&7 "));
        lore.add(StringUtil.color("&f(&b" + stats.getDefenderPoints() + "&f/40)"));

        return new IB(Material.SHIELD, title, lore, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).b(1);
    }

    private ItemStack getCapturePoints(){
        String title = StringUtil.color("&6Active Capture Points");

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&9CLICK&f: See Active Caps"));

        return new IB(Material.BEACON, title, lore, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).b(1);
    }

    private ItemStack getClock(NodeWar nodeWar){
        String title = StringUtil.color("&fWar Phase/Time");

        List<String> lore = new ArrayList<>();
        lore.add(StringUtil.color("&7"));
        lore.add(StringUtil.color("&cPhase&f: " + nodeWar.getPhase().toString()));
        lore.add(StringUtil.color("&cTime Left&f: " + nodeWar.getTimeLeft()));

        return new IB(Material.CLOCK, title, lore, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).b(1);
    }

    private ItemStack getSkipPhase(NodeWar nodeWar){
        String title = StringUtil.color("&cSkip Phase");
        List<String> lore = new ArrayList<>();
        lore.add(" ");
        lore.add(StringUtil.color("&7Viewable by admins!"));
        lore.add(StringUtil.color("&7Skip the current phase of war!"));

        ItemStack it = new IB(Material.REDSTONE, title, lore, ItemFlag.HIDE_ATTRIBUTES).b(1);
        NBTItem nbtItem = new NBTItem(it);
        nbtItem.setString("GuiAction", "adminSkipPhase");
        nbtItem.setString("nodeWarID", nodeWar.getId());

        return nbtItem.getItem();
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        return view.getTitle().contains("Node War Menu");
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        HashMap<String, Consumer<Player>> actions = new HashMap<>();

        NBTItem nbtItem = new NBTItem(clicked);

        actions.put("adminSkipPhase", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                String warID = nbtItem.getString("nodeWarID");

                NodeWar.Phase phaseBefore = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID).getPhase();
                QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID).adminSkipPhase();

                player.closeInventory();
                if (phaseBefore == NodeWar.Phase.PREPARATION) {
                    player.openInventory(open(player, warID));
                }
            }
        });

        return actions;
    }

    @Override
    public Consumer<Player> onClose() {
        return new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                playersOpened.remove(player);
            }
        };
    }
}
