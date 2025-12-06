package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;

public class WaterFlowListener implements Listener {

    private NodeManager nodeManager;

    public WaterFlowListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;
    }

    @EventHandler
    public void onWaterFlow(BlockFromToEvent event){
        if (event.getBlock().getType() != Material.WATER){
            return;
        }
        Block from = event.getBlock();
        Location fromLoc = from.getLocation();
        ChunkCoords fromCC = new ChunkCoords(fromLoc.getChunk().getX(), fromLoc.getChunk().getZ());
        Node fromNode = nodeManager.getNode(fromCC);

        ChunkCoords toCC = new ChunkCoords(event.getBlock().getLocation().getChunk().getX(), event.getBlock().getLocation().getChunk().getZ());
        Node toNode = nodeManager.getNode(toCC);

        if (fromNode != null || toNode != null){
            event.setCancelled(true);
        }

    }

}
