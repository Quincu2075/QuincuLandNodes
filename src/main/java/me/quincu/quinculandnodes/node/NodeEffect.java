package me.quincu.quinculandnodes.node;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class NodeEffect {

    private PotionEffectType potionEffectType;
    private int amplifier; //0 = 1

    public NodeEffect  (PotionEffectType potionEffectType, int amplifier){
        this.amplifier = amplifier;
        this.potionEffectType = potionEffectType;
    }

    public PotionEffectType getPotionEffectType() {
        return potionEffectType;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public void apply(Player player){
        //200 ticks of effect
        player.addPotionEffect(new PotionEffect(potionEffectType, 440, amplifier, false, false, true));
    }

    @Override
    public String toString(){
        return potionEffectType.getName() + ":" +  amplifier;
    }

    public static NodeEffect get(String data){
        String[] dataSplit = data.split(":");
        PotionEffectType pet = PotionEffectType.getByName(dataSplit[0]);
        int amplifier = Integer.parseInt(dataSplit[1]);
        return new NodeEffect(pet, amplifier);
    }
}
