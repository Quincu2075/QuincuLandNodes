package me.quincu.quinculandnodes.admin;

import me.quincu.quinculandnodes.QuincuLandNodes;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class NodeTickDelayCMD implements CommandExecutor {

    //Only meant for testing caps and war behavior in low TPS wars

    private long delay;

    public NodeTickDelayCMD(){

        this.delay = 0;

        Bukkit.getScheduler().scheduleSyncRepeatingTask(QuincuLandNodes.t, new Runnable() {
            @Override
            public void run() {
                long start = System.currentTimeMillis();
                while (true){
                    if (start + delay <= System.currentTimeMillis()) break;
                }
            }
        },1,1);

    }


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

        if (!sender.isOp()){
            sender.sendMessage("not operator!");
            return true;
        }

        try {
            int del = Integer.parseInt(args[0]);
            this.delay = del;

            sender.sendMessage("Tick delay set to " + del + "!");
        }catch (NumberFormatException bfe){
            sender.sendMessage("Invalid number!");
            return true;
        }

        return true;
    }
}
