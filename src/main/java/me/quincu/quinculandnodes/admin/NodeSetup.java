package me.quincu.quinculandnodes.admin;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeEffect;
import me.quincu.quinculandnodes.node.NodePayout;
import me.quincu.quinculandnodes.util.ChunkCoords;
import org.bukkit.Location;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class NodeSetup {

    private Location protectedLoc1;
    private Location protectedLoc2;
    private Location nodeSpawn;
    private Location nodeBarrel;
    private ArrayList<ChunkCoords> chunkCoords;
    private NodePayout nodePayout;
    private NodeEffect nodeEffect;
    private UUID originalOwner;
    private String name;

    public NodeSetup(String name){
        this.name = name;
        this.protectedLoc1 = null;
        this.protectedLoc2 = null;
        this.nodeSpawn = null;
        this.nodeBarrel = null;
        this.chunkCoords = new ArrayList<>();
        this.nodePayout = null;
        this.originalOwner = null;
        this.nodeEffect = null;
    }

    public NodeEffect getNodeEffect() {
        return nodeEffect;
    }

    public void setNodeEffect(NodeEffect nodeEffect) {
        this.nodeEffect = nodeEffect;
    }

    public Location getNodeBarrel() {
        return nodeBarrel;
    }

    public void setNodeBarrel(Location nodeBarrel) {
        this.nodeBarrel = nodeBarrel;
    }

    public Location getProtectedLoc1() {
        return protectedLoc1;
    }

    public void setProtectedLoc1(Location protectedLoc1) {
        this.protectedLoc1 = protectedLoc1;
    }

    public Location getProtectedLoc2() {
        return protectedLoc2;
    }

    public void setProtectedLoc2(Location protectedLoc2) {
        this.protectedLoc2 = protectedLoc2;
    }

    public Location getNodeSpawn() {
        return nodeSpawn;
    }

    public void setNodeSpawn(Location nodeSpawn) {
        this.nodeSpawn = nodeSpawn;
    }


    public ArrayList<ChunkCoords> getChunkCoords() {
        return chunkCoords;
    }

    public void addChunkCoords(ChunkCoords cc){
        this.chunkCoords.add(cc);
    }

    public void setChunkCoords(ArrayList<ChunkCoords> chunkCoords) {
        this.chunkCoords = chunkCoords;
    }

    public NodePayout getNodePayout() {
        return nodePayout;
    }

    public void setNodePayout(NodePayout nodePayout) {
        this.nodePayout = nodePayout;
    }

    public UUID getOriginalOwner() {
        return originalOwner;
    }

    public void setOriginalOwner(UUID originalOwner) {
        this.originalOwner = originalOwner;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean injectNode(){

        if (name == null || protectedLoc1 == null || protectedLoc2 == null || nodeSpawn == null || nodeBarrel == null || chunkCoords.isEmpty() || nodePayout == null || originalOwner == null) return false;

        String nodeId = name.toLowerCase();

        Node node = new Node(name, originalOwner, nodeSpawn, nodeBarrel, new HashMap<>(), nodePayout, protectedLoc1, protectedLoc2, Color.RED, chunkCoords);
        node.setNodeEffect(nodeEffect);
        QuincuLandNodes.t.getNodeManager().injectNode(nodeId, node);
        return true;
    }

    private String bL1(){
        if (protectedLoc1 != null){
            return "&aBase Loc 1";
        }else {
            return "&cBase Loc 1";
        }
    }

    private String bL2(){
        if (protectedLoc1 != null){
            return "&aBase Loc 2";
        }else {
            return "&cBase Loc 2";
        }
    }

    private String nS(){
        if (nodeSpawn != null){
            return "&aNode Spawn";
        }else {
            return "&cNode Spawn";
        }
    }

    private String nN(){
        if (name != null){
            return "&aNode Name";
        }else {
            return "&cNode Name";
        }
    }

    private String nB(){
        if (nodeBarrel != null){
            return "&aNode Barrel";
        }else {
            return "&cNode Barrel";
        }
    }

    private String cc(){
        if (!chunkCoords.isEmpty()){
            return "&aNode Chunks";
        }else {
            return "&cNode Chunks";
        }
    }

    private String nP(){
        if (nodePayout != null){
            return "&aNode Payout";
        }else {
            return "&cNode Payout";
        }
    }

    private String o(){
        if (originalOwner != null){
            return "&aOwner";
        }else {
            return "&cOwner";
        }
    }

    public String statusMsg(){
        return "&9Node Setup" +
                "&f- " + nN() +
                "&f- " + nS() +
                "&f- " + nB() +
                "&f- " + bL1() +
                "&f- " + bL2() +
                "&f- " + cc() +
                "&f- " + nP() +
                "&f- " + o();
    }
}
