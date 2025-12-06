package me.quincu.quinculandnodes.menu;

import de.tr7zw.nbtapi.NBTItem;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.function.Consumer;

public abstract class Menu {

    public abstract String name();
    public abstract Inventory open(Player player, String data);

    public abstract boolean isMenu(InventoryView view, Player player);

    public abstract HashMap<String, Consumer<Player>> getActions(ClickType clickType, ItemStack clicked);

    public ItemStack addActionNBT(ItemStack item, String action){
        NBTItem nbtItem = new NBTItem(item);
        nbtItem.setString("GuiAction", action);
        return nbtItem.getItem();
    }

    public abstract Consumer<Player> onClose();

}
