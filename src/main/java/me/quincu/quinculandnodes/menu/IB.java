package me.quincu.quinculandnodes.menu;

import de.tr7zw.nbtapi.NBTItem;
import me.quincu.quinculandnodes.util.StringUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IB {

    private Material material;
    private ItemFlag[] flags;
    private List<String> lore;
    private String display;
    private Integer customModelData;

    public IB(Material material, String display, List<String> lore, ItemFlag... flags){
        this.material = material;
        this.display = display;
        this.lore = lore;
        this.flags = flags;
        this.customModelData = null;
    }

    public IB(Material material, String display, List<String> lore, int customModelData, ItemFlag... flags){
        this.material = material;
        this.display = display;
        this.lore = lore;
        this.flags = flags;
        this.customModelData = customModelData;
    }


    private ItemStack a(){
        ItemStack i = new ItemStack(material);
        ItemMeta im = i.getItemMeta();
        im.setDisplayName(StringUtil.color(display));
        im.addItemFlags(flags);
        List<String> newLore = new ArrayList<>();
        lore.forEach(s -> {
            newLore.add(StringUtil.color(s));
        });
        im.setLore(newLore);
        if (customModelData != null) im.setCustomModelData(customModelData);
        i.setItemMeta(im);
        return i;
    }

    public ItemStack b(){
        return a();
    }

    public ItemStack bU(){
        ItemStack i = a();
        ItemMeta im = i.getItemMeta();
        im.setUnbreakable(true);
        i.setItemMeta(im);
        return i;
    }

    public ItemStack b(int amount){
        ItemStack i = a();
        i.setAmount(amount);
        return i;
    }

    public ItemStack b(String nbtKey, String nbtValue){
        ItemStack i = a();

        NBTItem nbtItem = new NBTItem(i);
        nbtItem.setString(nbtKey, nbtValue);
        return nbtItem.getItem();
    }

    public static List<String> l(String... strings){
        return new ArrayList<>(Arrays.asList(strings));
    }

}
