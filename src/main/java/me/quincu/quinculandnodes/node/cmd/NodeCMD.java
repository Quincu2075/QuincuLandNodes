package me.quincu.quinculandnodes.node.cmd;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.menu.MenuManager;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.lushplugins.chatcolorhandler.ChatColorHandler;

public class NodeCMD implements CommandExecutor {



    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

        if (args.length == 0){
            sendHelp(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("info")){
            if (args.length != 2){
                sendHelp(sender);
                return true;
            }

            String arg = args[1].toLowerCase();
            Node node = QuincuLandNodes.t.getNodeManager().getNode(arg);

            if (node == null){
                sender.sendMessage(ChatColor.RED + "Invalid Node!");
                return true;
            }

            if (!(sender instanceof Player)){
                sender.sendMessage(ChatColor.RED + "You must be a player to execute this cmd!");
                return true;
            }

            Player player = (Player) sender;

            player.openInventory(MenuManager.get("nodeInfo").open(player, arg));

        }else if (args[0].equalsIgnoreCase("spawn")){

            if (args.length != 2){
                sendHelp(sender);
                return true;
            }

            String arg = args[1].toLowerCase();
            Node node = QuincuLandNodes.t.getNodeManager().getNode(arg);

            if (node == null){
                sender.sendMessage(ChatColor.RED + "Invalid Node!");
                return true;
            }

            if (!(sender instanceof Player)){
                sender.sendMessage(ChatColor.RED + "You must be a player to execute this cmd!");
                return true;
            }

            if (node.getWar() != null){
                if (node.getWar().getPhase().isFighting()){
                    sender.sendMessage(ChatColor.RED + "This node/land is currently engaged in a war and cannot be teleported to!");
                    return true;
                }
            }

            Player player = (Player) sender;
            Location spawn = node.getNodeSpawn();
            int seconds = 12;
            String msg = "&fTeleporting to " + node.getName() + " in &5%seconds% &fseconds.";

            boolean bool = QuincuLandNodes.t.getNodeManager().getSpawnManager().registerSpawnRequest(player, spawn, seconds, msg);

            if (bool){
                player.sendMessage(ChatColor.GREEN + "Teleporting in " + seconds + " seconds. Do not move!");
            }else {
                player.sendMessage(ChatColor.RED + "You already have an active teleport request!");
            }

        }else if (args[0].equalsIgnoreCase("menu")){
            if (!(sender instanceof Player)){
                sender.sendMessage(ChatColor.RED + "You must be a player to execute this cmd!");
                return true;
            }

            Player player = (Player) sender;
            player.openInventory(MenuManager.get("nodesMain").open(player, null));
        }else if (args[0].equalsIgnoreCase("accept")){
            if (!(sender instanceof Player)){
                sender.sendMessage(ChatColor.RED + "You must be a player to execute this cmd!");
                return true;
            }

            Player player = (Player) sender;

            String nodeID = args[1].toLowerCase();
            Node node = QuincuLandNodes.t.getNodeManager().getNode(nodeID);

            if (node == null){
                sender.sendMessage(ChatColor.RED + "Invalid Node!");
                return true;
            }

            if (!node.getInvites().contains(player)) {
                player.sendMessage(ChatColor.RED + "You were not invited to this node!");
                return true;
            }

            node.acceptInvite(player);
            player.sendMessage(ChatColor.GREEN + "You have accepted the invite from " + node.getName() + "!");
        }else if (args[0].equalsIgnoreCase("leave")){
            if (!(sender instanceof Player)){
                sender.sendMessage(ChatColor.RED + "You must be a player to execute this cmd!");
                return true;
            }

            Player player = (Player) sender;

            String nodeID = args[1].toLowerCase();
            Node node = QuincuLandNodes.t.getNodeManager().getNode(nodeID);

            if (node == null){
                sender.sendMessage(ChatColor.RED + "Invalid Node!");
                return true;
            }

            if (node.getRank(player.getUniqueId())== Node.Rank.NONE) {
                player.sendMessage(ChatColor.RED + "You were not invited to this node!");
                return true;
            }

            if (node.getRank(player.getUniqueId()) == Node.Rank.OWNER){
                player.sendMessage(ChatColor.RED + "The owner cannot leave his node!");
                return true;
            }

            node.removePlayer(player.getUniqueId());
        }else if (args[0].equalsIgnoreCase("setowner")){

            if (args.length != 3){
                sender.sendMessage(ChatColor.RED + "Incorrect Usage! do /node help");
                return true;
            }

            if (!(sender instanceof Player)){
                sender.sendMessage(ChatColor.RED + "You must be a player to execute this cmd!");
                return true;
            }

            Player player = (Player) sender;

            String nodeID = args[1].toLowerCase();
            Node node = QuincuLandNodes.t.getNodeManager().getNode(nodeID);

            if (node == null){
                sender.sendMessage(ChatColor.RED + "Invalid Node!");
                return true;
            }

            if (!node.getOwner().equals(player.getUniqueId())){
                player.sendMessage(ChatColor.RED + "You do not own this node!");
                return true;
            }

            Player maybeOnline = Bukkit.getPlayer(args[2]);

            if (maybeOnline == null){
                player.sendMessage(ChatColor.RED + "That player is not online right now!");
                return true;
            }

            if (node.getRank(maybeOnline.getUniqueId()) != Node.Rank.OFFICER){
                player.sendMessage(ChatColor.RED + "That player is not an officer in the node!");
                return true;
            }

            node.setOwner(maybeOnline.getUniqueId());
            node.save(false);
            Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &9Node &2" + node.getName() + " &fhas been transferred to " + maybeOnline.getName() + "!"));
        }else if (args[0].equalsIgnoreCase("player")){
            if (args.length != 2){
                sender.sendMessage(ChatColor.RED + "Incorrect Usage! do /node help");
                return true;
            }

            if (!(sender instanceof Player)){
                sender.sendMessage(ChatColor.RED + "You must be a player to execute this cmd!");
                return true;
            }

            Player player = (Player) sender;

            String playerIGN = args[1];
            OfflinePlayer op = Bukkit.getOfflinePlayer(playerIGN);
            if (!op.hasPlayedBefore()){
                player.sendMessage(ChatColor.RED + playerIGN + " has not played before!");
                return true;
            }

            player.openInventory(MenuManager.get("nodePlayer").open(player, op.getUniqueId().toString()));
        }

        return true;
    }

    private void sendHelp(CommandSender sender){
        sender.sendMessage("------= Node Help =------");
        sender.sendMessage("/node help - Display this page");
        sender.sendMessage("/node info <Node>");
        sender.sendMessage("/node spawn <Node> - Go to the spawn of a node");
        sender.sendMessage("/node menu - Open your nodes menu");
        sender.sendMessage("/node accept <Node> - Accept invite to a node");
        sender.sendMessage("/node leave <Node> - Leave a node");
        sender.sendMessage("/node player <Player> - Check a player's nodes");
        sender.sendMessage("/node setowner <Node> <Player> - Set a new owner for your node.");
        sender.sendMessage("------= Node Help =------");
    }
}
