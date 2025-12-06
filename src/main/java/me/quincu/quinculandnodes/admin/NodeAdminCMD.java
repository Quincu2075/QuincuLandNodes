package me.quincu.quinculandnodes.admin;

import me.angeschossen.lands.api.land.Land;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.items.Items;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.node.war.WarEntity;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.lushplugins.chatcolorhandler.ChatColorHandler;

import java.lang.reflect.Field;
import java.util.UUID;

public class NodeAdminCMD implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

        if (!commandSender.isOp()){
            commandSender.sendMessage(ChatColor.RED + "You are not operator!");
            return true;
        }

        if (args.length == 0){
            commandSender.sendMessage(StringUtil.color("&8[&9Nodes &cAdmin&8] &fHelp Message"));
            commandSender.sendMessage(StringUtil.color("&f/nodeadmin setowner <Node> <Player>"));
            commandSender.sendMessage(StringUtil.color("&f/nodeadmin trust <Node> <Player> - Add player to node"));
            commandSender.sendMessage(StringUtil.color("&f/nodeadmin war <Attacking> <Defending> (Optional Prep. Time)"));
            commandSender.sendMessage(StringUtil.color("&f/nodeadmin cmdall <Command - %player% for each>"));
            commandSender.sendMessage(StringUtil.color("&f/nodeadmin giveitem <Player> <Item>"));
            commandSender.sendMessage(StringUtil.color("&8[&9Nodes &cAdmin&8] &fHelp Message"));
            return true;
        }


        if (args[0].equalsIgnoreCase("giveitem")){

            if (args.length != 3){
                commandSender.sendMessage(ChatColor.RED + "Incorrect Usage!");
                return true;
            }

            Player player = Bukkit.getPlayer(args[1]);
            if (player == null){
                commandSender.sendMessage(ChatColor.RED + "Invalid player!");
                return true;
            }

            String item = args[2];
            ItemStack itemStack = getItemByNameReflection(item);
            if (itemStack == null){
                commandSender.sendMessage(ChatColor.RED + "Incorrect item!");
                return true;
            }

            ((Player) commandSender).getInventory().addItem(itemStack);

        }else if (args[0].equalsIgnoreCase("setowner")){

            if (args.length != 3){
                commandSender.sendMessage(ChatColor.RED + "Incorrect Usage!");
                return true;
            }

            String nodeID = args[1].toLowerCase();
            OfflinePlayer player = Bukkit.getOfflinePlayer(args[2]);

            Node node = QuincuLandNodes.t.getNodeManager().getNode(nodeID);

            if (node == null){
                commandSender.sendMessage(ChatColor.RED + "Invalid Node!");
                return true;
            }

            if (!player.hasPlayedBefore()){
                commandSender.sendMessage(ChatColor.RED + "Invalid Player!");
                return true;
            }

            node.setOwner(player.getUniqueId());
            node.save(false);

            commandSender.sendMessage(ChatColor.GREEN + "Node owner set to " + player.getName() + "!");

        } else if (args[0].equalsIgnoreCase("trust")){

            if (args.length != 3){
                commandSender.sendMessage(ChatColor.RED + "Incorrect Usage!");
                return true;
            }

            String nodeID = args[1].toLowerCase();
            OfflinePlayer player = Bukkit.getOfflinePlayer(args[2]);

            Node node = QuincuLandNodes.t.getNodeManager().getNode(nodeID);

            if (node == null){
                commandSender.sendMessage(ChatColor.RED + "Invalid Node!");
                return true;
            }

            if (!player.hasPlayedBefore()){
                commandSender.sendMessage(ChatColor.RED + "Invalid Player!");
                return true;
            }

            node.addPlayer(player.getUniqueId());
            node.save(false);

            commandSender.sendMessage(ChatColor.GREEN + "Node has trusted " + player.getName() + "!");

        } else if (args[0].equalsIgnoreCase("war")) {

            if (args.length != 3 && args.length != 4){
                commandSender.sendMessage(ChatColor.RED + "Incorrect Usage!");
                return true;
            }

            WarEntity attacker = null;

            for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
                if (n.getName().toLowerCase().equalsIgnoreCase(args[1].toLowerCase())){
                    attacker = new WarEntity(WarEntity.Type.NODE, null, n);
                }
            }

            if (attacker == null){
                Land l = QuincuLandNodes.t.getLands().getLandByName(args[1]);
                if (l != null){
                    attacker = new WarEntity(WarEntity.Type.LAND, l, null);
                }
            }

            if (attacker == null){
                commandSender.sendMessage(ChatColor.RED + "Invalid Attacker!");
                return true;
            }

            Node defender = QuincuLandNodes.t.getNodeManager().getNode(args[2].toLowerCase());

            if (defender == null){
                commandSender.sendMessage(ChatColor.RED + "Invalid Defender!");
                return true;
            }

            Long prepTIme = null;
            if (args.length == 4){

                String arg = args[3];
                if (arg.contains("m")){

                    arg = arg.replaceAll("m", "");
                    int mins = Integer.parseInt(arg);
                    prepTIme = (1000L * 60L * mins);

                }else if (arg.contains("h")){

                    arg = arg.replaceAll("h", "");
                    int hours = Integer.parseInt(arg);
                    prepTIme = (1000L * 60L * 60L * hours);

                }else if (arg.contains("s")){

                    arg = arg.replaceAll("s", "");
                    int seconds = Integer.parseInt(arg);
                    prepTIme = (1000L * seconds);

                }else {
                    commandSender.sendMessage(ChatColor.RED + "The custom prep time only works in minutes or hours. No combination.");
                    return true;
                }

            }

            QuincuLandNodes.t.getNodeManager().getWarManager().declareWar(attacker, defender, prepTIme);
            commandSender.sendMessage(ChatColor.GREEN + "War has been declared!");

        }else if (args[0].equalsIgnoreCase("cmdall")){

            String buildCmd = "";
            for (int i = 1; i < args.length; i++){
                String arg = args[i];
                if (!buildCmd.equalsIgnoreCase("")) buildCmd += " ";
                buildCmd += arg;
            }

            commandSender.sendMessage(ChatColor.GREEN + "Sending command to the console for all node owners...");

            for (Node node : QuincuLandNodes.t.getNodeManager().getNodes()){
                UUID uuid = node.getOwner();
                String name = Bukkit.getOfflinePlayer(uuid).getName();

                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), buildCmd.replaceAll("%player%", name));
            }

            commandSender.sendMessage(StringUtil.color("&a&lDONE!"));

        }

        return true;
    }

    public static ItemStack getItemByNameReflection(String name) {
        try {
            Field field = Items.class.getField(name.toUpperCase());
            return (ItemStack) field.get(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }
}
