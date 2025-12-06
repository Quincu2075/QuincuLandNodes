package me.quincu.quinculandnodes.node;

import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodePayout;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class TridentiumNode extends Node {

    private ArrayList<Location> protectedLocs;

    public TridentiumNode(String name, UUID owner, HashMap<UUID, Rank> players, NodePayout nodePayout) {
        super(name, owner, new Location(Bukkit.getWorld("world"),-661.5, 72, -645.5), new Location(Bukkit.getWorld("world"),-660, 72, -648), players, nodePayout, null, null, Color.RED, null);

        protectedLocs = new ArrayList<>();
        World w = getNodeBarrel().getWorld();
        for (int x = -663; x < -658; x++){
            for (int z = -649; z < -644; z++){
                for (int y = 71; y < 74; y++){
                    protectedLocs.add(new Location(w, x,y,z));
                }
            }
        }
    }


    public ArrayList<ChunkCoords> chunks() {
        ArrayList<ChunkCoords> coords = new ArrayList<>();

        for (int x = -49; x < -37; x++){
            for (int z = -45; z < -36; z++){
                coords.add(new ChunkCoords(x,z));
            }
        }

        coords.add(new ChunkCoords(-49, -46));
        coords.add(new ChunkCoords(-48, -46));
        coords.add(new ChunkCoords(-47, -46));

        coords.add(new ChunkCoords(-41, -46));
        coords.add(new ChunkCoords(-40, -46));
        coords.add(new ChunkCoords(-39, -46));
        coords.add(new ChunkCoords(-38, -46));

        coords.add(new ChunkCoords(-41, -47));
        coords.add(new ChunkCoords(-40, -47));
        coords.add(new ChunkCoords(-39, -47));
        coords.add(new ChunkCoords(-38, -47));

        coords.add(new ChunkCoords(-41, -48));
        coords.add(new ChunkCoords(-40, -48));
        coords.add(new ChunkCoords(-39, -48));
        coords.add(new ChunkCoords(-38, -48));

        coords.add(new ChunkCoords(-40, -49));
        coords.add(new ChunkCoords(-39, -49));
        coords.add(new ChunkCoords(-38, -49));

        coords.add(new ChunkCoords(-40, -50));
        coords.add(new ChunkCoords(-39, -50));
        coords.add(new ChunkCoords(-38, -50));

        return coords;
    }

}
