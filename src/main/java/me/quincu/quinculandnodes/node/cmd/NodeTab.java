package me.quincu.quinculandnodes.node.cmd;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class NodeTab implements TabCompleter {

    private List<String> list;

    public NodeTab(){
        this.list = new ArrayList<>();
        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            this.list.add(n.getName());
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(commandSender instanceof Player)) return new ArrayList<>();
        Player player = (Player) commandSender;
        if (args.length == 1){
            List<String> list = new ArrayList<>();
            list.add("help");
            list.add("info");
            list.add("spawn");
            list.add("menu");
            list.add("accept");
            list.add("leave");
            list.add("player");
            list.add("setowner");

            String partial = args[0];
            List<String> newList = new ArrayList<>();

            for (String s : list){
                if (s.startsWith(partial)) newList.add(s);
            }

            return newList;
        }else if (args.length == 2){
            String partial = args[1];
            if (args[0].equalsIgnoreCase("info")){
                return startsWith(partial, list);
            }else if (args[0].equalsIgnoreCase("spawn")){
                return startsWith(partial, list);
            }else if (args[0].equalsIgnoreCase("accept")){
                return startsWith(partial, accept(player));
            }else if (args[0].equalsIgnoreCase("leave")){
                return startsWith(partial, leave(player));
            }else if (args[0].equalsIgnoreCase("setowner")){
                return startsWith(partial, own(player));
            }
        }else {
            return null;
        }
        return null;
    }

    private List<String> startsWith(String s, List<String> oldList){
        List<String> newList = new ArrayList<>();
        for (String s2 : oldList){
            if (s2.toLowerCase().startsWith(s.toLowerCase())) newList.add(s2);
        }
        return newList;
    }

    private List<String> accept(Player player){
        List<String> list = new ArrayList<>();
        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            if (n.getInvites().contains(player)) list.add(n.getName());
        }
        if (list.isEmpty()){
            list.add("<Node>");
            return list;
        }
        return list;
    }

    private List<String> leave(Player player){
        List<String> list = new ArrayList<>();
        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            if (!n.getRank(player.getUniqueId()).equals(Node.Rank.NONE)) list.add(n.getName());
        }
        if (list.isEmpty()){
            list.add("<Node>");
            return list;
        }
        return list;
    }

    private List<String> own(Player player){
        List<String> list = new ArrayList<>();
        for (Node n : QuincuLandNodes.t.getNodeManager().getNodes()){
            if (n.getRank(player.getUniqueId()).equals(Node.Rank.OWNER)) list.add(n.getName());
        }
        if (list.isEmpty()){
            list.add("<Node>");
            return list;
        }
        return list;
    }
}
