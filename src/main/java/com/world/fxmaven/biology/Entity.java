package com.world.fxmaven.biology;

import com.world.fxmaven.core.Collidable;
import com.world.fxmaven.utils.Vector2;
import javafx.scene.paint.Color;
import java.io.Serializable;

public abstract class Entity extends Collidable{
    protected Vector2 position;

    public Entity(Vector2 position) {
        this.position = position;
    }



    @Override
    public boolean pointInside(Vector2 p) {
        // Implementazione specifica
        return false;
    }

    @Override
    public boolean rayIntersects(Vector2 start, Vector2 end) {
        // Implementazione specifica
        return false;
    }

    @Override
    public void rayCollisions(Vector2 start, Vector2 end, Collision[] collisions) {
        // Implementazione specifica
    }

    @Override
    public Color getColor() {
        // Implementazione specifica
        return Color.BLACK;
    }

    @Override
    public Vector2[] getBoundingBox() {
        // Implementazione specifica
        return new Vector2[0];
    }

    @Override
    public boolean handlePotentialCollision(Collidable other, float delta) {
        // Implementazione specifica
        return false;
    }
}