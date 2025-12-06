package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.UUID;

public class BlockPlaceListener implements Listener {

    private NodeManager nodeManager;

    public BlockPlaceListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlace(BlockPlaceEvent event){
        if (event.isCancelled()) return;
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        Location l = event.getBlock().getLocation();

        for (Node n : nodeManager.getNodes()){
            for (Location loc : n.getProtectedLocs()){
                if (l.equals(loc)){
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(ChatColor.RED + "This block is a default node block! You can't place it!");
                    return;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlaceTwo(BlockPlaceEvent event){
        if (event.isCancelled())return;
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;


        Chunk c = event.getBlock().getChunk();
        int x = c.getX();
        int z = c.getZ();
        UUID u = event.getPlayer().getUniqueId();

        for (Node n : nodeManager.getNodes()){
            if (n.getWar() != null && n.getWar().getPhase().isFighting() && (n.getWar().getDefendingPlayers().contains(u) || n.getWar().getAttackingPlayers().contains(u))) {
                if (QuincuLandNodes.t.getNodeManager().getWarManager().getPlaceable().contains(event.getBlock().getType())) {
                    continue;
                }
            }
            for (ChunkCoords coords : n.getChunks()){
                int cX = coords.getX();
                int cZ = coords.getZ();

                if (cX == x && cZ == z){
                    if (n.getRank(event.getPlayer().getUniqueId()) != Node.Rank.NONE) return;
                    event.getPlayer().sendMessage(ChatColor.RED + "You don't have permission to place this block in this node!");
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTntCooldown(BlockPlaceEvent event){
        if (event.getBlockPlaced().getType() != Material.TNT) return;
        Player player = event.getPlayer();
        for (NodeWar nodeWar : nodeManager.getWarManager().getActiveWars()){
            if (nodeWar.getAttackingPlayers().contains(player.getUniqueId()) || nodeWar.getDefendingPlayers().contains(player.getUniqueId())){
                player.setCooldown(Material.TNT, 50);
                return;
            }
        }
    }

}
