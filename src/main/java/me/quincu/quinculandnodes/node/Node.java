package me.quincu.quinculandnodes.node;

import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.util.ChunkCoords;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import xyz.jpenilla.squaremap.api.Key;
import xyz.jpenilla.squaremap.api.Point;
import xyz.jpenilla.squaremap.api.marker.Marker;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class Node {

    private String name;
    private UUID owner;
    private HashMap<UUID, Rank> players;
    private ArrayList<Player> invites;
    private ArrayList<ChunkCoords> chunks; //Array of multiple x,z arrays with the chunks.
    private Location nodeSpawn;
    private Location nodeBarrel;
    private Location baseLoc1;
    private Location baseLoc2;
    private Color color;
    private NodePayout nodePayout;
    private ArrayList<Location> protectedLocs;
    private NodeWar war;
    private NodeEffect nodeEffect;

    public Node(String name, UUID owner, Location nodeSpawn, Location nodeBarrel, HashMap<UUID, Rank> players, NodePayout nodePayout, Location baseLoc1, Location baseLoc2, Color color, ArrayList<ChunkCoords> chunks){
        this.owner = owner;
        this.nodeSpawn = nodeSpawn;
        this.nodeBarrel = nodeBarrel;
        this.name = name;
        this.players = players;
        this.nodePayout = nodePayout;
        this.war = null;
        this.invites = new ArrayList<>();
        this.baseLoc1 = baseLoc1;
        this.baseLoc2 = baseLoc2;
        this.color = color;
        this.chunks = chunks;
        this.nodeEffect = null;

        this.protectedLocs = new ArrayList<>();

        int smallX = Math.min(baseLoc1.getBlockX(), baseLoc2.getBlockX());
        int bigX = Math.max(baseLoc2.getBlockX(), baseLoc1.getBlockX());
        int smallY = Math.min(baseLoc1.getBlockY(), baseLoc2.getBlockY());
        int bigY = Math.max(baseLoc2.getBlockY(), baseLoc1.getBlockY());
        int smallZ = Math.min(baseLoc1.getBlockZ(), baseLoc2.getBlockZ());
        int bigZ = Math.max(baseLoc2.getBlockZ(), baseLoc1.getBlockZ());

        for (int addX = 0; addX <= (bigX - smallX); addX++){
            for (int addY = 0; addY <= (bigY - smallY); addY++){
                for (int addZ = 0; addZ <= (bigZ - smallZ); addZ++){

                    Location location = new Location(baseLoc1.getWorld(), smallX + addX, smallY + addY, smallZ + addZ);
                    QuincuLandNodes.t.getLogger().warning("Nl - " + location.toString());
                    this.protectedLocs.add(location);

                }
            }
        }

    }

    public void applyOwnerEffect(){
        List<UUID> players = new ArrayList<>();
        players.add(getOwner());
        for (UUID uuid : this.players.keySet()){
            Rank rank = getRank(uuid);
            if (rank == Rank.CO_OWNER) players.add(uuid);
        }
        for (UUID owner : players) {
            Player player = Bukkit.getPlayer(owner);
            if (player == null) continue;
            if (nodeEffect != null) nodeEffect.apply(player);
        }
    }

    public void setNodeEffect(NodeEffect nodeEffect) {
        this.nodeEffect = nodeEffect;
    }

    public NodeEffect getNodeEffect() {
        return nodeEffect;
    }

    public void reclaimAll(){

        ArrayList<ChunkCoords> chunkCoords = new ArrayList<>();

        for (String chunkString : QuincuLandNodes.t.nodesYaml.getStringList(name.toLowerCase() + ".chunks")){
            String[] chunkData = chunkString.split(":");
            int cX = Integer.parseInt(chunkData[0]);
            int cZ = Integer.parseInt(chunkData[1]);
            ChunkCoords coords = new ChunkCoords(cX, cZ);
            chunkCoords.add(coords);
        }

        this.chunks = chunkCoords;
    }

    public void unclaim(ChunkCoords chunk){
        this.chunks.remove(chunk);
    }

    public boolean isClaimed(ChunkCoords chunk){
        for (ChunkCoords coords : chunks) {
            if (coords.getX() == chunk.getX() && coords.getZ() == chunk.getZ()) return true;
        }
        return false;
    }

    public void setWar(NodeWar nodeWar){
        this.war = nodeWar;
    }

    public boolean isFightingInWar(){
        if (this.war == null) return false;
        return this.war.getPhase().isFighting();
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    public ArrayList<Player> getInvites() {
        return invites;
    }

    public void denyInvite(Player invited){
        this.invites.remove(invited);
    }

    public void acceptInvite(Player player){
        this.invites.remove(player);
        addPlayer(player.getUniqueId());
    }

    public void addPlayer(UUID uuid){
        for (Player player1 : Bukkit.getOnlinePlayers()){
            if (getRank(player1.getUniqueId()) == Rank.NONE) continue;
            player1.sendMessage(StringUtil.color("&8[&9Nodes&8] &f" + Bukkit.getOfflinePlayer(uuid).getName() + " has joined &9Node &2" + name + "&f!"));
        }
        this.players.put(uuid, Rank.MEMBER);
        save(false);
    }

    public void removePlayer(UUID player){
        for (Player player1 : Bukkit.getOnlinePlayers()){
            if (getRank(player) == Rank.NONE) continue;
            player1.sendMessage(StringUtil.color("&8[&9Nodes&8] &f" + Bukkit.getOfflinePlayer(player).getName() + " has left &9Node &2" + name + "&f!"));
        }
        this.players.remove(player);
        save(false);
    }

    public static final int MAX_CO_OWNERS = 3;

    public void promotePlayer(UUID uuid, Player attemptPlayer){
        if (getRank(uuid) == Rank.NONE) return;
        Rank rank = this.players.remove(uuid);

        if (rank.nextUp() == Rank.CO_OWNER){
            int count = 0;
            for (Rank rank1 : players.values()){
                if (rank1 == Rank.CO_OWNER) count++;
            }

            if (count >= MAX_CO_OWNERS){
                attemptPlayer.sendMessage(StringUtil.color("&8[&9Nodes&8] &fMax number of &cCo-Owner(s) &fhas already been reached! &8Max: " + MAX_CO_OWNERS));
                this.players.put(uuid, rank);
                return;
            }
        }

        this.players.put(uuid, rank.nextUp());

        for (Player player1 : Bukkit.getOnlinePlayers()){
            if (getRank(player1.getUniqueId()) == Rank.NONE) continue;
            player1.sendMessage(StringUtil.color("&8[&9Nodes&8] &f" + Bukkit.getOfflinePlayer(uuid).getName() + " has been &6promoted&f in &9Node &2" + name + "&f!"));
        }
        save(false);
    }

    public void demotePlayer(UUID uuid){
        if (getRank(uuid) == Rank.MEMBER) return;
        Rank rank = this.players.remove(uuid);
        this.players.put(uuid, rank.nextDown());

        for (Player player1 : Bukkit.getOnlinePlayers()){
            if (getRank(player1.getUniqueId()) == Rank.NONE) continue;
            player1.sendMessage(StringUtil.color("&8[&9Nodes&8] &f" + Bukkit.getOfflinePlayer(uuid).getName() + " has been &cdemoted&f in &9Node &2" + name + "&f!"));
        }
        save(false);
    }

    public void save(boolean chunkSave){
        String nodeId = name.toLowerCase();

        YamlConfiguration conf = QuincuLandNodes.t.nodesYaml;
        conf.set(nodeId + ".uuid", owner.toString());
        conf.set(nodeId + ".nodeSpawn", StringUtil.fromLocation(nodeSpawn));
        conf.set(nodeId + ".nodeBarrel", StringUtil.fromLocation(nodeBarrel));

        List<String> playersList = new ArrayList<>();
        for (UUID uuid : players.keySet()){
            Rank rank = players.get(uuid);

            playersList.add(uuid.toString() + ":" + rank);
        }

        conf.set(nodeId + ".players", playersList);

        conf.set(nodeId + ".payout", nodePayout.getMaterial().toString() + ":" + nodePayout.getAmount());

        conf.set(nodeId + ".baseLoc1", StringUtil.fromLocation(baseLoc1));
        conf.set(nodeId + ".baseLoc2", StringUtil.fromLocation(baseLoc2));
        conf.set(nodeId + ".name", name);

        if (chunkSave) {
            List<String> chuckStrings = new ArrayList<>();
            for (ChunkCoords cc : chunks) {
                chuckStrings.add(cc.getX() + ":" + cc.getZ());
            }

            conf.set(nodeId + ".chunks", chuckStrings);
        }

        if (nodeEffect != null){
            conf.set(nodeId + ".effect", nodeEffect.toString());
        }

        try {
            conf.save(QuincuLandNodes.t.nodesFile);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void save2(){
        String ownerKey = name.toLowerCase();
        String playersKey = ownerKey + "Players";

        File file = new File(QuincuLandNodes.t.getDataFolder(), "config.yml");
        YamlConfiguration yamlConfiguration = YamlConfiguration.loadConfiguration(file);

        yamlConfiguration.set(ownerKey, owner.toString());

        List<String> playersList = new ArrayList<>();
        for (UUID uuid : this.players.keySet()){
            Rank rank = this.players.get(uuid);
            String data = uuid.toString() + ":" + rank.toString();
            playersList.add(data);
        }

        yamlConfiguration.set(playersKey, playersList);
        try {
            yamlConfiguration.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void addInvite(Player player){
        this.invites.add(player);
    }

    public NodeWar getWar() {
        return war;
    }

    public Set<UUID> getPlayers() {
        return players.keySet();
    }

    @NotNull
    public Rank getRank(UUID player){
        if (this.owner.equals(player)) return Rank.OWNER;
        if (!this.players.containsKey(player)) return Rank.NONE;
        return this.players.get(player);
    }

    public NodePayout getNodePayout() {
        return nodePayout;
    }

    public void updateHologram(){
        TextHologramData hologramData = new TextHologramData(name + "hologram", nodeBarrel.clone().add(0.5, 2.32, 0.5));
        hologramData.setBillboard(Display.Billboard.CENTER);
        hologramData.setSeeThrough(false);
        hologramData.removeLine(0);
        hologramData.setPersistent(true);
        hologramData.setVisibilityDistance(30);
        hologramData.addLine(ChatColor.translateAlternateColorCodes('&', "&9Node &2" + name));
        hologramData.addLine(ChatColor.translateAlternateColorCodes('&', "&4Owner &f" + getOwnerUsername()));
        hologramData.addLine(ChatColor.translateAlternateColorCodes('&', "&6Reward &f" + getNodePayout().getAmount() + "x " + getNodePayout().getMaterial().toString()));
        hologramData.addLine(ChatColor.translateAlternateColorCodes('&', "&cNext War &fNone"));
        Vector3f scale = hologramData.getScale();
        scale.mul(0.85f);
        hologramData.setScale(scale);

        Optional<Hologram> hologram = QuincuLandNodes.t.getHologramManager().getHologram(name + "hologram");

        hologram.ifPresent(Hologram::deleteHologram);

        Hologram newHologram = QuincuLandNodes.t.getHologramManager().create(hologramData);

        newHologram.createHologram();

        QuincuLandNodes.t.getHologramManager().addHologram(newHologram);

        newHologram.createHologram();

    }

    public String getNextWar(){
        if (war == null) return "N/A";
        if (war.getPhase().isFighting()) return "Right Now";
        return war.getTimeLeft();
    }

    public ArrayList<Location> getProtectedLocs() {
        return this.protectedLocs;
    }

    public String getName() {
        return name;
    }

    public UUID getOwner() {
        return owner;
    }

    public String getOwnerUsername(){
        return Bukkit.getOfflinePlayer(owner).getName();
    }

    public Location getNodeBarrel() {
        return nodeBarrel;
    }

    public Location getNodeSpawn() {
        return nodeSpawn;
    }

    public ArrayList<ChunkCoords> getChunks() {
        return chunks;
    }

    public void displayChunks(){
        int i = 1;

        for (ChunkCoords coords : chunks){

            String keyName = name + i;

            int x = coords.getX() * 16;
            int z = coords.getZ() * 16;
            int lastX = x + 16;
            int lastZ = z + 16;

            Point p1 = Point.of(x,z);
            Point p2 = Point.of(lastX, lastZ);

            Marker marker = Marker.rectangle(p1, p2);
            marker.markerOptions(marker.markerOptions().asBuilder().fill(true).stroke(false).fillColor(Color.RED).fillOpacity(0.5).hoverTooltip("Node: " + name).build());

            QuincuLandNodes.t.layerProvider.addMarker(Key.key(keyName), marker);

            i++;
        }


    }

    public static enum Rank{
        MEMBER("&eMember", 1),
        OFFICER("&6Officer", 2),
        CO_OWNER("&cCo-Owner", 3),
        OWNER("&4Owner", 4),
        NONE("&7None", 0);

        private String display;
        private int number;

        Rank(String display, int number){
            this.display = display;
            this.number = number;
        }

        public String getDisplay() {
            return display;
        }

        public boolean isHigherThan(Rank other){
            return this.number > other.number;
        }

        public Rank nextUp(){
            if (this == Rank.MEMBER) return OFFICER;
            if (this == Rank.OFFICER) return CO_OWNER;
            return null;
        }

        public Rank nextDown(){
            if (this == Rank.CO_OWNER) return Rank.OFFICER;
            if (this == Rank.OFFICER) return Rank.MEMBER;
            return null;
        }
    }

}
