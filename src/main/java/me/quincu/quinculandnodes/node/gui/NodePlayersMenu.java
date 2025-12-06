package me.quincu.quinculandnodes.node.gui;

import de.tr7zw.nbtapi.NBTItem;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.IB;
import me.quincu.quinculandnodes.menu.Menu;
import me.quincu.quinculandnodes.menu.MenuManager;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.util.StringUtil;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;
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

public class NodePlayersMenu extends Menu implements Listener {

    private HashMap<Player, String> inviting;

    public NodePlayersMenu(){
        this.inviting = new HashMap<>();
        Bukkit.getPluginManager().registerEvents(this, QuincuLandNodes.t);
    }

    @Override
    public String name() {
        return "nodePlayers";
    }

    @Override
    public Inventory open(Player player, String data) {
        String[] dSplit = data.split(":");
        String nodeId = dSplit[0];
        int pageIndex = Integer.parseInt(dSplit[1]);
        Node n = QuincuLandNodes.t.getNodeManager().getNode(nodeId);

        ArrayList<UUID> people = new ArrayList<>();
        people.add(n.getOwner());

        for (UUID u : n.getPlayers()){
            if (n.getRank(u) == Node.Rank.CO_OWNER) people.add(u);
        }

        for (UUID u : n.getPlayers()){
            if (n.getRank(u) == Node.Rank.OFFICER) people.add(u);
        }

        for (UUID u : n.getPlayers()){
            if (n.getRank(u) == Node.Rank.MEMBER) people.add(u);
        }

        int pages = people.size() / 36;

        Inventory inv = Bukkit.createInventory(player, 54, StringUtil.color("&9Node &2" + n.getName() + " &eMembers"));

        if (pageIndex < pages){
            inv.setItem(53, getNext(pageIndex, nodeId));
        }

        if (pageIndex != 0){
            inv.setItem(45, getPrevious(pageIndex, nodeId));
        }

        inv.setItem(49, getBack(nodeId));

        Node.Rank viewer = n.getRank(player.getUniqueId());

        if (viewer != Node.Rank.MEMBER){
            inv.setItem(48, getAdd(nodeId));
        }

        int i = 0 + (pageIndex * 36);
        int stop = i + 36;
        int invIndex = 0;

        while (i < stop){

            try {

                UUID person = people.get(i);
                ItemStack item = getPerson(person, n.getRank(person), viewer, nodeId);
                inv.setItem(invIndex, item);

            }catch (IndexOutOfBoundsException e){
                break;
            }

            i++;
            invIndex++;
        }

        return inv;
    }

    private ItemStack getPerson(UUID uuid, Node.Rank rank, Node.Rank viewerRank, String nodeId){
        ItemStack playerItem = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) playerItem.getItemMeta();
        OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
        meta.setOwningPlayer(op);

        String title = "&f&l" + op.getName();
        meta.setDisplayName(StringUtil.color(title));

        List<String> list = new ArrayList<>();
        list.add(StringUtil.color("&7"));
        list.add(StringUtil.color("&fRank: " + rank.getDisplay()));

        if (rank != Node.Rank.OWNER) {

            if (viewerRank.isHigherThan(rank)) {
                list.add(StringUtil.color("&7"));
                list.add(StringUtil.color("&bCLICK&f: Kick Player"));
            }

            if (viewerRank.isHigherThan(rank)) {
                if (rank.nextUp() != null && rank.nextUp() != viewerRank) {
                    list.add(StringUtil.color("&9SHIFT &f+ &bLEFT CLICK&f: Promote Player"));
                }
                if (rank.nextDown() != null){
                    list.add(StringUtil.color("&9SHIFT &f+ &bRIGHT CLICK&f: Demote Player"));
                }
            }

        }else {
            list.add(StringUtil.color("&7"));
            list.add(StringUtil.color("&7This player can't be removed!"));
        }

