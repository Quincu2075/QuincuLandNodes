package me.quincu.quinculandnodes.node.war;

import de.tr7zw.nbtapi.NBTItem;
import me.angeschossen.lands.api.land.Land;
import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.discord.DiscordWebhook;
import me.quincu.quinculandnodes.node.Node;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.node.war.cap.CapturePoint;
import me.quincu.quinculandnodes.node.war.listeners.CapListener;
import me.quincu.quinculandnodes.node.war.listeners.DeathListener;
import me.quincu.quinculandnodes.node.war.listeners.LandGuardListener;
import me.quincu.quinculandnodes.node.war.listeners.LandListener;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.time.*;
import java.util.ArrayList;

public class WarManager {

    private ArrayList<NodeWar> activeWars;
    private ArrayList<Material> placeable;
    private ArrayList<Material> breakable;
    private NodeManager nodeManager;

    public WarManager(NodeManager nodeManager){
        this.nodeManager = nodeManager;
        this.activeWars = new ArrayList<>();
        Bukkit.getPluginManager().registerEvents(new DeathListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new LandListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new CapListener(this), QuincuLandNodes.t);
        Bukkit.getPluginManager().registerEvents(new LandGuardListener(this), QuincuLandNodes.t);

        File file = new File("plugins/Lands/wars.yml");
        YamlConfiguration yamlConfiguration = YamlConfiguration.loadConfiguration(file);

        this.placeable = new ArrayList<>();
        this.breakable = new ArrayList<>();

        String placeKey = "invading.flags.block-place_list";
        String breakKey = "invading.flags.block-break_list";

        for (String entry : yamlConfiguration.getStringList(placeKey)){
            try {
                this.placeable.add(Material.valueOf(entry));
            }catch (IllegalArgumentException e){
                QuincuLandNodes.t.getLogger().warning("Incorrect place material in wars.yml: " + entry);
            }
        }

        for (String entry : yamlConfiguration.getStringList(breakKey)){
            try {
                this.breakable.add(Material.valueOf(entry));
            }catch (IllegalArgumentException e){
                QuincuLandNodes.t.getLogger().warning("Incorrect break material in wars.yml: " + entry);
            }
        }

        try {
            ShapelessRecipe shapelessRecipe = new ShapelessRecipe(new NamespacedKey(QuincuLandNodes.t, "capRecipe"), cap());
            shapelessRecipe.addIngredient(Material.IRON_INGOT);
            shapelessRecipe.addIngredient(Material.RED_STAINED_GLASS_PANE);
            Bukkit.getServer().addRecipe(shapelessRecipe);
        }catch (IllegalStateException e){
            //plugman load ig
        }

    }

    private ItemStack cap(){
        ItemStack item = new ItemStack(Material.BEACON);
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.setDisplayName(StringUtil.color("&4Nodes War Cap"));
        item.setItemMeta(meta);

        NBTItem nbtItem = new NBTItem(item);
        nbtItem.setBoolean("nodesCap", true);
        return nbtItem.getItem();
    }

