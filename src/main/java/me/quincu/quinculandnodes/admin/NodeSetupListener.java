package me.quincu.quinculandnodes.admin;

import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.util.ChunkCoords;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class NodeSetupListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBreak(BlockBreakEvent event){

        if (!NodeSetupCMD.nodeSteps.containsKey(event.getPlayer())) return;
        NodeStep nodeStep = NodeSetupCMD.nodeSteps.get(event.getPlayer());
        if (nodeStep != NodeStep.BASELOC1 && nodeStep != NodeStep.BASELOC2 && nodeStep != NodeStep.NODEBARREL && nodeStep != NodeStep.NODESPAWN) return;

        event.setCancelled(true);

        NodeSetup nodeSetup = NodeSetupCMD.nodeSetups.get(event.getPlayer());

        if (nodeStep == NodeStep.BASELOC1){
            nodeSetup.setProtectedLoc1(event.getBlock().getLocation());
        }else if (nodeStep == NodeStep.BASELOC2){
            nodeSetup.setProtectedLoc2(event.getBlock().getLocation());
        }else if (nodeStep == NodeStep.NODESPAWN){
            nodeSetup.setNodeSpawn(event.getBlock().getLocation());
        }else {
            nodeSetup.setNodeBarrel(event.getBlock().getLocation());
        }

        event.getPlayer().sendMessage(StringUtil.color("&aLocation has been set!"));
        NodeSetupCMD.nodeSteps.remove(event.getPlayer());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event){
        if (!NodeSetupCMD.nodeSteps.containsKey(event.getPlayer())) return;
        NodeStep nodeStep = NodeSetupCMD.nodeSteps.get(event.getPlayer());
        if (nodeStep != NodeStep.CHUNKCOORDS) return;
        ChunkCoords chunkCoords = new ChunkCoords(event.getPlayer().getChunk().getX(), event.getPlayer().getChunk().getZ());
        NodeSetup nodeSetup = NodeSetupCMD.nodeSetups.get(event.getPlayer());

        if (!nodeSetup.getChunkCoords().contains(chunkCoords)) {
            nodeSetup.addChunkCoords(chunkCoords);
            event.getPlayer().sendMessage("Claimed chunk x: " + chunkCoords.getX() + ", z: " + chunkCoords.getZ());
        }
    }

}
