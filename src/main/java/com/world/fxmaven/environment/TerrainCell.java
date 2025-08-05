package com.world.fxmaven.environment;

import javafx.scene.paint.Color;

public class TerrainCell {
    float altitude;
    Color c;

    public TerrainCell(){
        this.altitude = 0.0f;
        this.c = new Color(0, 0, 0, 0);
    }

    public void calcColor() {
        float alt = this.altitude;

        if (alt < 0.0f) {
            double t = Math.max(0, Math.min(1, -alt));
            double r = (1 - t) * 0.227 + t * 0.0;
            double g = (1 - t) * 0.482 + t * 0.2;
            double b = (1 - t) * 0.835 + t * 0.4;
            c = new Color(r, g, b, 1);
        } else if (alt <= 0.2f) {
            // Spiaggia: beige sabbia
            c = new Color(0.93, 0.86, 0.72, 1); // #ede0b8
        } else if (alt <= 0.3f) {
            // Pianura: verde oliva chiaro
            c = new Color(0.72, 0.78, 0.56, 1); // #b8c78f
        } else if (alt <= 0.4f) {
            // Collina: verde oliva scuro
            c = new Color(0.44, 0.56, 0.28, 1); // #718f48
        } else {
            // Neve: grigio chiaro
            c = new Color(0.93, 0.95, 0.96, 1); // #edf2f5
        }
    }

    public Color getColor(){return c;}
}
