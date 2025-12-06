package me.quincu.quinculandnodes.node.spawn;

import me.quincu.quinculandnodes.QuincuLandNodes;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

public class SpawnRequest {

    private Player player;
    private Location spawn;
    private long lastSecond;
    private int secondsLeft;
    private int totalSeconds;
    private String teleportMsg; //replaces %seconds% with seconds left
    private BossBar bossBar;
    private int taskId;
    private SpawnManager manager;

    protected SpawnRequest(Player player, Location spawn, int seconds, String teleportMsg, SpawnManager spawnManager){
        this.player = player;
        this.spawn = spawn;
        this.secondsLeft = seconds;
        this.lastSecond = System.currentTimeMillis();
        this.totalSeconds = seconds;
        this.teleportMsg = teleportMsg;

        String title = ChatColor.translateAlternateColorCodes('&',this.teleportMsg.replaceAll("%seconds%", "" + secondsLeft));
        this.bossBar = Bukkit.createBossBar(title, BarColor.PURPLE, BarStyle.SEGMENTED_12);
        this.bossBar.addPlayer(player);

        this.taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                if (System.currentTimeMillis() >= getLastSecond() + 1000){
                    setLastSecond();
                    subtractSecond();

                    if (secondsLeft == 0){
                        finish();
                        return;
                    }

                    refreshBossBar();
                }
            }
        }, 1, 1);

        this.manager = spawnManager;
    }

    public void finish(){
        player.teleport(spawn);
        this.bossBar.removeAll();
        Bukkit.getScheduler().cancelTask(taskId);
        manager.remove(player);
    }

    public void cancel(){
        this.bossBar.removeAll();
        Bukkit.getScheduler().cancelTask(taskId);
    }

    public void subtractSecond(){
        this.secondsLeft = secondsLeft - 1;
    }

    public long getLastSecond() {
        return lastSecond;
    }

    public void setLastSecond() {
        this.lastSecond = System.currentTimeMillis();
    }

    public void refreshBossBar(){
        String title = ChatColor.translateAlternateColorCodes('&',this.teleportMsg.replaceAll("%seconds%", "" + secondsLeft));
        this.bossBar.setTitle(title);
        this.bossBar.setProgress(getBossBarProgress());
    }

    private float getBossBarProgress(){
        float p = (float) secondsLeft / (float) totalSeconds;
        if (p > 1.0f) p = 1.0f;
        if (p < 0.0f) p = 0.0f;
        return p;
    }

}
