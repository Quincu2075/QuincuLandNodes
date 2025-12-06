package me.quincu.quinculandnodes.node.spawn;

import me.quincu.quinculandnodes.QuincuLandNodes;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;

public class SpawnManager implements Listener {

    private HashMap<Player, SpawnRequest> spawnRequests;

    public SpawnManager(){
        this.spawnRequests = new HashMap<>();
        Bukkit.getPluginManager().registerEvents(this, QuincuLandNodes.t);
    }

    //%seconds% = seconds
    public boolean registerSpawnRequest(Player player, Location spawn, int seconds, String bossbarTitle){
        if (spawnRequests.containsKey(player)) return false;
        SpawnRequest sr = new SpawnRequest(player,spawn,seconds,bossbarTitle, this);
        this.spawnRequests.put(player,sr);
        return true;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event){
        if (event.isCancelled()) return;
        if (spawnRequests.containsKey(event.getPlayer())){
            SpawnRequest sr = spawnRequests.get(event.getPlayer());
            sr.cancel();
            event.getPlayer().sendMessage(ChatColor.RED + "You should not move during a teleport!");
            spawnRequests.remove(event.getPlayer());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event){
        if (spawnRequests.containsKey(event.getPlayer())) {
            SpawnRequest sr = spawnRequests.get(event.getPlayer());
            sr.cancel();
            spawnRequests.remove(event.getPlayer());
        }
    }

    protected void remove(Player player){
        this.spawnRequests.remove(player);
    }
}
