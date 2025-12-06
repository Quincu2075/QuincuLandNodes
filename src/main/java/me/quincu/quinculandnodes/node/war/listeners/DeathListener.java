package me.quincu.quinculandnodes.node.war.listeners;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.discord.DiscordWebhook;
import me.quincu.quinculandnodes.node.war.NodeWar;
import me.quincu.quinculandnodes.node.war.WarManager;
import me.quincu.quinculandnodes.node.war.WarStats;
import me.quincu.quinculandnodes.node.war.WarTeam;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.awt.*;
import java.util.UUID;

public class DeathListener implements Listener {

    private WarManager warManager;

    public DeathListener(WarManager warManager){
        this.warManager = warManager;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event){
        if (event.isCancelled())return;

        Player died = event.getPlayer();
        for (NodeWar nodeWar : warManager.getActiveWars()){
            WarTeam warTeam = nodeWar.getTeam(event.getPlayer());
            if (warTeam == WarTeam.NONE) continue;
            if (!nodeWar.getPhase().isFighting()) continue;

            if (warTeam == WarTeam.DEFENDER){
                nodeWar.getWarStats().addKill(WarTeam.ATTACKER);
                for (UUID uuid : nodeWar.getAttackingPlayers()){
                    Player maybeOnline = Bukkit.getPlayer(uuid);
                    if (maybeOnline == null) continue;
                    maybeOnline.sendMessage(StringUtil.color("&8[&9Nodes&8] &fOur enemy &a" + died.getName() + " &fhas died! &a(+" + WarStats.KILL_POINTS + " pts)"));
                }
                for (UUID uuid : nodeWar.getDefendingPlayers()){
                    Player maybeOnline = Bukkit.getPlayer(uuid);
                    if (maybeOnline == null) continue;
                    maybeOnline.sendMessage(StringUtil.color("&8[&9Nodes&8] &fOur ally &a" + died.getName() + " &fhas died!"));
                }

                DiscordWebhook.EmbedObject embedObject = new DiscordWebhook.EmbedObject();
                embedObject.setColor(Color.YELLOW);
                embedObject.setTitle("Nodes War Score Update");
                embedObject.setDescription(died.getName() + " has just died and given the attacking team " + WarStats.KILL_POINTS + " pts!");
                embedObject.addField("War", nodeWar.getAttacker().getName() + " vs. " + nodeWar.getDefender().getName(), false);
                embedObject.addField("Attackers Score", nodeWar.getWarStats().getAttackerPoints() + "/40", false);
                embedObject.addField("Defenders Score", nodeWar.getWarStats().getDefenderPoints() + "/40", false);

                //embedObject.addField("Defender Spawn", "/node spawn " + defending.getName(), true);
                QuincuLandNodes.t.getDiscordManager().sendMessage(null, embedObject);
            }else {
                nodeWar.getWarStats().addKill(WarTeam.DEFENDER);
                for (UUID uuid : nodeWar.getDefendingPlayers()){
                    Player maybeOnline = Bukkit.getPlayer(uuid);
                    if (maybeOnline == null) continue;
                    maybeOnline.sendMessage(StringUtil.color("&8[&9Nodes&8] &fOur enemy &a" + died.getName() + " &fhas died! &a(+" + WarStats.KILL_POINTS + " pts)"));
                }
                for (UUID uuid : nodeWar.getAttackingPlayers()){
                    Player maybeOnline = Bukkit.getPlayer(uuid);
                    if (maybeOnline == null) continue;
                    maybeOnline.sendMessage(StringUtil.color("&8[&9Nodes&8] &fOur ally &a" + died.getName() + " &fhas died!"));
                }

                DiscordWebhook.EmbedObject embedObject = new DiscordWebhook.EmbedObject();
                embedObject.setColor(Color.YELLOW);
                embedObject.setTitle("Nodes War Score Update");
                embedObject.setDescription(died.getName() + " has just died and given the defending team " + WarStats.KILL_POINTS + " pts!");
                embedObject.addField("War", nodeWar.getAttacker().getName() + " vs. " + nodeWar.getDefender().getName(), false);
                embedObject.addField("Attackers Score", nodeWar.getWarStats().getAttackerPoints() + "/40", false);
                embedObject.addField("Defenders Score", nodeWar.getWarStats().getDefenderPoints() + "/40", false);

                QuincuLandNodes.t.getDiscordManager().sendMessage(null, embedObject);
            }
        }
    }

}
