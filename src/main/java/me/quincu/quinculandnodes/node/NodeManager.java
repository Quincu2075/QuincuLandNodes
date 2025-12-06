package me.quincu.quinculandnodes.node;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.listeners.*;
import me.quincu.quinculandnodes.node.spawn.SpawnManager;
import me.quincu.quinculandnodes.node.war.WarManager;
import me.quincu.quinculandnodes.util.ChunkCoords;
import me.quincu.quinculandnodes.util.MapRenderUtil;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class NodeManager {

    private HashMap<String, Node> nodes;
    private SpawnManager spawnManager;
    private WarManager warManager;
    private long lastPayment;

    private void issuePayments(){
        for (Node node : nodes.values()){

        }
    }

    public NodeManager(){
        this.nodes = new HashMap<>();
        //this.nodes.put("detonadia", MapRenderUtil.getDetoniaNode());
        //this.nodes.put("nethbay", MapRenderUtil.getNethbayNode());
        //this.nodes.put("tridentium", MapRenderUtil.getTridentiumNode());
        //this.nodes.put("zephyr", MapRenderUtil.getZephyrNode());

        Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                for (Node node : nodes.values()){
                    node.applyOwnerEffect();
                }
            }
        }, 40L, 40L);

        long lastPayment = QuincuLandNodes.t.nodesYaml.getLong("lastPayment");

        for (String nodeId : QuincuLandNodes.t.nodesYaml.getKeys(false)){

            if (nodeId.equalsIgnoreCase("lastPayment")) continue;

            String s = nodeId + ".";
            String name = QuincuLandNodes.t.nodesYaml.getString(s + "name");
            UUID owner = UUID.fromString(QuincuLandNodes.t.nodesYaml.getString(s + "uuid"));
            Location nodeSpawn = StringUtil.fromString(QuincuLandNodes.t.nodesYaml.getString(s + "nodeSpawn"));
            Location nodeBarrel = StringUtil.fromString(QuincuLandNodes.t.nodesYaml.getString(s + "nodeBarrel"));

            HashMap<UUID, Node.Rank> map = new HashMap<>();
            for (String playerEntry : QuincuLandNodes.t.nodesYaml.getStringList(s + "players")){

                String[] data = playerEntry.split(":");
                map.put(UUID.fromString(data[0]), Node.Rank.valueOf(data[1]));

            }

            String[] payData = QuincuLandNodes.t.nodesYaml.getString(s + "payout").split(":");
            NodePayout nodePayout = new NodePayout(Material.valueOf(payData[0]), Integer.parseInt(payData[1]));

            Location baseLoc1 = StringUtil.fromString(QuincuLandNodes.t.nodesYaml.getString(s + "baseLoc1"));
            Location baseLoc2 = StringUtil.fromString(QuincuLandNodes.t.nodesYaml.getString(s + "baseLoc2"));
            Color color = Color.RED;

            ArrayList<ChunkCoords> chunkCoords = new ArrayList<>();

            for (String chunkString : QuincuLandNodes.t.nodesYaml.getStringList(nodeId + ".chunks")){
                String[] chunkData = chunkString.split(":");
                int cX = Integer.parseInt(chunkData[0]);
                int cZ = Integer.parseInt(chunkData[1]);
                ChunkCoords coords = new ChunkCoords(cX, cZ);
                chunkCoords.add(coords);
            }

            Node node = new Node(name, owner, nodeSpawn, nodeBarrel, map, nodePayout, baseLoc1, baseLoc2, color, chunkCoords);

            String effectString = QuincuLandNodes.t.nodesYaml.getString(nodeId + ".effect");
            if (effectString != null){
                node.setNodeEffect(NodeEffect.get(effectString));
            }

            nodes.put(nodeId, node);
            node.displayChunks();

        }


        Bukkit.getPluginManager().registerEvents(new BlockBreakListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new BlockPlaceListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new BlockExplodeListener(this), QuincuLandNodes.t);
        //Bukkit.getPluginManager().registerEvents(new InteractListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new LandClaimListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new MonsterSpawnListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new MoveListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new WaterFlowListener(this), QuincuLandNodes.t);

        for (Node n : getNodes()){
            n.displayChunks();
            n.updateHologram();
        }

        this.spawnManager = new SpawnManager();
        this.warManager = new WarManager(this);

    }

    public WarManager getWarManager() {
        return warManager;
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }

    public Collection<Node> getNodes(){
        return nodes.values();
    }

    public Node getNode(String name){
        return this.nodes.get(name);
    }

    public Node getNode(ChunkCoords chunkCoords){
        for (Node node : this.nodes.values()){
            for (ChunkCoords cc : node.getChunks()){
                if (cc.equals(chunkCoords)) return node;
            }
        }
        return null;
    }

    public static final int MAX_NODES = 3;

    public void injectNode(String nodeId, Node node){
        this.nodes.put(nodeId, node);
        node.save(true);
    }

    public void unload(){
        for (Node n : this.getNodes()){
            n.save(false);
        }
        warManager.saveToConfig();
    }

}
