package me.quincu.quinculandnodes.node;

import org.bukkit.Material;

public class NodePayout {

    private Material material;
    private int amount;


    public NodePayout(Material material, int amount){
        this.material = material;
        this.amount = amount;
    }

    public Material getMaterial() {
        return material;
    }

    public int getAmount() {
        return amount;
    }
}
