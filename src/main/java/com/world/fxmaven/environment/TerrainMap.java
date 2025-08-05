package com.world.fxmaven.environment;

import static com.world.fxmaven.utils.Mapping.map;
import static com.world.fxmaven.utils.OpenSimplex2S.noise2_ImproveX;

import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.world.fxmaven.biology.*;

public class TerrainMap implements Iterable<Entity> {
    private int width, height;
    private TerrainCell[][] terrain;
    int scale;
    double noiseScale = 0.01;
    private long seed;

    private final List<Entity> entities = new ArrayList<>();

    public TerrainMap(int w, int h, int s) {
        scale = s;
        width = w/scale; height = h/scale;
        terrain = new TerrainCell[width][height];
        this.seed = new Random().nextLong();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                terrain[x][y] = new TerrainCell();
                // potrei anche creare prima una forma geometrica
                float noise = (float) noise2_ImproveX(seed, x * noiseScale, y * noiseScale);
                terrain[x][y].altitude = map(noise, -1f, 1f, -1f, 0.5f);
                terrain[x][y].c = new javafx.scene.paint.Color(0, 0, 0, 0);
            }
        }
    }

    public void addEntity(Entity entity) {
        entities.add(entity);
    }

    public void removeEntity(Entity entity) {
        entities.remove(entity);
    }

    public List<Entity> getEntities() {
        return entities;
    }

    @Override
    public Iterator<Entity> iterator() {
        return entities.iterator();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getScale() {
        return scale;
    }

    public TerrainCell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return null;
        }
        return terrain[x][y];
    }

    public long getSeed() {
        return seed;
    }
}