        meta.setLore(list);

        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);

        playerItem.setItemMeta(meta);

        NBTItem nbtItem = new NBTItem(playerItem);

        if (rank == Node.Rank.OWNER) return nbtItem.getItem();

        nbtItem.setString("GuiPlayer", uuid.toString());

        if (viewerRank.isHigherThan(rank)){
            nbtItem.setString("GuiAction", "kickPlayer");
        }

        if (viewerRank.isHigherThan(rank)){
            if (rank.nextUp() != null && rank.nextUp() != viewerRank) {
                nbtItem.setString("GuiActionLeftShift", "promotePlayer");
            }
            if (rank.nextDown() != null){
                nbtItem.setString("GuiActionRightShift", "demotePlayer");
            }
        }

        nbtItem.setString("NodeID", nodeId);

        return nbtItem.getItem();
    }

    private ItemStack getPrevious(int indexRn, String nodeId){
        ItemStack item = addActionNBT(new IB(Material.ARROW, "&8Previous Page", new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(), "previousPage");
        NBTItem nbtI = new NBTItem(item);
        nbtI.setInteger("pageIndexRn", indexRn);
        nbtI.setString("NodeID", nodeId);
        return nbtI.getItem();
    }

    private ItemStack getBack(String nodeId){
        NBTItem nbtItem = new NBTItem(addActionNBT(new IB(Material.BARRIER, "&cGo Back", new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(), "getBack"));
        nbtItem.setString("NodeID", nodeId);
        return nbtItem.getItem();
    }

    private ItemStack getAdd(String nodeId){
        NBTItem nbtItem = new NBTItem(addActionNBT(new IB(Material.EMERALD, "&aInvite Player", new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(), "invitePlayer"));
        nbtItem.setString("NodeID", nodeId);
        return nbtItem.getItem();
    }

    private ItemStack getNext(int indexRn, String nodeId){
        ItemStack item = addActionNBT(new IB(Material.ARROW, "&8Next Page", new ArrayList<>(), ItemFlag.HIDE_ATTRIBUTES).b(), "nextPage");
        NBTItem nbtI = new NBTItem(item);
        nbtI.setInteger("pageIndexRn", indexRn);
        nbtI.setString("NodeID", nodeId);
        return nbtI.getItem();
    }

    @Override
    public boolean isMenu(InventoryView view, Player player) {
        String t = view.getTitle();

        return t.contains("Members") && t.contains("Node");
    }

    @Override
    public HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked) {
        HashMap<String, Consumer<Player>> hashMap = new HashMap<>();

        NBTItem itemClicked = new NBTItem(clicked);

        hashMap.put("nextPage", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                int indexNext = itemClicked.getInteger("pageIndexRn") + 1;
                String nodeId = itemClicked.getString("NodeID");

                String data = nodeId + ":" + indexNext;
                Inventory newInv = open(player, data);

                Inventory openinv = player.getOpenInventory().getTopInventory();

                openinv.setContents(newInv.getContents());
            }
        });

        hashMap.put("previousPage", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                int indexNext = itemClicked.getInteger("pageIndexRn") + 1;
                String nodeId = itemClicked.getString("NodeID");

                String data = nodeId + ":" + indexNext;
                Inventory newInv = open(player, data);

                Inventory openinv = player.getOpenInventory().getTopInventory();

                openinv.setContents(newInv.getContents());
            }
        });

        hashMap.put("invitePlayer", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                String nodeId = itemClicked.getString("NodeID");

                inviting.put(player, nodeId);
                player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                player.sendMessage(ChatColor.GREEN + "Type the player's username to invite (or 'c' to cancel): ");
            }
        });

        hashMap.put("getBack", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                String nodeId = itemClicked.getString("NodeID");
                player.closeInventory();
                player.openInventory(MenuManager.get("nodeMenu").open(player, nodeId));
            }
        });

        hashMap.put("kickPlayer", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                String nodeId = itemClicked.getString("NodeID");
                UUID playerUUID = UUID.fromString(itemClicked.getString("GuiPlayer"));
                Node n = QuincuLandNodes.t.getNodeManager().getNode(nodeId);
                n.removePlayer(playerUUID);
                player.closeInventory();
                player.openInventory(open(player, nodeId + ":0"));
            }
        });

        hashMap.put("promotePlayer", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                String nodeId = itemClicked.getString("NodeID");
                UUID playerUUID = UUID.fromString(itemClicked.getString("GuiPlayer"));
                Node n = QuincuLandNodes.t.getNodeManager().getNode(nodeId);
                n.promotePlayer(playerUUID, player);
                player.closeInventory();
                player.openInventory(open(player, nodeId + ":0"));
            }
        });

        hashMap.put("demotePlayer", new Consumer<Player>() {
            @Override
            public void accept(Player player) {
                String nodeId = itemClicked.getString("NodeID");
                UUID playerUUID = UUID.fromString(itemClicked.getString("GuiPlayer"));
                Node n = QuincuLandNodes.t.getNodeManager().getNode(nodeId);
                n.demotePlayer(playerUUID);
                player.closeInventory();
                player.openInventory(open(player, nodeId + ":0"));
            }
        });

        return hashMap;
    }

    @Override
    public Consumer<Player> onClose() {
        return null;
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event){
        if (this.inviting.containsKey(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "You can't run commands while you're inviting players!");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event){
        this.inviting.remove(event.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncChatEvent event){
        if (!this.inviting.containsKey(event.getPlayer())) return;
        event.setCancelled(true);
        String msg = ((TextComponent) event.message()).content();
        Player player = event.getPlayer();

        if (msg.equalsIgnoreCase("c")){
            player.sendMessage(ChatColor.GREEN + "Cancelled!");
            Bukkit.getScheduler().runTask(QuincuLandNodes.t, new Runnable() {
                @Override
                public void run() {
                    player.openInventory(open(player, inviting.get(player) + ":0"));
                    inviting.remove(player);
                }
            });
            return;
        }

        Player maybeFound = Bukkit.getPlayer(msg);
        if (maybeFound == null){
            player.sendMessage(ChatColor.RED + "That player isn't online! Try again! (c to cancel)");
            return;
        }

        Node n = QuincuLandNodes.t.getNodeManager().getNode(inviting.get(player));
        if (n.getRank(maybeFound.getUniqueId()) != Node.Rank.NONE){
            player.sendMessage(ChatColor.RED + "That player is already in your node " + n.getName() + "!");
            return;
        }

        n.addInvite(maybeFound);
        player.sendMessage(ChatColor.GREEN + "Successfully invited player!");
        Bukkit.getScheduler().runTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                player.openInventory(open(player, inviting.get(player) + ":0"));
                inviting.remove(player);
            }
        });
        maybeFound.sendMessage(StringUtil.color("&8[&9Nodes&8] &fYou have been invited to join &9Node &2" + n.getName() + "&f!"));
        maybeFound.sendMessage(StringUtil.color("&8[&9Nodes&8] &fAccept/Deny with /node <accept/deny> <node> "));

    }
}
