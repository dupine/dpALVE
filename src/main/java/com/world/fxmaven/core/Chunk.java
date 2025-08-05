package com.world.fxmaven.core;

import com.world.fxmaven.environment.TerrainCell;
import com.world.fxmaven.utils.Vector2;
import com.world.fxmaven.biology.Entity;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Rectangle2D;

public class Chunk {
    private Vector2 position;
    private TerrainCell[][] cells;
    private List<Entity> entities;
    private int size;

    public Chunk(Vector2 position, int size) {
        this.position = position;
        this.size = size;
        this.cells = new TerrainCell[size][size];
        this.entities = new ArrayList<>();
    }

    public Vector2 getPosition() {
        return position;
    }

    public TerrainCell[][] getCells() {
        return cells;
    }

    public boolean contains(Vector2 cellPos) {
        int x = (int) cellPos.getX();
        int y = (int) cellPos.getY();
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public void addEntity(Entity e) {
        entities.add(e);
    }

    public void removeEntity(Entity e) {
        entities.remove(e);
    }

    public Rectangle2D getBounds() {
        int x = (int) position.getX() * size;
        int y = (int) position.getY() * size;
        return new Rectangle2D(x, y, size, size);
    }

    public void update() {
        // Logica di update locale del chunk (es: update celle/entità)
        // Da implementare secondo necessità
    }
}
