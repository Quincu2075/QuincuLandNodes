package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.node.war.cap.CapturePoint;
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

import java.util.UUID;

public class BlockBreakListener implements Listener {

    private NodeManager nodeManager;

    public BlockBreakListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        Location l = event.getBlock().getLocation();

        for (Node n : nodeManager.getNodes()) {
            //QuincuLandNodes.t.getLogger().info("block-break node - " + n.getName() + " - s: " + n.getProtectedLocs().size());
            for (Location loc : n.getProtectedLocs()) {
                if (l.equals(loc)) {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(ChatColor.RED + "This block is a default node block! You can't break it!");
                    return;

                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onBreakTwo(BlockBreakEvent event){
        if (event.isCancelled())return;
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;


        Chunk c = event.getBlock().getChunk();
        int x = c.getX();
        int z = c.getZ();
        UUID u = event.getPlayer().getUniqueId();

        for (Node n : nodeManager.getNodes()){
            if (n.getWar() != null && n.getWar().getPhase().isFighting() && (n.getWar().getDefendingPlayers().contains(u) || n.getWar().getAttackingPlayers().contains(u))) {
                if (QuincuLandNodes.t.getNodeManager().getWarManager().getBreakable().contains(event.getBlock().getType()) || isAdjCap(event.getBlock(), n.getWar())) {
                    continue;
                }
            }
            for (ChunkCoords coords : n.getChunks()){
                int cX = coords.getX();
                int cZ = coords.getZ();

                if (cX == x && cZ == z){

                    if (n.getRank(u) != Node.Rank.NONE) return;
                    event.getPlayer().sendMessage(ChatColor.RED + "You don't have permission to break this block in this node!");
                    event.setCancelled(true);
                }
            }
        }
    }

    private boolean isAdjCap(Block attemptBreak, NodeWar nodeWar){
        Location[] checkLocs = new Location[]{
                attemptBreak.getLocation().clone().add(0,-1,0),
                attemptBreak.getLocation().clone().add(0,1,0),
                attemptBreak.getLocation().clone().add(1,0,0),
                attemptBreak.getLocation().clone().add(-1,0,0),
                attemptBreak.getLocation().clone().add(0,0,1),
                attemptBreak.getLocation().clone().add(0,0,-1)
        };

        for (Location l : checkLocs){
            for (CapturePoint capturePoint : nodeWar.getCapturePoints()){
                if (capturePoint.isInCap(l)) {
                    return true;
                }
            }
        }

        return false;
    }

}
