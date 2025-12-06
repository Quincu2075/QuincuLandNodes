package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

public class BlockExplodeListener implements Listener {

    private NodeManager nodeManager;

    public BlockExplodeListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBreak(EntityExplodeEvent event){
        if (event.isCancelled()) return;

        for (Node n : nodeManager.getNodes()){
            for (Location loc : n.getProtectedLocs()){
                for (Block b : event.blockList()) {
                    Location l = b.getLocation();
                    if (l.equals(loc)) {
                        event.setCancelled(true);
                        return;
                    }
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onBlow(EntityExplodeEvent event){
        for (Block b : event.blockList()){
            Chunk c = b.getChunk();
            ChunkCoords cc = new ChunkCoords(c.getX(), c.getZ());
            for (Node node : nodeManager.getNodes()){
                if (node.getWar() != null && node.getWar().getPhase().isFighting()) continue;
                if (node.getChunks().contains(cc)){
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

}
