package me.quincu.quinculandnodes.node;

import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class NethbayNode extends Node{

    private ArrayList<Location> protectedLocs;

    public NethbayNode(String name, UUID owner, HashMap<UUID, Node.Rank> players, NodePayout nodePayout) {
        super(name, owner, new Location(Bukkit.getWorld("world"), -1244.5D, 66.0D, 867.5D), new Location(Bukkit.getWorld("world"), -1243.0D, 66.0D, 865.0D), players, nodePayout, null, null, Color.RED, null);
        this.protectedLocs = new ArrayList<>();
        World w = getNodeBarrel().getWorld();
        for (int x = -1246; x < -1241; x++) {
            for (int z = 864; z < 869; z++) {
                for (int y = 65; y < 68; y++) {
                    this.protectedLocs.add(new Location(w, x, y, z));
                }
            }
        }
    }

    public ArrayList<Location> getProtectedLocs() {
        return this.protectedLocs;
    }

    public ArrayList<ChunkCoords> chunks() {
        ArrayList<ChunkCoords> coords = new ArrayList<>();
        for (int x = -81; x < -70; x++) {
            for (int z = 51; z < 57; z++)
                coords.add(new ChunkCoords(x, z));
        }
        return coords;
    }
}
