package me.quincu.quinculandnodes.node.war.cap;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.discord.DiscordWebhook;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.node.war.WarEntity;
import me.quincu.quinculandnodes.node.war.WarStats;
import me.quincu.quinculandnodes.node.war.WarTeam;
import me.quincu.quinculandnodes.util.ChunkCoords;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.*;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Boss;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import java.sql.Time;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CapturePoint {

    private boolean active;
    private Location beaconLoc;
    private WarTeam warTeam;
    private long start;
    private String warID;
    private BossBar nearbyBossBar;
    private BossBar allyBossBar;
    private BossBar enemyBossBar;
    private int taskId;
    private int fireworkTasId;
    private float cachedProgress;
    private ScheduledTask cacheTaskId;
    private boolean unbuilt;

    public long getStart() {
        return start;
    }

    public Location getBeaconLoc() {
        return beaconLoc;
    }

    public CapturePoint(Location beaconLoc, WarTeam warTeam, String warID, long start, int ticksPerBuild){
        this.active = true;
        this.beaconLoc = beaconLoc;
        this.warTeam = warTeam;
        this.start = start;
        this.warID = warID;
        this.unbuilt = false;

        this.nearbyBossBar = Bukkit.createBossBar(StringUtil.color(getNearbyTitle().replaceAll("%progress%", "0")), BarColor.PURPLE, BarStyle.SOLID);
        this.allyBossBar = Bukkit.createBossBar(StringUtil.color(getAllyTitle().replaceAll("%progress%", "0")), BarColor.GREEN, BarStyle.SOLID);
        this.enemyBossBar = Bukkit.createBossBar(StringUtil.color(getEnemyTitle().replaceAll("%progress%", "0")), BarColor.RED, BarStyle.SOLID);
        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
        updateBossBars(nodeWar);

        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                if (QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID) == null){
                    active = false;
                    build(false, 3, true);
                    return;
                }
                updateBossBars(nodeWar);
                if (getBossBarProgress() == 1.0f) capture();
            }
        }, 1L, 1L);
        this.fireworkTasId = Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                launchFirework(FireworkEffect.builder().withColor(Color.RED).trail(false).build());
            }
        }, 40L, 300L);

        this.cacheTaskId = Bukkit.getAsyncScheduler().runAtFixedRate(QuincuLandNodes.t, scheduledTask -> {
            doCachedProgress();
        }, 5, 5, TimeUnit.SECONDS);

        this.cachedProgress = 0.0f;

        build(true, ticksPerBuild, false);
        sendPlaceMsg();
    }

    private void sendDiscordCapture(){
        Bukkit.getScheduler().runTaskAsynchronously(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                if (getWar() != null) {
                    DiscordWebhook.EmbedObject embedObject = new DiscordWebhook.EmbedObject();
                    embedObject.setColor(java.awt.Color.YELLOW);
                    embedObject.setTitle("Nodes War Score Update");
                    embedObject.setDescription(warTeam.toString() + " has just held a capture flag and acquired " + WarStats.CAPTURE_POINTS + " pts!");
                    embedObject.addField("War", getWar().getAttacker().getName() + " vs. " + getWar().getDefender().getName(), false);
                    embedObject.addField("Attackers Score", getWar().getWarStats().getAttackerPoints() + "/40", false);
                    embedObject.addField("Defenders Score", getWar().getWarStats().getDefenderPoints() + "/40", false);

                    QuincuLandNodes.t.getDiscordManager().sendMessage(null, embedObject);
                }
            }
        });
    }

    public String getWarID() {
        return warID;
    }

    //only nullable under the rare situation that the war has ended before the 2 tick task deletes the cap.
    public @Nullable NodeWar getWar(){
        return QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
    }

    public void launchFirework(FireworkEffect fireworkEffect) {
        Firework fw = (Firework) beaconLoc.getWorld().spawn(beaconLoc.clone().add(0,2.5,0), Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();
        meta.setPower(1);
        meta.addEffect(fireworkEffect);
        fw.setFireworkMeta(meta);
        //use meta to customize the firework or add parameters to the method
        fw.setVelocity(new Vector(0, 0.12, 0));
        //speed is how fast the firework flies
    }

    private String getNearbyLandName(){
        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);

        if (warTeam == WarTeam.DEFENDER){
            if (nodeWar.getAttacker().getType() == WarEntity.Type.NODE){
                return "&9Node &2" + nodeWar.getAttacker().getNode().getName();
            }else {
                return "&2Land &2" + nodeWar.getAttacker().getLand().getName();
            }
        }else {
            return "&9Node &2" + nodeWar.getDefender().getName();
        }
    }

    public WarTeam getWarTeam() {
        return warTeam;
    }

    public boolean isInCap(Location location){
        if (location.equals(beaconLoc)) return true;
        for (int i = 0; i < locations().length; i++){
            Location l = locations()[i];
            if (l.equals(location)) return true;
        }
        return false;
    }

    public boolean isActive() {
        return active;
    }

    public Chunk getBeaconChunk() {
        return beaconLoc.getChunk();
    }

    public Location[] locations(){
        return new Location[]{
                beaconLoc.clone().add(-1, -1, -1),
                beaconLoc.clone().add(0, -1, -1),
                beaconLoc.clone().add(1, -1, -1),
                beaconLoc.clone().add(-1, -1, 0),
                beaconLoc.clone().add(0, -1, 0),
                beaconLoc.clone().add(1, -1, 0),
                beaconLoc.clone().add(-1, -1, 1),
                beaconLoc.clone().add(0, -1, 1),
                beaconLoc.clone().add(1, -1, 1),
                beaconLoc.clone(),
                beaconLoc.clone().add(0,1,0),
        };
    }

    public void capture(){
        this.active = false;

        Bukkit.getScheduler().cancelTask(taskId);

        build(false, 3, false);

        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
        if (nodeWar == null) return;

        sendCaptureMsg();

        if (warTeam == WarTeam.ATTACKER){
            nodeWar.getWarStats().addCap(WarTeam.ATTACKER);
            nodeWar.getDefender().unclaim(new ChunkCoords(beaconLoc.getChunk().getX(), beaconLoc.getChunk().getZ()));
        }else {
            nodeWar.getWarStats().addCap(WarTeam.DEFENDER);
            nodeWar.getAttacker().unclaim(new ChunkCoords(beaconLoc.getChunk().getX(), beaconLoc.getChunk().getZ()));
        }

        sendDiscordCapture();
    }

    public void mine(){
        if (!isActive()) return;
        this.active = false;
        build(false, 3, false);
        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
        if (nodeWar == null) return;
        if (warTeam == WarTeam.ATTACKER){
            nodeWar.getWarStats().addMine(WarTeam.DEFENDER);
        }else {
            nodeWar.getWarStats().addMine(WarTeam.ATTACKER);
        }
        sendDestructionMsg();
    }

    public void blown(){
        if (!isActive()) return;
        this.active = false;
        build(false, 3, false);
        sendDestructionMsg();
    }

    private void updateBossBars(NodeWar nodeWar){
        Chunk c = beaconLoc.getChunk();
        int cX = c.getX();
        int cZ = c.getZ();
        for (Player player : nearbyBossBar.getPlayers()){
            if (player.getChunk().getX() != cX || player.getChunk().getZ() != cZ){
                nearbyBossBar.removePlayer(player);
            }
        }
        for (Entity e : beaconLoc.getChunk().getEntities()){
            if (!(e instanceof Player)) continue;
            Player player = (Player) e;
            if (!nearbyBossBar.getPlayers().contains(player)) nearbyBossBar.addPlayer(player);
            if (allyBossBar.getPlayers().contains(player)) allyBossBar.removePlayer(player);
            if (enemyBossBar.getPlayers().contains(player)) enemyBossBar.removePlayer(player);
        }
        for (UUID uuid : getAllies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            if (nearbyBossBar.getPlayers().contains(player)) continue;
            if (allyBossBar.getPlayers().contains(player)) continue;
            allyBossBar.addPlayer(player);
        }
        for (UUID uuid : getEnemies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            if (nearbyBossBar.getPlayers().contains(player)) continue;
            if (enemyBossBar.getPlayers().contains(player)) continue;
            enemyBossBar.addPlayer(player);
        }
        nearbyBossBar.setProgress(getBossBarProgress());
        allyBossBar.setProgress(getBossBarProgress());
        enemyBossBar.setProgress(getBossBarProgress());

        int progress = (int) (getBossBarProgress() * 100);
        nearbyBossBar.setTitle(StringUtil.color(getNearbyTitle().replaceAll("%progress%", progress + "")));
        allyBossBar.setTitle(StringUtil.color(getAllyTitle().replaceAll("%progress%", progress + "")));
        enemyBossBar.setTitle(StringUtil.color(getEnemyTitle().replaceAll("%progress%", progress + "")));
    }

    private ArrayList<UUID> getAllies(NodeWar nodeWar){
        if (warTeam == WarTeam.DEFENDER){
            return nodeWar.getDefendingPlayers();
        }else {
            return nodeWar.getAttackingPlayers();
        }
    }

    private ArrayList<UUID> getEnemies(NodeWar nodeWar){
        if (warTeam == WarTeam.DEFENDER){
            return nodeWar.getAttackingPlayers();
        }else {
            return nodeWar.getDefendingPlayers();
        }
    }

    private float getBossBarProgress(){
        return cachedProgress;
    }

    private void doCachedProgress(){
        long timePassed = System.currentTimeMillis() - start;
        long durationNeeded = WarStats.CAP_TIME_MS;

        float f = (float) timePassed / (float) durationNeeded;
        if (f < 0.0f) f = 0.0f;
        if (f > 1.0f) f = 1.0f;
        this.cachedProgress = f;
    }

    private String getAllyTitle(){
        return "&aWe are capturing " + getNearbyLandName() + "&a (X: " + beaconLoc.getBlockX() + " Y: " + beaconLoc.getBlockY() + " Z: " + beaconLoc.getBlockZ() + ") - %progress%%";
    }

    private String getEnemyTitle(){
        return "&cEnemy is capturing " + getNearbyLandName() + "&c (X: " + beaconLoc.getBlockX() + " Y: " + beaconLoc.getBlockY() + " Z: " + beaconLoc.getBlockZ() + ") - %progress%%";
    }

    private String getNearbyTitle(){
        return "&cNearby Capture Point - %progress%%";
    }

    private void clearBossBars(){
        Bukkit.getScheduler().runTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                allyBossBar.removeAll();
                enemyBossBar.removeAll();
                nearbyBossBar.removeAll();
            }
        });
    }

    private void build(boolean on, int ticksPer, boolean endsCapTask){
        if (endsCapTask){
            cacheTaskId.cancel();
        }

        if (on){
            int ticks = 0;
            for (int i = 0; i < 11; i++){
                int finalI = i;
                int finalI1 = i;
                Bukkit.getScheduler().runTaskLater(QuincuLandNodes.t, new Runnable() {
                    @Override
                    public void run() {
                        if (!isActive())return;
                        Location l = locations()[finalI];
                        l.getBlock().setType(get(finalI1));
                        l.getWorld().playSound(l, Sound.BLOCK_WOOD_PLACE, 5.0f, 1.0f);
                    }
                }, ticks);
                ticks += ticksPer;
            }
        }else {
            if (unbuilt) return;
            this.unbuilt = true;
            int ticks = 0;
            for (int i = 10; i >= 0; i--){
                int finalI = i;
                Bukkit.getScheduler().runTaskLater(QuincuLandNodes.t, new Runnable() {
                    @Override
                    public void run() {
                        Location l = locations()[finalI];
                        l.getBlock().setType(Material.AIR);
                        l.getWorld().playSound(l, Sound.BLOCK_WOOD_PLACE, 5.0f, 1.0f);
                    }
                }, ticks);
                ticks += ticksPer;
                if (ticksPer > 0) {
                    if (i == 10) ticks += 1; //satisfying unbuild for beacons
                }
            }

            ticks -= ticksPer;

            Bukkit.getScheduler().runTaskLater(QuincuLandNodes.t, new Runnable() {
                @Override
                public void run() {
                    NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
                    if (nodeWar != null) {
                        r(nodeWar);
                    }
                    Bukkit.getScheduler().cancelTask(taskId);
                    Bukkit.getScheduler().cancelTask(fireworkTasId);
                    clearBossBars();
                }
            }, ticks);
        }
    }

    private void r(NodeWar nodeWar){
        nodeWar.removeCapturePoint(this);
    }

    private Material get(int index){
        if (index == 9) return Material.BEACON;
        if (index == 10) return Material.RED_STAINED_GLASS_PANE;
        return Material.IRON_BLOCK;
    }

    private void sendDestructionMsg(){
        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
        if (nodeWar == null) return;
        for (UUID uuid : getAllies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            player.sendTitle(ChatColor.RED + "Capture Point", ChatColor.RED + "Removed from enemy land.");
        }
        for (UUID uuid : getEnemies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            player.sendTitle(ChatColor.GREEN + "Capture Point", ChatColor.GREEN + "Removed from our land.");
        }
    }

    private String getEnemyLand(NodeWar nodeWar){
        if (warTeam == WarTeam.ATTACKER){
            return nodeWar.getDefender().getName();
        }else {
            return nodeWar.getAttacker().getName();
        }
    }

    private void sendPlaceMsg(){
        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
        if (nodeWar == null) return;
        for (UUID uuid : getAllies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            player.sendTitle(ChatColor.GREEN + "Capture Point", ChatColor.GREEN + "placed in enemy land: " + getEnemyLand(nodeWar) + ", " + beaconLoc.getBlockX() + ", " + beaconLoc.getBlockY() + ", " + beaconLoc.getBlockZ());
        }
        for (UUID uuid : getEnemies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            player.sendTitle(ChatColor.RED + "Capture Point", ChatColor.RED + "placed in our land: " + getEnemyLand(nodeWar) + ", " + beaconLoc.getBlockX() + ", " + beaconLoc.getBlockY() + ", " + beaconLoc.getBlockZ());
        }
    }

    private void sendCaptureMsg(){
        NodeWar nodeWar = QuincuLandNodes.t.getNodeManager().getWarManager().getWar(warID);
        if (nodeWar == null) return;
        for (UUID uuid : getAllies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            player.sendTitle(ChatColor.GREEN + "Capture Point", ChatColor.GREEN + "Captured 1 chunk of enemy land.");
        }
        for (UUID uuid : getEnemies(nodeWar)){
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            player.sendTitle(ChatColor.RED + "Capture Point", ChatColor.RED + "Captured 1 chunk of our land.");
        }
    }
}
