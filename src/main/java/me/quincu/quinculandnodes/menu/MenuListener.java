package me.quincu.quinculandnodes.menu;

import de.tr7zw.nbtapi.NBTItem;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.function.Consumer;

public class MenuListener implements Listener {

    private Collection<Menu> menus;

    public MenuListener(Collection<Menu> menus){
        this.menus = menus;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event){
        Menu detected = null;
        for (Menu menu : menus){
            if (menu.isMenu(event.getView(),(Player) event.getWhoClicked())){
                detected = menu;
                break;
            }
        }
        if (detected == null) return;
        event.setCancelled(true);
        ItemStack click = event.getCurrentItem();
        if (click == null) return;
        NBTItem nbt = new NBTItem(click);
        String action = nbt.getString("GuiAction");
        if (event.getClick().isShiftClick()){
            action = nbt.getString("GuiActionShift");
            if (action.equalsIgnoreCase("")){
                if (event.getClick().isRightClick()){
                    action = nbt.getString("GuiActionRightShift");
                }else if (event.getClick().isLeftClick()) {
                    action = nbt.getString("GuiActionLeftShift");
                }
            }
        }
        if (detected.getActions(event.getClick(), click) == null) return;
        Consumer<Player> consumer = detected.getActions(event.getClick(), click).get(action);
        if (consumer == null) return;
        consumer.accept((Player) event.getWhoClicked());
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event){
        if (event.getReason().equals(InventoryCloseEvent.Reason.PLUGIN)) return;
        Menu detected = null;
        for (Menu menu : menus){
            if (menu.isMenu(event.getView(),(Player) event.getPlayer())){
                detected = menu;
                break;
            }
        }
        if (detected == null) return;
        if (detected.onClose() == null) return;

        detected.onClose().accept((Player) event.getPlayer());
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event){
        Menu detected = null;
        for (Menu menu : menus){
            if (menu.isMenu(event.getView(),(Player) event.getWhoClicked())){
                detected = menu;
                break;
            }
        }
        if (detected == null) return;
        event.setCancelled(true);
        event.getWhoClicked().sendMessage(ChatColor.RED + "Don't drag items!");
    }

}
