package me.quincu.quinculandnodes.node.war;

import me.quincu.quinculandnodes.node.Node;

public class LoadedWar extends NodeWar{
    private String id;
    protected LoadedWar(Node defender, WarEntity attacker, long start, long durationMS, String id) {
        super(defender, attacker, start, durationMS);
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }
}
