package me.quincu.quinculandnodes.node.war;

import me.angeschossen.lands.api.events.ChunkDeleteEvent;
import me.angeschossen.lands.api.events.land.DeleteReason;
import me.angeschossen.lands.api.land.Land;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.checkerframework.checker.units.qual.N;

import java.util.ArrayList;
import java.util.UUID;

public class WarEntity {

    private Type type;
    private Land land;
    private Node node;

    public WarEntity(Type type, Land land, Node node){
        this.type = type;
        this.land = land;
        this.node = node;
    }

    public Type getType() {
        return type;
    }

    public Land getLand() {
        return land;
    }

    public Node getNode() {
        return node;
    }

    public ArrayList<UUID> getMembers(){
        if (type == Type.NODE){
            ArrayList<UUID> people = new ArrayList<>();
            people.addAll(node.getPlayers());
            people.add(node.getOwner());
            return people;
        }else {
            ArrayList<UUID> people = new ArrayList<>();
            people.addAll(land.getTrustedPlayers());
            return people;
        }
    }

    public void setOwner(UUID uuid){
        if (type == Type.NODE){
            node.setOwner(uuid);
        }else {
            land.setOwner(uuid);
        }
    }

    public UUID getOwner(){
        if (type == Type.NODE){
            return node.getOwner();
        }else {
            return land.getOwnerUID();
        }
    }

    public String getName(){
        if (type == Type.NODE){
            return node.getName();
        }else {
            return land.getName();
        }
    }

    public int getChunks(){
        if (type == Type.NODE){
            return node.getChunks().size();
        }else {
            return land.getChunksAmount();
        }
    }

    public void setWar(NodeWar nodeWar){
        if (type != Type.NODE) return;
        this.node.setWar(nodeWar);
    }

    public void unclaim(ChunkCoords chunk){
        if (type == Type.NODE){
            node.unclaim(chunk);
        }else {
            int cX = chunk.getX();
            int cZ = chunk.getZ();
            land.unclaimChunk(Bukkit.getWorld("world"), cX, cZ, null);
        }
    }

    public boolean isOwner(UUID playerUUID){
        if (type == Type.NODE){
            return this.node.getOwner().equals(playerUUID);
        }else {
            return this.land.getOwnerUID().equals(playerUUID);
        }
    }

    public boolean isClaimed(ChunkCoords coords){
        if (type == Type.NODE){
            return node.isClaimed(coords);
        }else {
            int cX = coords.getX();
            int cZ = coords.getZ();
            World w = Bukkit.getWorld("world");
            return land.hasChunk(w,cX,cZ);
        }
    }

    public void unsetWar(){
        if (type == Type.NODE){
            node.setWar(null);
        }
    }

    public void untrust(Player player){
        if (type == Type.NODE){
            if (!node.getOwner().equals(player.getUniqueId())) {
                node.removePlayer(player.getUniqueId());
            }
        }else {
            if (!land.getOwnerUID().equals(player.getUniqueId())) {
                land.untrustPlayer(player.getUniqueId());
            }
        }
    }

    @Override
    public String toString(){
        if (type == Type.NODE){
            return type.toString() + ";" + node.getName().toLowerCase();
        }else {
            return type.toString() + ";" + land.getName();
        }
    }

    public static enum Type{
        LAND,
        NODE
    }

    public static WarEntity fromString(String string){
        if (string.equalsIgnoreCase("none")) return null;
        String[] data = string.split(";");
        if (data[0].equalsIgnoreCase("land")){
            return new WarEntity(Type.LAND, QuincuLandNodes.t.getLands().getLandByName(data[1]), null);
        }else {
            return new WarEntity(Type.NODE, null, QuincuLandNodes.t.getNodeManager().getNode(data[1]));
        }
    }

}
