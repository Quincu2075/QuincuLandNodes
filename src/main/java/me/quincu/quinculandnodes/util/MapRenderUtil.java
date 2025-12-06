package me.quincu.quinculandnodes.util;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import xyz.jpenilla.squaremap.api.Key;
import xyz.jpenilla.squaremap.api.Point;
import xyz.jpenilla.squaremap.api.marker.Icon;
import xyz.jpenilla.squaremap.api.marker.Marker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class MapRenderUtil {

    public static void renderTNT(){
        Point point = Point.point(-201, -1318);
        Key key = Key.key("tnt");
        Icon icon = (Icon) Marker.icon(point, key, 22);
        QuincuLandNodes.t.layerProvider.addMarker(key, icon);
    }

    public static DetonadiaNode getDetoniaNode(){

        World w = Bukkit.getWorld("world");
        Location spawn = new Location(w, -200.5, 65, -1317.5);
        Location barrelLocation = new Location(w, -199, 65, -1320);

        String key = "detonadia";
        UUID uuid = UUID.fromString(QuincuLandNodes.t.getConfig().getString(key));

        HashMap<UUID, Node.Rank> players = new HashMap<>();

        for (String s : QuincuLandNodes.t.getConfig().getStringList(key + "Players")){
            String[] data = s.split(":");
            UUID uuid1 = UUID.fromString(data[0]);
            Node.Rank rank = Node.Rank.valueOf(data[1]);
            players.put(uuid1, rank);
        }

        return new DetonadiaNode("Detonadia", uuid, spawn,barrelLocation, players);

    }

    public static void renderNeth(){
        Point point = Point.point(-1243, 865);
        Key key = Key.key("neth");
        Icon icon = (Icon) Marker.icon(point, key, 22);
        QuincuLandNodes.t.layerProvider.addMarker(key, icon);
    }

    public static NethbayNode getNethbayNode(){

        String key = "nethbay";
        UUID uuid = UUID.fromString(QuincuLandNodes.t.getConfig().getString(key));

        HashMap<UUID, Node.Rank> players = new HashMap<>();

        for (String s : QuincuLandNodes.t.getConfig().getStringList(key + "Players")){
            String[] data = s.split(":");
            UUID uuid1 = UUID.fromString(data[0]);
            Node.Rank rank = Node.Rank.valueOf(data[1]);
            players.put(uuid1, rank);
        }

        return new NethbayNode("Nethbay", uuid, players, new NodePayout(Material.NETHERITE_INGOT, 2));

    }

    public static void renderTrident(){
        Point point = Point.point(-660, -648);
        Key key = Key.key("trident");
        Icon icon = (Icon) Marker.icon(point, key, 22);
        QuincuLandNodes.t.layerProvider.addMarker(key, icon);
    }

    public static TridentiumNode getTridentiumNode(){

        String key = "tridentium";
        UUID uuid = UUID.fromString(QuincuLandNodes.t.getConfig().getString(key));

        HashMap<UUID, Node.Rank> players = new HashMap<>();

        for (String s : QuincuLandNodes.t.getConfig().getStringList(key + "Players")){
            String[] data = s.split(":");
            UUID uuid1 = UUID.fromString(data[0]);
            Node.Rank rank = Node.Rank.valueOf(data[1]);
            players.put(uuid1, rank);
        }

        return new TridentiumNode("Tridentium", uuid, players, new NodePayout(Material.TRIDENT, 1));

    }

    public static void renderGP(){
        Point point = Point.point(1352, 280);
        Key key = Key.key("gp");
        Icon icon = (Icon) Marker.icon(point, key, 25);
        QuincuLandNodes.t.layerProvider.addMarker(key, icon);
    }

    public static ZephyrNode getZephyrNode(){

        String key = "zephyr";
        UUID uuid = UUID.fromString(QuincuLandNodes.t.getConfig().getString(key));

        HashMap<UUID, Node.Rank> players = new HashMap<>();

        for (String s : QuincuLandNodes.t.getConfig().getStringList(key + "Players")){
            String[] data = s.split(":");
            UUID uuid1 = UUID.fromString(data[0]);
            Node.Rank rank = Node.Rank.valueOf(data[1]);
            players.put(uuid1, rank);
        }

        return new ZephyrNode("Zephyr", uuid, players);

    }
}
