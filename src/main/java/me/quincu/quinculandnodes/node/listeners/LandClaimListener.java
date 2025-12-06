package me.quincu.quinculandnodes.node.listeners;

import me.angeschossen.lands.api.events.ChunkDeleteEvent;
import me.angeschossen.lands.api.events.ChunkPreClaimEvent;
import me.angeschossen.lands.api.events.LandCreateEvent;
import me.angeschossen.lands.api.land.Container;
import me.angeschossen.lands.api.land.Land;
import me.angeschossen.lands.api.land.enums.LandType;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.UUID;

public class LandClaimListener implements Listener {

    private NodeManager nodeManager;

    public LandClaimListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClaim(ChunkPreClaimEvent event){
        if (event.isCancelled()) return;
        int x = event.getX();
        int z = event.getZ();
        ArrayList<ChunkCoords> checks = new ArrayList<>();
        checks.add(new ChunkCoords(x,z));
        checks.add(new ChunkCoords(x + 1,z + 1));
        checks.add(new ChunkCoords(x - 1,z + 1));
        checks.add(new ChunkCoords(x + 1,z - 1));
        checks.add(new ChunkCoords(x - 1,z - 1));
        for (Node n : nodeManager.getNodes()){
            for (ChunkCoords coords : n.getChunks()){
                for (ChunkCoords checkChunk : checks){
                    int cX = coords.getX();
                    int cZ = coords.getZ();

                    if (cX == checkChunk.getX() && cZ == checkChunk.getZ()){
                        event.setCancelled(true);
                        return;
                    }
                }
            }
        }
    }

    @EventHandler
    public void onChunkDelete(ChunkDeleteEvent event){
        if (!QuincuLandNodes.t.getConfig().getBoolean("onlyCamps")) return;
        Land land = event.getLand();
        if (event.getLandPlayer() == null || event.getLandPlayer().getPlayer().isOp()) return;
        if (land.getLandType() == LandType.CAMP) event.setCancelled(true);
    }

    //Dont need to check for land creations when land pre claim event covers it!
    //@EventHandler(priority = EventPriority.HIGH)
    //public void onCreate(LandCreateEvent event){
    //    Land land = event.getLand();
    //    Chunk centerChunk = land.getSpawn().getChunk();
    //    int x = centerChunk.getX();
    //    int z = centerChunk.getZ();
    //
    //    for (Node n : nodeManager.getNodes()){
    //        for (ChunkCoords coords : n.getChunks()){
    //            int cX = coords.getX();
    //            int cZ = coords.getZ();
//
    //            if (cX == x && cZ == z){
    //                UUID uuid = land.getOwnerUID();
    //                Player player = Bukkit.getPlayer(uuid);
    //                if (player != null){
    //                    player.sendMessage(ChatColor.RED + "You can't create claims at or around a node/tile!");
    //                }
    //                event.setCancelled(true);
    //                return;
    //            }
    //        }
    //    }
    //}

}
