//https://drive.google.com/file/d/FILE_ID/view?usp=sharing
//https://drive.google.com/uc?export=view&id=FILE_ID
//conversion thing

package me.quincu.quinculandnodes;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import me.angeschossen.lands.api.LandsIntegration;
import me.quincu.quinculandnodes.admin.NodeSetupCMD;
import me.quincu.quinculandnodes.admin.NodeTickDelayCMD;
import me.quincu.quinculandnodes.discord.DiscordManager;
import me.quincu.quinculandnodes.items.PassiveItemListeners;
import me.quincu.quinculandnodes.menu.MenuManager;
import me.quincu.quinculandnodes.node.NodeManager;
import me.quincu.quinculandnodes.admin.NodeAdminCMD;
import me.quincu.quinculandnodes.node.cmd.NodeCMD;
import me.quincu.quinculandnodes.node.cmd.NodeTab;
import me.quincu.quinculandnodes.node.cmd.NodeWarCMD;
import net.coreprotect.CoreProtect;
import net.coreprotect.CoreProtectAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.jpenilla.squaremap.api.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public final class QuincuLandNodes extends JavaPlugin {

    public static QuincuLandNodes t;
    public YamlConfiguration nodesYaml;
    public File nodesFile;
    public Squaremap squaremap;
    public MapWorld mapWorld;
    public SimpleLayerProvider layerProvider;
    private NodeManager nodeManager;
    private HologramManager hologramManager;
    public CoreProtectAPI coreProtectAPI;
    private LandsIntegration lands;
    private DiscordManager discordManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        t = this;
        this.coreProtectAPI = CoreProtect.getInstance().getAPI();
        saveDefaultConfig();

        this.discordManager = new DiscordManager(getConfig().getString("discord", "none"));

        File nodesFile = new File(getDataFolder(), "nodes.yml");
        if (!nodesFile.exists()) {
            try {
                nodesFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        YamlConfiguration nodesYaml = YamlConfiguration.loadConfiguration(nodesFile);
        this.nodesYaml = nodesYaml;
        this.nodesFile = nodesFile;

        lands = LandsIntegration.of(t);

        squaremap = SquaremapProvider.get();
        for (MapWorld mapWorld1 : squaremap.mapWorlds()){
            getLogger().severe(" a - " + mapWorld1.toString() + "; " + mapWorld1.identifier().value() + "; " + mapWorld1.identifier().namespace());
            if (mapWorld1.identifier().value().equalsIgnoreCase("overworld") || mapWorld1.identifier().namespace().equalsIgnoreCase("overworld")){
                this.mapWorld = mapWorld1;
                getLogger().warning("Located mapWorld from SquareMap! " + mapWorld1.identifier().value());
            }
        }


        /*File file = new File(getDataFolder(), "tnt-removebg-preview.png");

        getLogger().warning(" d - " + file);
        getLogger().warning(" d2 - " + file.exists());

        File file2 = new File(getDataFolder(), "neth.png");
        File file3 = new File(getDataFolder(), "trident.png");
        File file4 = new File(getDataFolder(), "gp.png");
        try {
            BufferedImage image = ImageIO.read(file);
            BufferedImage image2 = ImageIO.read(file2);
            BufferedImage image3 = ImageIO.read(file3);
            BufferedImage image4 = ImageIO.read(file4);
            if (image != null) {
                System.out.println("Image successfully loaded!");
            } else {
                System.out.println("Failed to load image.");
            }
            squaremap.iconRegistry().register(Key.key("tnt"), image);
            squaremap.iconRegistry().register(Key.key("neth"), image2);
            squaremap.iconRegistry().register(Key.key("trident"), image3);
            squaremap.iconRegistry().register(Key.key("gp"), image4);
        } catch (IOException e) {
            e.printStackTrace();
        }


        //node registry code
        MapRenderUtil.renderTNT();
        MapRenderUtil.renderNeth();
        MapRenderUtil.renderTrident();
        MapRenderUtil.renderGP(); */

        this.hologramManager = FancyHologramsPlugin.get().getHologramManager();

        Key key = Key.key("nodes");
        if (!this.mapWorld.layerRegistry().hasEntry(key)) {
            SimpleLayerProvider provider = SimpleLayerProvider.builder("Quincu - Nodes")
                    .showControls(true)
                    .defaultHidden(false)
                    .layerPriority(5)
                    .zIndex(250)
                    .build();

            this.layerProvider = provider;

            this.mapWorld.layerRegistry().register(key, provider);

        }else{
            this.layerProvider = (SimpleLayerProvider) this.mapWorld.layerRegistry().get(key);
        }
        this.nodeManager = new NodeManager();

        MenuManager.load();

        getCommand("node").setExecutor(new NodeCMD());
        getCommand("node").setTabCompleter(new NodeTab());
        getCommand("nodewar").setExecutor(new NodeWarCMD());
        getCommand("nodeadmin").setExecutor(new NodeAdminCMD());
        getCommand("nodesetup").setExecutor(new NodeSetupCMD());
        getCommand("settickdelay").setExecutor(new NodeTickDelayCMD());

        nodeManager.getWarManager().loadWars();

        Bukkit.getPluginManager().registerEvents(new PassiveItemListeners(), this);
    }

    public LandsIntegration getLands() {
        return lands;
    }

    public HologramManager getHologramManager() {
        return hologramManager;
    }

    public NodeManager getNodeManager() {
        return nodeManager;
    }

    public DiscordManager getDiscordManager() {
        return discordManager;
    }

    public static BufferedImage loadImageFromResource(String resourcePath) {
        try (InputStream inputStream = QuincuLandNodes.t.getResource("tnt.png")) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }
            return ImageIO.read(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void onDisable() {
        nodeManager.unload();
    }
}
