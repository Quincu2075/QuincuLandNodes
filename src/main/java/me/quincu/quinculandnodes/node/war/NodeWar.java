package me.quincu.quinculandnodes.node.war;

import me.angeschossen.lands.api.flags.type.Flags;
import me.angeschossen.lands.api.flags.type.parent.Flag;
import me.angeschossen.lands.api.framework.flags.roles.ActionFlag;
import me.angeschossen.lands.api.framework.flags.roles.RoleFlag;
import me.angeschossen.lands.api.role.Role;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.discord.DiscordWebhook;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.war.cap.CapturePoint;
import me.quincu.quinculandnodes.util.ChunkCoords;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;

import java.awt.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class NodeWar {

    private String id;
    private Node defender;
    private WarEntity attacker;
    private WarStats warStats;
    private long start;
    private long durationMS;
    private int bukkitTaskId;
    private int periodicMsgId;
    private ArrayList<CapturePoint> capturePoints;
    private HashMap<WarTeam, Long> capPlacements;
    private Phase phase;
    //private Phase last;

    private long endTime;

    protected NodeWar(Node defender, WarEntity attacker, long startMS, long durationMS){
        this.defender = defender;
        this.attacker = attacker;
        this.warStats = new WarStats();
        this.start = startMS;
        this.id = StringUtil.generateTwelveCharID();
        this.durationMS = durationMS;
        //this.last = Phase.PREPARATION;
        this.phase = Phase.PREPARATION;
        this.periodicMsgId = 0;
        this.capturePoints = new ArrayList<>();
        this.capPlacements = new HashMap<>();

        this.capPlacements.put(WarTeam.ATTACKER, System.currentTimeMillis());
        this.capPlacements.put(WarTeam.DEFENDER, System.currentTimeMillis());

        String attackerS = "&9Node &2" + getAttacker().getName();
        if (getAttacker().getType() == WarEntity.Type.LAND){
            attackerS = "&2Land &2" + getAttacker().getName();
        }

        String defenderS = "&9Node &2" + getDefender().getName();

        Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] " + attackerS + "&f has declared war on " + defenderS + "&f! It will start at " + getStartFormatted()));

        endTime = start + durationMS;
        this.bukkitTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                //if (getPhase() != last){
                //    last = getPhase();
                //    start();
                //    sendDiscordStart();
                //    return;
                //}
                //if (!last.isFighting()) return;

                if (phase == Phase.PREPARATION){
                    if (start <= System.currentTimeMillis()){
                        phase = Phase.FIGHTING;
                        start();
                        sendDiscordStart();
                    }else {
                        return;
                    }
                }

                if (getWarStats().getDefenderPoints() >= 40){
                    end(WarTeam.DEFENDER);
                }else if (getWarStats().getAttackerPoints() >= 40){
                    end(WarTeam.ATTACKER);
                }

                if (phase == Phase.OVERTIME){
                    if (!capturePoints.isEmpty()) return;

                    end(WarTeam.NONE);
                    String attacker = "&9Node &2" + getAttacker().getName();
                    if (getAttacker().getType() == WarEntity.Type.LAND){
                        attacker = "&2Land &2" + getAttacker().getName();
                    }

                    String defender = "&9Node &2" + getDefender().getName();

                    Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fThe war between " + attacker + " &fand " + defender + " &fhas ended in a tie! (" +  getWarStats().getAttackerPoints() + " - " + getWarStats().getDefenderPoints() + ")"));
                    unregister();
                    return;
                }

                untrustAttackersIfInDefense();

                fixLandPerms();


                if (endTime <= System.currentTimeMillis() || z()){

                    if (getPhase() == Phase.FIGHTING){
                        if (getWarStats().getAttackerPoints() >= 25 && getCapturePoints().size() >= 1){
                            endTime += (WarStats.CAP_TIME_MS + 8000L);
                            phase = Phase.OVERTIME;

                            Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fThe war between " + attacker + " &fand " + defender + " &fhas entered the &4OVERTIME &fphase! &7(" + getTimeLeft() +  " left)" +
                                    "\n&eAny active capture flags can be captured for points."));

                            return;
                        }
                    }

                    end(WarTeam.NONE);
                    String attacker = "&9Node &2" + getAttacker().getName();
                    if (getAttacker().getType() == WarEntity.Type.LAND){
                        attacker = "&2Land &2" + getAttacker().getName();
                    }

                    String defender = "&9Node &2" + getDefender().getName();

                    Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fThe war between " + attacker + " &fand " + defender + " &fhas ended in a tie! (" +  getWarStats().getAttackerPoints() + " - " + getWarStats().getDefenderPoints() + ")"));
                    unregister();
                    return;
                }
            }
        }, 3L, 3L);

        this.defender.setWar(this);
        this.attacker.setWar(this);
    }

    private void sendDiscordStart(){

        Bukkit.getScheduler().runTaskAsynchronously(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                long timeoutMS = getStartMilli() + WarStats.WAR_DURATION;

                DiscordWebhook.EmbedObject embedObject = new DiscordWebhook.EmbedObject();
                embedObject.setTitle("Nodes War Start");
                embedObject.setColor(Color.RED);
                embedObject.setDescription("The node war has now begun.");
                embedObject.addField("War", getAttacker().getName() + " vs. " + getDefender().getName(), false);
                embedObject.addField("Timeout", "<t:" + (timeoutMS / 1000L) + ":F>",false);

                QuincuLandNodes.t.getDiscordManager().sendMessage(null, embedObject);
            }
        });

    }

    private void sendDiscordEnd(WarTeam winner) {

        Bukkit.getScheduler().runTaskAsynchronously(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                DiscordWebhook.EmbedObject embedObject = new DiscordWebhook.EmbedObject();
                embedObject.setColor(Color.GREEN);
                embedObject.setTitle("Nodes War Ending");
                if (winner == null || winner == WarTeam.NONE){
                    embedObject.setDescription("The node war has officially ended in a draw!");
                    embedObject.addField("Winner", "None", false);
                }else if (winner == WarTeam.ATTACKER){
                    embedObject.setDescription(getAttacker().getName() + " has officially won their war against " + getDefender().getName() + "!");
                    embedObject.addField("Winner", getAttacker().getName(), false);
                }else {
                    embedObject.setDescription(getDefender().getName() + " has officially won their war against " + getAttacker().getName() + "!");
                    embedObject.addField("Winner", getDefender().getName(), false);
                }
                embedObject.addField("War", getAttacker().getName() + " vs. " + getDefender().getName(), false);

                QuincuLandNodes.t.getDiscordManager().sendMessage(null, embedObject);
            }
        });

    }

    public boolean z(){
        if (getTimeLeft().contains("10m 0s")) return false;
        if (getTimeLeft().contains("20m 0s")) return false;
        return getTimeLeft().contains("0m 0s");
    }

    public boolean isOnCapCD(WarTeam warTeam){
        long lastPlacement = capPlacements.get(warTeam);
        long next = lastPlacement + WarStats.CAP_TIME_MS;

        return next <= System.currentTimeMillis();
    }

    public boolean hasMaxCaps(WarTeam warTeam){
        int amount = 0;
        for (CapturePoint cp : capturePoints){
            if (cp.getWarTeam() == warTeam) amount++;
        }
        return amount >= WarStats.MAX_CAPS;
    }

    public void addCapturePoint(CapturePoint capturePoint){
        this.capturePoints.add(capturePoint);
        this.capPlacements.remove(capturePoint.getWarTeam());
        this.capPlacements.put(capturePoint.getWarTeam(), System.currentTimeMillis());
    }

    public void removeCapturePoint(CapturePoint capturePoint){
        this.capturePoints.remove(capturePoint);
    }

    public ArrayList<CapturePoint> getCapturePoints() {
        return capturePoints;
    }

    private void scheduleMsgTask(){
        ArrayList<UUID> allPlayers = new ArrayList<>();
        for (UUID uuid : getDefendingPlayers()){
            allPlayers.add(uuid);
        }
        for (UUID uuid : getAttackingPlayers()){
            allPlayers.add(uuid);
        }

        String attackerS = "&9Node &2" + getAttacker().getName();
        if (getAttacker().getType() == WarEntity.Type.LAND){
            attackerS = "&2Land &2" + getAttacker().getName();
        }

        String defenderS = "&9Node &2" + getDefender().getName();

        String finalAttackerS = attackerS;
        Runnable r = new Runnable() {
            @Override
            public void run() {
                for (UUID playerUUID : allPlayers){
                    Player player = Bukkit.getPlayer(playerUUID);
                    if (player == null) continue;

                    String attackerPts = "&f (&c" + getWarStats().getAttackerPoints() + "&f/40)";
                    String defenderPts = "&f (&b" + getWarStats().getDefenderPoints() + "&f/40)";
                    String msg = "&4Nodes War\n  &b&lDefender " +  defenderS + defenderPts + "\n  &c&LAttacker " + finalAttackerS + attackerPts + "\n&fTime Left: " + getTimeLeft();
                    player.sendMessage(StringUtil.color(msg));
                }
            }
        };
        r.run();
        this.periodicMsgId = Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, r, 3000L, 3000L);
    }

    public String getId() {
        return id;
    }

    public WarTeam getTeam(Chunk c){
        int cX = c.getX();
        int cZ = c.getZ();
        if (attacker.isClaimed(new ChunkCoords(cX, cZ))) return WarTeam.ATTACKER;
        if (defender.isClaimed(new ChunkCoords(cX, cZ))) return WarTeam.DEFENDER;
        return WarTeam.NONE;
    }

    public ZonedDateTime getStart(){
        ZoneId estZone = ZoneId.of("America/New_York");
        ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(start), estZone);

        return zonedDateTime;
    }

    public long getStartMilli(){
        return start;
    }

    public String getStartFormatted(){
        ZonedDateTime zdt = getStart();
        return zdt.format(DateTimeFormatter.ofPattern("EEEE, MMMM d h:mm a")) + " EST";
    }

    public void setWarStats(WarStats warStats) {
        this.warStats = warStats;
    }

    public void adminSkipPhase(){
        if (getPhase().isFighting()) {
            Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fAn admin has forcefully ended a war between " + attacker.getName() + " and " + defender.getName() + "! (No Winner)"));
            end(WarTeam.NONE);
            return;
        }

        Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fAn admin has forcefully skipped the prep. phase in a war between " + attacker.getName() + " and " + defender.getName() + "!"));
        Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fThe war will start in &54 second(s)&f!"));
        this.start = System.currentTimeMillis() + 4000L;
    }

    //NONE for tie
    private void end(WarTeam winner){
        unregister();
        String attackerS = "&9Node &2" + getAttacker().getName();
        if (getAttacker().getType() == WarEntity.Type.LAND){
            attackerS = "&2Land &2" + getAttacker().getName();
        }

        String defenderS = "&9Node &2" + getDefender().getName();
        if (winner == WarTeam.DEFENDER){
            UUID defendingOwner = this.defender.getOwner();
            this.attacker.setOwner(defendingOwner);
            Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] " + defenderS + "&f has won their war against " + attackerS + "&f! They have taken over the opposing side's claim!"));
        }else if (winner == WarTeam.ATTACKER){
            UUID attackingOwner = attacker.getOwner();
            this.defender.setOwner(attackingOwner);
            Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] " + attackerS + "&f has won their war against " + defenderS + "&f! They have taken over the opposing side's claim!"));
        }else {
            Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fThe war between " + attackerS + " &fand " + defenderS + " &fhas ended in a tie! (" +  getWarStats().getAttackerPoints() + " - " + getWarStats().getDefenderPoints() + ")"));
        }

        sendDiscordEnd(winner);

        this.defender.updateHologram();
        if (this.attacker.getType() == WarEntity.Type.NODE) this.attacker.getNode().updateHologram();
    }

    private void unregister(){
        Bukkit.getScheduler().cancelTask(bukkitTaskId);
        if (this.periodicMsgId != 0){
            Bukkit.getScheduler().cancelTask(periodicMsgId);
        }
        QuincuLandNodes.t.getNodeManager().getWarManager().removeWar(this);
        this.attacker.unsetWar();
        this.defender.setWar(null);

        if (this.attacker.getType() == WarEntity.Type.NODE){
            this.attacker.getNode().reclaimAll();
        }
        this.defender.reclaimAll();

        if (attacker.getType() == WarEntity.Type.LAND){
            for (Role r : attacker.getLand().getDefaultArea().getRoles()){
                if (r.getName().contains("Untrusted") || r.getName().contains("untrusted")){
                    if (r.hasFlag(Flags.ATTACK_PLAYER)){
                        r.toggleFlag(Flags.ATTACK_PLAYER);
                    }
                    if (r.hasFlag(Flags.BLOCK_IGNITE)){
                        r.toggleFlag(Flags.BLOCK_IGNITE);
                    }
                    if (r.hasFlag(Flags.BLOCK_PLACE)){
                        r.toggleFlag(Flags.BLOCK_PLACE);
                    }
                    if (r.hasFlag(Flags.BLOCK_BREAK)){
                        r.toggleFlag(Flags.BLOCK_BREAK);
                    }
                    if (r.hasFlag(Flags.ITEM_PICKUP)){
                        r.toggleFlag(Flags.ITEM_PICKUP);
                    }
                    if (r.hasFlag(Flags.LAND_ENTER)){
                        r.toggleFlag(Flags.LAND_ENTER);
                    }
                    if (r.hasFlag(Flags.ENDER_PEARL)){
                        r.toggleFlag(Flags.ENDER_PEARL);
                    }
                }
            }
            if (attacker.getLand().getDefaultArea().hasNaturalFlag(Flags.TNT_GRIEFING)){
                attacker.getLand().getDefaultArea().toggleNaturalFlag(Flags.TNT_GRIEFING);
            }
        }
    }

    private void fixLandPerms(){
        if (attacker.getType() == WarEntity.Type.LAND){
            for (Role r : attacker.getLand().getDefaultArea().getRoles()){
                if (r.getName().contains("Untrusted") || r.getName().contains("untrusted")){
                    if (!r.hasFlag(Flags.ATTACK_PLAYER)){
                        r.toggleFlag(Flags.ATTACK_PLAYER);
                    }
                    if (!r.hasFlag(Flags.BLOCK_IGNITE)){
                        r.toggleFlag(Flags.BLOCK_IGNITE);
                    }
                    if (!r.hasFlag(Flags.BLOCK_PLACE)){
                        r.toggleFlag(Flags.BLOCK_PLACE);
                    }
                    if (!r.hasFlag(Flags.BLOCK_BREAK)){
                        r.toggleFlag(Flags.BLOCK_BREAK);
                    }
                    if (!r.hasFlag(Flags.ITEM_PICKUP)){
                        r.toggleFlag(Flags.ITEM_PICKUP);
                    }
                    if (!r.hasFlag(Flags.LAND_ENTER)){
                        r.toggleFlag(Flags.LAND_ENTER);
                    }
                    if (!r.hasFlag(Flags.ENDER_PEARL)){
                        r.toggleFlag(Flags.ENDER_PEARL);
                    }
                }
            }
            if (!attacker.getLand().getDefaultArea().hasNaturalFlag(Flags.TNT_GRIEFING)){
                attacker.getLand().getDefaultArea().toggleNaturalFlag(Flags.TNT_GRIEFING);
            }
        }
    }

    private void start(){
        String attacker = "&9Node &2" + getAttacker().getName();
        if (this.attacker.getType() == WarEntity.Type.LAND){
            attacker = "&2Land &2" + this.getAttacker().getName();
        }

        long minutes = TimeUnit.MILLISECONDS.toMinutes(durationMS);

        String defender = "&9Node &2" + getDefender().getName();

        Bukkit.broadcastMessage(StringUtil.color("&8[&9Nodes&8] &fThe war between " + attacker + " &fand " + defender + " &fhas started! (" + minutes + "  minute(s) left)"));

        scheduleMsgTask();
    }

    public Phase getPhase(){
        return phase;
    }

    public String getTimeLeft(){
        if (start <= System.currentTimeMillis()) {
            long deadline = start + durationMS;

            if (phase == Phase.OVERTIME){
                deadline += (WarStats.CAP_TIME_MS + 8000L);
            }

            if (System.currentTimeMillis() >= deadline) return "0m 0s";

            long milliseconds = deadline - System.currentTimeMillis();
            long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds);
            long seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) % 60;

            return minutes + "m " + seconds + "s";
        }

        long milliseconds = start - System.currentTimeMillis();
        long hours = TimeUnit.MILLISECONDS.toHours(milliseconds);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) % 60;

        return hours + "h " + minutes + "m " + seconds + "s";
    }

    public long getDurationMS() {
        return durationMS;
    }

    public WarStats getWarStats() {
        return warStats;
    }

    public Node getDefender() {
        return defender;
    }

    public WarEntity getAttacker() {
        return attacker;
    }

    public ArrayList<UUID> getDefendingPlayers(){
        ArrayList<UUID> defenders = new ArrayList<>();
        Set<UUID> list = defender.getPlayers();
        defenders.addAll(list);
        if (!defenders.contains(defender.getOwner())){
            defenders.add(defender.getOwner());
        }
        return defenders;
    }

    public ArrayList<UUID> getAttackingPlayers(){
        return attacker.getMembers();
    }

    public WarTeam getTeam(Player player){
        return getTeam(player.getUniqueId());
    }

    public WarTeam getTeam(UUID player){
        if (getAttackingPlayers().contains(player)){
            return WarTeam.ATTACKER;
        }else if (getDefendingPlayers().contains(player)){
            return WarTeam.DEFENDER;
        }else {
            return WarTeam.NONE;
        }
    }

    public long getLastCap(WarTeam warTeam){
        long last = -1;
        for (CapturePoint capturePoint : capturePoints){
            if (capturePoint.getWarTeam() != warTeam) continue;
            if (last > capturePoint.getStart()) continue;
            last = capturePoint.getStart();
        }
        return last;
    }

    public static enum Phase{
        PREPARATION(false),
        FIGHTING(true),
        OVERTIME(true);

        private final boolean fighting;

        public boolean isFighting() {
            return fighting;
        }

        Phase(boolean fighting){
            this.fighting = fighting;
        }
    }

    private void untrustAttackersIfInDefense(){
        for (Player player : Bukkit.getOnlinePlayers()){
            if (!getDefendingPlayers().contains(player.getUniqueId())) continue; //isnt defender!
            if (attacker.isOwner(player.getUniqueId())) continue;
            if (getAttackingPlayers().contains(player.getUniqueId())){
                attacker.untrust(player);
                player.sendMessage(ChatColor.GREEN + "You were kicked from the attacking land/node since you're in the defense!");
            }
        }
    }
}