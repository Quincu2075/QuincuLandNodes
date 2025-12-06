package me.quincu.quinculandnodes.items;

import me.quincu.quinculandnodes.menu.IB;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class Items {

    public static final ItemStack BLAST_PICKAXE = new IB(Material.NETHERITE_PICKAXE, "&#2E003E&lBlast Pickaxe", new ArrayList<>(), 941, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).bU(); //3x3 mining pickaxe
    public static final ItemStack RESISTANCE_TOTEM = new IB(Material.TOTEM_OF_UNDYING, "&#CFB53B&lResistance Totem", new ArrayList<>(), 841, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).bU(); //10% less dmg each hit
    public static final ItemStack AIMING_SWORD = new IB(Material.NETHERITE_SWORD, "&#FFE4E1&lAiming Sword", new ArrayList<>(), 741, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).bU();; //shoots slow falling arrow
    public static final ItemStack DEFENDER_BLADE = new IB(Material.NETHERITE_SWORD, "&#00E5EE&lDefender's Blade", new ArrayList<>(), 742, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).bU();; //applies res 1
    public static final ItemStack VIPERS_EDGE = new IB(Material.NETHERITE_SWORD, "&#013220&lViper's Edge", new ArrayList<>(), 743, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).bU();; //applies poison to enemy

}
