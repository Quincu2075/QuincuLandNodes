package me.quincu.quinculandnodes.node;

import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class DetonadiaNode extends Node{

    private ArrayList<Location> protectedLocs;

    public DetonadiaNode(String name, UUID owner, Location nodeSpawn, Location nodeBarrel, HashMap<UUID, Rank> players) {
        super(name, owner, nodeSpawn, nodeBarrel, players, new NodePayout(Material.TNT, 16), null, null, Color.RED, null);

        protectedLocs = new ArrayList<>();
        World w = nodeBarrel.getWorld();
        for (int x = -202; x < -197; x++){
            for (int z = -1321; z < -1316; z++){
                for (int y = 64; y < 69; y++){
                    protectedLocs.add(new Location(w, x,y,z));
                }
            }
        }
    }

    @Override
    public ArrayList<Location> getProtectedLocs() {
        return protectedLocs;
    }


    public ArrayList<ChunkCoords> chunks(){
        //-9 -80
        //-16 -85
        ArrayList<ChunkCoords> coords = new ArrayList<>();


        for (int x = -16; x < -8; x++){
            for (int z = -85; z < -79; z++){
                coords.add(new ChunkCoords(x,z));
            }
        }

        return coords;
    }
}
