package me.quincu.quinculandnodes.admin;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.NodeEffect;
import me.quincu.quinculandnodes.node.NodePayout;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class NodeSetupCMD implements CommandExecutor {

    public static HashMap<Player, NodeStep> nodeSteps;
    public static HashMap<Player, NodeSetup> nodeSetups;

    public NodeSetupCMD(){
        Bukkit.getPluginManager().registerEvents(new NodeSetupListener(), QuincuLandNodes.t);
        nodeSteps = new HashMap<>();
        nodeSetups = new HashMap<>();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

        if (!sender.isOp()){
            sender.sendMessage(ChatColor.RED + "You are not operator!");
            return true;
        }

        if (!(sender instanceof Player)){
            sender.sendMessage(ChatColor.RED + "You are not a player!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1){
            sendHelp(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("start")){
            nodeSetups.put(player, new NodeSetup(null));
            player.sendMessage("Setup started!");
        }else if (args[0].equalsIgnoreCase("end")){
            nodeSetups.remove(player);
            player.sendMessage("Setup ended!");
        }else if (args[0].equalsIgnoreCase("finish")){
            NodeSetup nodeSetup = nodeSetups.get(player);
            if (nodeSetup == null){
                player.sendMessage("You aren't setting up right now!");
                return true;
            }

            if (nodeSetup.injectNode()){
                player.sendMessage(StringUtil.color("&aSuccessfully finished node setup!"));
                nodeSetups.remove(player);
            }else {
                player.sendMessage(StringUtil.color("&cFailed node setup! &fDo /nodesetup progress"));
            }
        }

        else if (args[0].equalsIgnoreCase("name")){
            if (args.length < 2){
                player.sendMessage(StringUtil.color("&cInvalid usage!"));
                return true;
            }

            String name = args[1];
            nodeSetups.get(player).setName(name);
            player.sendMessage(StringUtil.color("&aSet the name of node to " + name + "!"));
        }

        else if (args[0].equalsIgnoreCase("progress")){

            player.sendMessage(StringUtil.color(nodeSetups.get(player).statusMsg()));

        }else if (args[0].equalsIgnoreCase("owner")){

            if (args.length < 2){
                player.sendMessage(StringUtil.color("&cInvalid usage!"));
                return true;
            }

            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(args[1]);
            nodeSetups.get(player).setOriginalOwner(offlinePlayer.getUniqueId());
            player.sendMessage(StringUtil.color("&aSet the owner of node to " + offlinePlayer.getName() + "!"));

        }else if (args[0].equalsIgnoreCase("nodepayout")){

            if (args.length < 2){
                player.sendMessage(StringUtil.color("&cInvalid usage!"));
                return true;
            }

            String[] data = args[1].split(":");
            NodePayout nodePayout = new NodePayout(Material.valueOf(data[0]), Integer.parseInt(data[1]));
            nodeSetups.get(player).setNodePayout(nodePayout);
            player.sendMessage(StringUtil.color("&aSet the payout!"));

        }else if (args[0].equalsIgnoreCase("baseloc1")){

            nodeSteps.put(player, NodeStep.BASELOC1);
            player.sendMessage(StringUtil.color("&aClick the location for the base loc 1!"));

        }else if (args[0].equalsIgnoreCase("baseloc2")){
            nodeSteps.put(player, NodeStep.BASELOC2);
            player.sendMessage(StringUtil.color("&aClick the location for the base loc 2!"));
        }else if (args[0].equalsIgnoreCase("nodespawn")){

            nodeSteps.put(player, NodeStep.NODESPAWN);
            player.sendMessage(StringUtil.color("&aClick the location for the node spawn!"));

        }else if (args[0].equalsIgnoreCase("nodebarrel")){

            nodeSteps.put(player, NodeStep.NODEBARREL);
            player.sendMessage(StringUtil.color("&aClick the location for the node barrel!"));

        }else if (args[0].equalsIgnoreCase("effect")){

            if (args.length < 2){
                player.sendMessage(StringUtil.color("&cInvalid usage!"));
                return true;
            }

            nodeSetups.get(player).setNodeEffect(NodeEffect.get(args[1]));
            player.sendMessage(StringUtil.color("&aNode effect has been set!"));

        } else if (args[0].equalsIgnoreCase("chunkcoords")){

            if (nodeSteps.get(player) == NodeStep.CHUNKCOORDS){
                nodeSteps.remove(player);
                player.sendMessage(StringUtil.color("&aStopped the chunk addition module!"));
                return true;
            }

            nodeSteps.put(player, NodeStep.CHUNKCOORDS);
            player.sendMessage(StringUtil.color("&aKeep walking around to claim chunks."));

        }else {
            sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender s){
        s.sendMessage(StringUtil.color("&9==== Node Setup CMDs ===="));
        s.sendMessage(StringUtil.color("&9/nodesetup start&f - Start the setup process"));
        s.sendMessage(StringUtil.color("&9/nodesetup end&f - End the setup process"));
        s.sendMessage(StringUtil.color("&9/nodesetup finish&f - Finish setup and create the node"));
        s.sendMessage(StringUtil.color("&9==== Individual Setup CMDs ===="));
        s.sendMessage(StringUtil.color("&9/nodesetup baseloc1"));
        s.sendMessage(StringUtil.color("&9/nodesetup baseloc2"));
        s.sendMessage(StringUtil.color("&9/nodesetup nodespawn"));
        s.sendMessage(StringUtil.color("&9/nodesetup nodebarrel"));
        s.sendMessage(StringUtil.color("&9/nodesetup nodepayout <ItemID:Amount>"));
        s.sendMessage(StringUtil.color("&9/nodesetup owner <Player>"));
        s.sendMessage(StringUtil.color("&9/nodesetup effect <Effect>"));
        s.sendMessage(StringUtil.color("&9/nodesetup chunkcoords &f- Claim chunks you walk in"));
        s.sendMessage(StringUtil.color("&9/nodesetup name <Name>&f - Set the name"));
        s.sendMessage(StringUtil.color("&9/nodesetup progress&f - View progress"));
    }
}
