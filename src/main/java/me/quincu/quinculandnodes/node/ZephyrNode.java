package me.quincu.quinculandnodes.node;

import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class ZephyrNode extends Node{

    private ArrayList<Location> protectedLocs;

    public ZephyrNode(String name, UUID owner, HashMap<UUID, Rank> players) {
        super(name, owner, new Location(Bukkit.getWorld("world"), 1352.5, 102, 279.5), new Location(Bukkit.getWorld("world"), 1354, 102, 308), players, new NodePayout(Material.GUNPOWDER, 24), null, null, Color.RED, null);


        protectedLocs = new ArrayList<>();
        World w = getNodeBarrel().getWorld();
        for (int x = 1351; x < 1356; x++){
            for (int z = 276; z < 281; z++){
                for (int y = 101; y < 105; y++){
                    protectedLocs.add(new Location(w, x,y,z));
                }
            }
        }
    }

    @Override
    public ArrayList<Location> getProtectedLocs() {
        return protectedLocs;
    }


    public ArrayList<ChunkCoords> chunks() {
        ArrayList<ChunkCoords> coords = new ArrayList<>();

        coords.add(new ChunkCoords(88, 19));
        coords.add(new ChunkCoords(88, 18));

        coords.add(new ChunkCoords(87, 19));
        coords.add(new ChunkCoords(87, 18));
        coords.add(new ChunkCoords(87, 17));

        for (int i = 15; i < 20; i++){
            coords.add(new ChunkCoords(86, i));
        }

        for (int i = 14; i < 20; i++){
            coords.add(new ChunkCoords(85, i));
        }

        coords.add(new ChunkCoords(85, 11));

        for (int i = 10; i < 20; i++){
            coords.add(new ChunkCoords(84, i));
        }

        for (int i = 10; i < 20; i++){
            coords.add(new ChunkCoords(83, i));
        }

        for (int i = 10; i < 20; i++){
            coords.add(new ChunkCoords(82, i));
        }

        return coords;
    }
}
