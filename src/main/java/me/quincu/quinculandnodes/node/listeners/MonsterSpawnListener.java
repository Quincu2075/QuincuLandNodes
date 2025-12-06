package me.quincu.quinculandnodes.node.listeners;

import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;

import java.util.ArrayList;

public class MonsterSpawnListener implements Listener {

    private NodeManager nodeManager;
    private ArrayList<EntityType> blacklisted;

    public MonsterSpawnListener(NodeManager nodeManager){
        this.nodeManager = nodeManager;

        this.blacklisted = new ArrayList<>();
        this.blacklisted.add(EntityType.CREEPER);
        this.blacklisted.add(EntityType.DROWNED);
        this.blacklisted.add(EntityType.SKELETON);
        this.blacklisted.add(EntityType.SKELETON_HORSE);
        this.blacklisted.add(EntityType.ZOMBIE);
        this.blacklisted.add(EntityType.SPIDER);
        this.blacklisted.add(EntityType.CAVE_SPIDER);
        this.blacklisted.add(EntityType.WITCH);
        this.blacklisted.add(EntityType.PHANTOM);
        this.blacklisted.add(EntityType.ENDERMAN);
        this.blacklisted.add(EntityType.SILVERFISH);
        this.blacklisted.add(EntityType.BAT);
        this.blacklisted.add(EntityType.ZOMBIE_VILLAGER);

        this.blacklisted.add(EntityType.COW);
        this.blacklisted.add(EntityType.SHEEP);
        this.blacklisted.add(EntityType.WANDERING_TRADER);
        this.blacklisted.add(EntityType.TRADER_LLAMA);
        this.blacklisted.add(EntityType.PIG);
        this.blacklisted.add(EntityType.CHICKEN);
        this.blacklisted.add(EntityType.BEE);
    }

    @EventHandler
    public void onEntitySpawn(EntitySpawnEvent event){
        if (event.isCancelled())return;

        Location l = event.getLocation();
        int x = l.getChunk().getX();
        int z = l.getChunk().getZ();

        for (Node n : nodeManager.getNodes()){
            for (ChunkCoords coords : n.getChunks()){
                int cX = coords.getX();
                int cZ = coords.getZ();

                if (cX == x && cZ == z){
                    if (this.blacklisted.contains(event.getEntity().getType())) {
                        event.setCancelled(true);
                    }
                }
            }
        }

    }

}
