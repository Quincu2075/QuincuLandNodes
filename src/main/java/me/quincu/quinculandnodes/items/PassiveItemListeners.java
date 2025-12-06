package me.quincu.quinculandnodes.items;

import me.quincu.quinculandnodes.QuincuLandNodes;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;

public class PassiveItemListeners implements Listener {

    private ArrayList<Location> broken;

    public PassiveItemListeners(){
        this.broken = new ArrayList<>();
    }

    public static final int RES_TOTEM_CMD = Items.RESISTANCE_TOTEM.getItemMeta().getCustomModelData();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event){
        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;
        Player player = (Player) entity;

        if (!hasResTotem(player)) return;
        QuincuLandNodes.t.getLogger().warning("Reduced dmg for res totem holder " + player.getName() + "!");
        event.setDamage(event.getDamage() * 0.9);

    }

    private boolean hasResTotem(Player player){

        for (ItemStack item : player.getInventory().getContents()){
            if (item == null) continue;
            if (item.getType() != (Material.TOTEM_OF_UNDYING)) continue;
            if (!item.getItemMeta().hasCustomModelData()) continue;
            if (item.getItemMeta().getCustomModelData() == RES_TOTEM_CMD) return true;
        }

        return false;

    }

    public static final int BLAST_PICK_CMD = Items.BLAST_PICKAXE.getItemMeta().getCustomModelData();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event){
        Player player = event.getPlayer();
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.getType() != Material.NETHERITE_PICKAXE) return;
        if (!mainHand.getItemMeta().hasCustomModelData()) return;
        if (mainHand.getItemMeta().getCustomModelData() != BLAST_PICK_CMD) return;

        if (this.broken.contains(event.getBlock().getLocation())){
            this.broken.remove(event.getBlock().getLocation());
            return;
        }

        Block targetBlock = player.getTargetBlockExact(5);
        if (targetBlock == null) return;

        // Get the player's facing direction (flat/horizontal only)
        BlockFace face = getHorizontalFacing(player);

        // Early exit if not facing a horizontal direction (just in case)
        if (face == null) return;

        Location base = targetBlock.getLocation();
        Vector forward = face.getDirection(); // Depth
        Vector right = getRightVector(face);  // Width
        Vector up = new Vector(0, 1, 0);       // Height (1 up and 1 down)

        for (int depth = 0; depth < 2; depth++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    Vector offset = forward.clone().multiply(depth)
                            .add(right.clone().multiply(dx))
                            .add(up.clone().multiply(dy));
                    Block block = base.clone().add(offset).getBlock();
                    if (block.getType().isAir()) continue;
                    this.broken.add(block.getLocation());
                    player.breakBlock(block);
                }
            }
        }
    }

    public BlockFace getHorizontalFacing(Player player) {
        BlockFace face = player.getFacing();
        switch (face) {
            case NORTH:
            case SOUTH:
            case EAST:
            case WEST:
                return face;
            default:
                return null; // Ignore UP, DOWN, etc.
        }
    }

    public Vector getRightVector(BlockFace facing) {
        switch (facing) {
            case NORTH: return new Vector(1, 0, 0);  // Right is east
            case SOUTH: return new Vector(-1, 0, 0); // Right is west
            case EAST:  return new Vector(0, 0, 1);  // Right is south
            case WEST:  return new Vector(0, 0, -1); // Right is north
            default: return new Vector(0, 0, 0);
        }
    }

}
