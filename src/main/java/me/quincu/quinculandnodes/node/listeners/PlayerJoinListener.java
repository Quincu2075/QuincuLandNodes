package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private NodeManager nodeManager;

    public PlayerJoinListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event){
        Bukkit.getScheduler().runTaskLater(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                for (Node n : nodeManager.getNodes()){
                    if (n.getRank(event.getPlayer().getUniqueId()) == Node.Rank.NONE) continue;
                    if (n.getWar() == null) continue;
                    if (!n.getWar().getPhase().isFighting()){
                        event.getPlayer().sendMessage(StringUtil.color(
                                "&8[&9Nodes&8] &fThere will be a war with &9Node &2" + n.getName() + " &fin &5" + getMsg(n.getWar().getTimeLeft()) + "&f!"
                        ));
                    }else {
                        event.getPlayer().sendMessage(StringUtil.color(
                                "&8[&9Nodes&8] &fThere is an &cactive war &fwith &9Node &2" + n.getName() + "&f. It will end in &5" + getMsg(n.getWar().getTimeLeft()) + "&f!"
                        ));
                    }
                }
            }
        }, 10L);
    }

    private String getMsg(String timeLeft){
        String manip = timeLeft;
        manip = manip.replaceAll("0h ", "");

        if (manip.startsWith("0m ")){
            manip = manip.replaceAll("0m ", "");
        }

        manip = manip.replaceAll("s", " second(s)");
        manip = manip.replaceAll("h", " hour(s)");
        manip = manip.replaceAll("m", " minute(s)");


        return manip;
    }

}
