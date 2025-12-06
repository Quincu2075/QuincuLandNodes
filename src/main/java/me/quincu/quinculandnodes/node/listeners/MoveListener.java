package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.util.ChunkCoords;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;

public class MoveListener implements Listener {

    private HashMap<Player, Node> lastNode;
    private NodeManager nodeManager;

    public MoveListener(NodeManager nodeManager){
        this.lastNode = new HashMap<>();
        this.nodeManager = nodeManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onMove(PlayerMoveEvent event){
        if (event.isCancelled()) return;
        Node last = getLast(event.getPlayer());
        Node now = getCurrent(event.getTo().getChunk());

        if (same(last, now)) return;

        this.lastNode.remove(event.getPlayer());
        this.lastNode.put(event.getPlayer(), now);

        if (now == null){
            String lastName = last.getName();
            event.getPlayer().sendTitle(StringUtil.color("&2&lWilderness"), StringUtil.color("&7Left &9Node &2" + lastName));
            return;
        }

        String nowName = now.getName();
        event.getPlayer().sendTitle(StringUtil.color("&9Node &2" + nowName), StringUtil.color("&7Entered &9Node &2" + nowName));

    }

    private boolean same(Node last, Node now){
        if (last == null && now == null) return true;
        if (last == null) return false;
        if (now == null) return false;
        return last.getName().equalsIgnoreCase(now.getName());
    }

    private Node getLast(Player player){
        if (!lastNode.containsKey(player)){
            lastNode.put(player, null);
            return null;
        }
        return lastNode.get(player);
    }

    private Node getCurrent(Chunk c){
        int cX = c.getX();
        int cZ = c.getZ();

        for (Node n : nodeManager.getNodes()){
            for (ChunkCoords cc : n.getChunks()){
                if (cc.getX() == cX && cc.getZ() == cZ) return n;
            }
        }

        return null;
    }

}
