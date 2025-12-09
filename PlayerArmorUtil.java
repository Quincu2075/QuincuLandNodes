package me.nexarisPaperCombat.armor;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class PlayerArmorUtil {

    public static void updateNormal(Player sentTo, Player other) {
        ServerPlayer viewer = ((CraftPlayer) sentTo).getHandle();
        ServerPlayer target = ((CraftPlayer) other).getHandle();

        // Build the equipment list from the target's *actual* inventory
        List<Pair<EquipmentSlot, ItemStack>> equipment = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            equipment.add(Pair.of(slot, target.getItemBySlot(slot)));
        }

        // Send it so viewer sees target's real gear again
        ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(
                target.getId(),
                equipment,
                false // don't sanitize, send exactly what the player is wearing
        );

        viewer.connection.send(packet);
    }

    public static void sendAllyPacket(Player sentTo, Player enemy) {
        ServerPlayer viewer = ((CraftPlayer) sentTo).getHandle();
        ServerPlayer target = ((CraftPlayer) enemy).getHandle();

        // Create red-dyed leather armor
        ItemStack redHelmet = dyedLeather(Items.LEATHER_HELMET, DyeColor.BLUE);
        ItemStack redChest = dyedLeather(Items.LEATHER_CHESTPLATE, DyeColor.BLUE);
        ItemStack redLegs = dyedLeather(Items.LEATHER_LEGGINGS, DyeColor.BLUE);
        ItemStack redBoots = dyedLeather(Items.LEATHER_BOOTS, DyeColor.BLUE);

        // Build list of slot updates
        List<Pair<EquipmentSlot, ItemStack>> equipment = List.of(
                Pair.of(EquipmentSlot.HEAD, redHelmet),
                Pair.of(EquipmentSlot.CHEST, redChest),
                Pair.of(EquipmentSlot.LEGS, redLegs),
                Pair.of(EquipmentSlot.FEET, redBoots),
                Pair.of(EquipmentSlot.MAINHAND, target.getItemBySlot(EquipmentSlot.MAINHAND)),
                Pair.of(EquipmentSlot.OFFHAND, target.getItemBySlot(EquipmentSlot.OFFHAND))
        );

        // Send packet to viewer only
        ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(
                target.getId(),
                equipment,
                false // sanitize = false means we send items exactly as given
        );

        viewer.connection.send(packet);
    }

    public static void sendEnemyPacket(Player sentTo, Player enemy) {
        ServerPlayer viewer = ((CraftPlayer) sentTo).getHandle();
        ServerPlayer target = ((CraftPlayer) enemy).getHandle();

        // Create red-dyed leather armor
        ItemStack redHelmet = dyedLeather(Items.LEATHER_HELMET, DyeColor.RED);
        ItemStack redChest = dyedLeather(Items.LEATHER_CHESTPLATE, DyeColor.RED);
        ItemStack redLegs = dyedLeather(Items.LEATHER_LEGGINGS, DyeColor.RED);
        ItemStack redBoots = dyedLeather(Items.LEATHER_BOOTS, DyeColor.RED);

        // Build list of slot updates
        List<Pair<EquipmentSlot, ItemStack>> equipment = List.of(
                Pair.of(EquipmentSlot.HEAD, redHelmet),
                Pair.of(EquipmentSlot.CHEST, redChest),
                Pair.of(EquipmentSlot.LEGS, redLegs),
                Pair.of(EquipmentSlot.FEET, redBoots),
                Pair.of(EquipmentSlot.MAINHAND, target.getItemBySlot(EquipmentSlot.MAINHAND)),
                Pair.of(EquipmentSlot.OFFHAND, target.getItemBySlot(EquipmentSlot.OFFHAND))
        );

        // Send packet to viewer only
        ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(
                target.getId(),
                equipment,
                false // sanitize = false means we send items exactly as given
        );

        viewer.connection.send(packet);
    }

    // Utility: dye leather armor
    private static ItemStack dyedLeather(net.minecraft.world.item.Item armorItem, DyeColor color) {
        ItemStack stack = new ItemStack(armorItem);
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color.getTextureDiffuseColor(), true));
        return stack;
    }

}