    public void saveToConfig(){
        String key = "wars.";
        FileConfiguration fileConfiguration = QuincuLandNodes.t.getConfig();
        int i = 1;
        for (NodeWar nodeWar : this.activeWars){
            if (nodeWar.z()) continue;
            String doKey = "war" + i + ".";
            fileConfiguration.set(key + doKey + "defender", nodeWar.getDefender().getName());
            fileConfiguration.set(key + doKey + "attacker", nodeWar.getAttacker().toString());
            fileConfiguration.set(key + doKey + "start", nodeWar.getStartMilli());
            fileConfiguration.set(key + doKey + "duration", nodeWar.getDurationMS());
            fileConfiguration.set(key + doKey + "id", nodeWar.getId());
            fileConfiguration.set(key + doKey + "stats", nodeWar.getWarStats().toString());
            int i2 = 1;
            for (CapturePoint capturePoint : nodeWar.getCapturePoints()){
                long timePassed = System.currentTimeMillis() - capturePoint.getStart();
                String capKey = "cap" + i2;
                String locString = capturePoint.getBeaconLoc().getWorld().getName() + ":" + capturePoint.getBeaconLoc().getBlockX() + ":" + capturePoint.getBeaconLoc().getBlockY() + ":" + capturePoint.getBeaconLoc().getBlockZ();
                fileConfiguration.set(key + doKey + "caps." + capKey + ".time", timePassed);
                fileConfiguration.set(key + doKey + "caps." + capKey + ".loc", locString);
                fileConfiguration.set(key + doKey + "caps." + capKey + ".warteam", capturePoint.getWarTeam().toString());
                i2++;
            }
            i++;
        }
        try {
            fileConfiguration.save(new File(QuincuLandNodes.t.getDataFolder(), "config.yml"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadWars(){
        FileConfiguration config = QuincuLandNodes.t.getConfig();
        ConfigurationSection configurationSection = config.getConfigurationSection("wars");
        if (configurationSection == null) return;
        for (String key : configurationSection.getKeys(false)){
            Node defender = nodeManager.getNode(config.getString("wars." + key + ".defender").toLowerCase());
            WarEntity attacker = WarEntity.fromString(config.getString("wars." + key + ".attacker").toLowerCase());
            long start = config.getLong("wars." + key + ".start");
            long duration = config.getLong("wars." + key + ".duration");
            String id = config.getString("wars." + key + ".id");
            LoadedWar loadedWar = new LoadedWar(defender, attacker, start, duration, id);
            this.activeWars.add(loadedWar);

            WarStats warStats = WarStats.fromString(config.getString("wars." + key + ".stats"));
            loadedWar.setWarStats(warStats);

            ConfigurationSection configurationSection1 = config.getConfigurationSection("wars." + key + ".caps");
            if (configurationSection1 != null){
                for (String capKey : configurationSection1.getKeys(false)){
                    String startKey = "wars." + key + ".caps." + capKey + ".";
                    long timePassed = config.getLong(startKey + "time");
                    long startCap = System.currentTimeMillis() - timePassed;

                    String locString = config.getString(startKey + "loc");
                    String[] locData = locString.split(":");

                    World world = Bukkit.getWorld(locData[0]);
                    int x = Integer.parseInt(locData[1]);
                    int y = Integer.parseInt(locData[2]);
                    int z = Integer.parseInt(locData[3]);

                    Location location = new Location(world, x,y,z);

                    loadedWar.addCapturePoint(new CapturePoint(location, WarTeam.valueOf(config.getString(startKey + "warteam")), id, startCap, 1));
                }
            }
        }
        config.set("wars", null);
        try {
            config.save(new File(QuincuLandNodes.t.getDataFolder(), "config.yml"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public ArrayList<Material> getBreakable() {
        return breakable;
    }

    public ArrayList<Material> getPlaceable() {
        return placeable;
    }

    public ArrayList<NodeWar> getActiveWars() {
        return activeWars;
    }

    public void declareWar(WarEntity attacking, Node defending, Long prepTime){
        long start = 0L;
        if (prepTime == null) {
            if (isWeekend()) {
                start = System.currentTimeMillis() + (1000L * 60L * 75L);  //weekend  prep time
            } else {
                start = System.currentTimeMillis() + (1000L * 60L * 75L);  //memorial day
                //start = System.currentTimeMillis() + (1000L * 60L * 60L * 24L); //weekday prep time
            }
        }else {
            start = System.currentTimeMillis() + prepTime;
        }
        long duration = WarStats.WAR_DURATION;

        final long start2 = start;
        Bukkit.getScheduler().runTaskAsynchronously(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                DiscordWebhook.EmbedObject embedObject = new DiscordWebhook.EmbedObject();
                embedObject.setColor(Color.ORANGE);
                embedObject.setTitle("Nodes War Declaration!");
                embedObject.setDescription(attacking.getName() + " has declared a node war on " + defending.getName());
                embedObject.addField("War Start", "<t:" + (start2 / 1000L) + ":F>",false);
                //embedObject.addField("Defender Spawn", "/node spawn " + defending.getName(), true);
                QuincuLandNodes.t.getDiscordManager().sendMessage(null, embedObject);
            }
        });

        NodeWar nodeWar = new NodeWar(defending, attacking, start, duration);
        this.activeWars.add(nodeWar);
    }

    protected void removeWar(NodeWar nodeWar){
        this.activeWars.remove(nodeWar);
    }

    public ArrayList<WarEntity> warEntitiesAtWar(){
        ArrayList<WarEntity> entities = new ArrayList<>();

        for (NodeWar war : this.activeWars){
            if (!war.getPhase().isFighting()) continue;
            entities.add(war.getAttacker());
            entities.add(new WarEntity(WarEntity.Type.NODE, null, war.getDefender()));
        }

        return entities;
    }

    public boolean isLandAtWar(Land land){
        for (WarEntity we : warEntitiesAtWar()){
            if (we.getType() == WarEntity.Type.NODE) continue;
            if (!we.getLand().getName().equalsIgnoreCase(land.getName())) continue;
            return true;
        }
        return false;
    }

    public NodeWar getWar(Land land){
        for (NodeWar nodeWar : activeWars){
            if (nodeWar.getAttacker().getType() != WarEntity.Type.LAND) continue;
            if (nodeWar.getAttacker().getLand().getName().equalsIgnoreCase(land.getName())) return nodeWar;
        }
        return null;
    }

    public NodeWar getWar(String id){
        for (NodeWar nw : activeWars){
            if (nw.getId().equalsIgnoreCase(id)) return nw;
        }
        return null;
    }

    public ZonedDateTime getStartVuln(){
        ZoneId estZone = ZoneId.of("America/New_York");
        LocalDate today = LocalDate.now();
        if (!isWeekend()){
            return ZonedDateTime.of(today, LocalTime.of(12, 15), estZone); // 12:15 PM EST (Memorial Day)
            //return ZonedDateTime.of(today, LocalTime.of(15, 30), estZone); // 3:30 PM EST (Weekdays)
        }else {
            return ZonedDateTime.of(today, LocalTime.of(10, 30), estZone).minusDays(1); // 10:30 AM EST (Weekends)
        }
    }

    public ZonedDateTime getEndVuln(){
        ZoneId estZone = ZoneId.of("America/New_York");
        LocalDate today = LocalDate.now(estZone);
        if (!isWeekend()){
            return ZonedDateTime.of(today, LocalTime.of(17, 0), estZone); // 5:00 PM EST (Memorial Day)
            //return ZonedDateTime.of(today, LocalTime.of(17, 30), estZone); // 5:30 PM EST (Weekdays)
        }else {
            return ZonedDateTime.of(today, LocalTime.of(15, 30), estZone); // 3:30 PM EST (Weekends)
        }
    }

    public ZonedDateTime getTimeRn(){
        ZoneId estZone = ZoneId.of("America/New_York");
        return ZonedDateTime.now(estZone);
    }

    public boolean isWeekend(){
        LocalDate today = LocalDate.now();
        return today.getDayOfWeek() == DayOfWeek.SATURDAY || today.getDayOfWeek() == DayOfWeek.SUNDAY;
    }
}
