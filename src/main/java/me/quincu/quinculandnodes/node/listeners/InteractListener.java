package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

public class InteractListener implements Listener {

    private NodeManager nodeManager;

    public InteractListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event){
        if (event.getClickedBlock() == null) return;
        if (event.getClickedBlock().getType() != Material.CHEST && event.getClickedBlock().getType() != Material.BARREL) return;

        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;


        Chunk c = event.getClickedBlock().getChunk();
        int x = c.getX();
        int z = c.getZ();

        for (Node n : nodeManager.getNodes()){
            if (n.getWar() != null && n.getWar().getPhase().isFighting()) {
                if (QuincuLandNodes.t.getNodeManager().getWarManager().getPlaceable().contains(event.getClickedBlock().getType())) {
                    continue;
                }
            }
            for (ChunkCoords coords : n.getChunks()){
                int cX = coords.getX();
                int cZ = coords.getZ();

                if (cX == x && cZ == z){
                    if (n.getRank(event.getPlayer().getUniqueId()) == Node.Rank.NONE) {
                        event.getPlayer().sendMessage(ChatColor.RED + "You don't have permission to interact in this node!");
                        event.setCancelled(true);
                    }
                }
            }
        }
    }

}
