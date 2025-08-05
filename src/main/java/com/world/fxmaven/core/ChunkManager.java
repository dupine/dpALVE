package com.world.fxmaven.core;

import com.world.fxmaven.utils.Vector2;
import com.world.fxmaven.biology.Entity;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class ChunkManager {
    private int chunkSize;
    private Map<Vector2, Chunk> chunks;
    private List<Entity> allEntities; // solo per query globali

    public ChunkManager(int chunkSize) {
        this.chunkSize = chunkSize;
        this.chunks = new HashMap<>();
        this.allEntities = new ArrayList<>();
    }

    public Chunk getChunk(Vector2 chunkPos) {
        return chunks.get(chunkPos);
    }

    public Chunk getOrCreateChunk(Vector2 chunkPos) {
        Chunk c = chunks.get(chunkPos);
        if (c == null) {
            c = new Chunk(chunkPos, chunkSize);
            chunks.put(chunkPos, c);
        }
        return c;
    }

    public void addChunk(Chunk chunk) {
        chunks.put(chunk.getPosition(), chunk);
    }

    public void addEntity(Entity e, Vector2 chunkPos) {
        Chunk chunk = getOrCreateChunk(chunkPos);
        chunk.addEntity(e);
        if (!allEntities.contains(e)) allEntities.add(e);
    }

    public void removeEntity(Entity e, Vector2 chunkPos) {
        Chunk chunk = getChunk(chunkPos);
        if (chunk != null) {
            chunk.removeEntity(e);
        }
        allEntities.remove(e);
    }

    public void moveEntity(Entity e, Vector2 oldChunkPos, Vector2 newChunkPos) {
        Chunk oldChunk = getChunk(oldChunkPos);
        Chunk newChunk = getOrCreateChunk(newChunkPos);
        if (oldChunk != null) oldChunk.removeEntity(e);
        if (!newChunk.getEntities().contains(e)) newChunk.addEntity(e);
    }

    public List<Chunk> getChunksInView(Vector2 topLeft, Vector2 bottomRight) {
        List<Chunk> visible = new ArrayList<>();
        for (int x = (int)topLeft.getX(); x <= (int)bottomRight.getX(); x++) {
            for (int y = (int)topLeft.getY(); y <= (int)bottomRight.getY(); y++) {
                Chunk c = getChunk(new Vector2(x, y));
                if (c != null) visible.add(c);
            }
        }
        return visible;
    }

    public void update(List<Chunk> visibleChunks) {
        for (Chunk c : visibleChunks) {
            c.update();
        }
    }

    public int getChunkSize() {
        return chunkSize;
    }

    public List<Entity> getAllEntities() {
        return allEntities;
    }

    public List<Chunk> getAllChunks() {
        return new ArrayList<>(chunks.values());
    }
}
