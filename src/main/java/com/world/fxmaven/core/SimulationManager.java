package com.world.fxmaven.core;

import com.world.fxmaven.environment.TerrainMap;

public class SimulationManager {
    private ChunkManager simulationState;
    private Thread simulationThread;
    private final int chunkSize;
    private final int mapWidth;
    private final int mapHeight;
    private final com.world.fxmaven.environment.TerrainMap terrainMap;
    private final java.util.concurrent.atomic.AtomicReference<ChunkManager> renderState;

    public SimulationManager(TerrainMap terrainMap, int chunkSize, java.util.concurrent.atomic.AtomicReference<ChunkManager> renderState) {
        this.terrainMap = terrainMap;
        this.chunkSize = chunkSize;
        this.mapWidth = terrainMap.getWidth();
        this.mapHeight = terrainMap.getHeight();
        this.renderState = renderState;
        initChunks();
        startSimulationThread();
    }

    private void initChunks() {
        simulationState = new ChunkManager(chunkSize);
        for (int y = 0; y < mapHeight; y++) {
            for (int x = 0; x < mapWidth; x++) {
                int chunkX = x / chunkSize;
                int chunkY = y / chunkSize;
                com.world.fxmaven.utils.Vector2 chunkPos = new com.world.fxmaven.utils.Vector2(chunkX, chunkY);
                Chunk chunk = simulationState.getOrCreateChunk(chunkPos);
                int localX = x % chunkSize;
                int localY = y % chunkSize;
                chunk.getCells()[localX][localY] = terrainMap.getCell(x, y);
            }
        }
        renderState.set(simulationState);
    }

    private void startSimulationThread() {
        simulationThread = new Thread(() -> {
            while (true) {
                simulationState.update(simulationState.getAllChunks());
                renderState.set(simulationState);
                try {
                    Thread.sleep(16); // ~60 FPS
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        simulationThread.setDaemon(true);
        simulationThread.start();
    }

    public ChunkManager getSimulationState() {
        return simulationState;
    }
}
