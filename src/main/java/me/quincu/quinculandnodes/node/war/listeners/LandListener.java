package me.quincu.quinculandnodes.node.war.listeners;

import me.angeschossen.lands.api.events.ChunkDeleteEvent;
import me.angeschossen.lands.api.events.ChunkPreClaimEvent;
import me.angeschossen.lands.api.events.LandTrustPlayerEvent;
import me.angeschossen.lands.api.events.land.DeleteReason;
import me.angeschossen.lands.api.events.land.claiming.selection.LandUnclaimSelectionEvent;
import me.angeschossen.lands.api.events.role.RoleEvent;
import me.angeschossen.lands.api.land.Container;
import me.angeschossen.lands.api.land.Land;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.node.war.WarEntity;
import me.quincu.quinculandnodes.node.war.WarManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class LandListener implements Listener {

    private WarManager warManager;

    public LandListener(WarManager warManager){
        this.warManager = warManager;
    }

    @EventHandler
    public void onTrust(LandTrustPlayerEvent event){
        if (event.isCancelled()) return;
        if (warManager.isLandAtWar(event.getLand())) event.setCancelled(true);
    }

    @EventHandler
    public void onClaim(ChunkPreClaimEvent event){
        if (event.isCancelled()) return;
        if (warManager.isLandAtWar(event.getLand())) event.setCancelled(true);
    }

    @EventHandler
    public void onUnclaim(ChunkDeleteEvent event){
        if (event.getReason() == DeleteReason.ADMIN) return;
        if (event.getReason() == DeleteReason.WAR_CAPTURED) return;
        if (event.getReason() == DeleteReason.DEFAULT) {
            for (NodeWar war : warManager.getActiveWars()) {
                if (!war.getAttacker().getType().equals(WarEntity.Type.LAND)) continue;
                Land land = war.getAttacker().getLand();
                if (event.getLand().getName().equalsIgnoreCase(land.getName())) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }


}
