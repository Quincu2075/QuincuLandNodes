package me.quincu.quinculandnodes.menu;

import me.quincu.quinculandnodes.QuincuLandNodes;
import me.quincu.quinculandnodes.node.gui.*;
import me.quincu.quinculandnodes.node.gui.war.NodeAllWarsMenu;
import me.quincu.quinculandnodes.node.gui.war.NodeDeclareWarMenu;
import me.quincu.quinculandnodes.node.gui.war.NodeWarConfirmMenu;
import me.quincu.quinculandnodes.node.gui.war.NodeWarMenu;
import org.bukkit.Bukkit;

import java.util.HashMap;

public class MenuManager {

    private static HashMap<String, Menu> menus;

    public static void load(){
        menus = new HashMap<>();

        addMenu(new NodeInfoMenu());
        addMenu(new NodeMainMenu());
        addMenu(new NodeMenu());
        addMenu(new NodePlayersMenu());
        addMenu(new NodePlayerMenu());

        addMenu(new NodeAllWarsMenu());
        addMenu(new NodeDeclareWarMenu());
        addMenu(new NodeWarMenu());
        addMenu(new NodeWarConfirmMenu());

        Bukkit.getPluginManager().registerEvents(new MenuListener(menus.values()), QuincuLandNodes.t);
    }

    private static void addMenu(Menu menu){
        menus.put(menu.name(), menu);
    }

    public static Menu get(String name){
        return menus.get(name);
    }

}
