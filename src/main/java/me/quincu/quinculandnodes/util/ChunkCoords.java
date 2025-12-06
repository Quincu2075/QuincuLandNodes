package me.quincu.quinculandnodes.util;

public class ChunkCoords {

    private int x;
    private int z;

    public ChunkCoords(int x, int z){
        this.x = x;
        this.z = z;
    }

    public int getZ() {
        return z;
    }

    public int getX() {
        return x;
    }

    @Override
    public boolean equals(Object o){
        if (!(o instanceof ChunkCoords)) return false;
        ChunkCoords chunkCoordsOher = (ChunkCoords) o;
        return chunkCoordsOher.x == this.x && chunkCoordsOher.z == this.z;
    }
}
