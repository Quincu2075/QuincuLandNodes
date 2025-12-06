package me.quincu.quinculandnodes.node.war.listeners;

import me.angeschossen.lands.api.land.Land;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.node.war.WarManager;
import me.quincu.quinculandnodes.node.war.cap.CapturePoint;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class LandGuardListener implements Listener {

    private WarManager warManager;

    public LandGuardListener(WarManager warManager){
        this.warManager = warManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBreak(BlockBreakEvent event){
        if (event.isCancelled()) return;
        Chunk c = event.getBlock().getChunk();
        Land l = QuincuLandNodes.t.getLands().getLandByChunk(c.getWorld(), c.getX(), c.getZ());
        if (l == null) return;
        if (!warManager.isLandAtWar(l)) return;
        NodeWar nodeWar = warManager.getWar(l);
        boolean bool = warManager.getPlaceable().contains(event.getBlock().getType());
        if (l.getTrustedPlayers().contains(event.getPlayer().getUniqueId())) return;
        if (isAdjCap(event.getBlock(), nodeWar)) return;
        if (!bool) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "You can't break this block in a Nodes War!");
        }
    }


    @EventHandler(priority = EventPriority.HIGH)
    public void onPlace(BlockPlaceEvent event){
        if (event.isCancelled()) return;
        Chunk c = event.getBlock().getChunk();
        Land l = QuincuLandNodes.t.getLands().getLandByChunk(c.getWorld(), c.getX(), c.getZ());
        if (l == null) return;
        if (!warManager.isLandAtWar(l)) return;
        boolean bool = warManager.getPlaceable().contains(event.getBlock().getType());
        if (l.getTrustedPlayers().contains(event.getPlayer().getUniqueId())) return;
        if (!bool) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "You can't place this block in a Nodes War!");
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
