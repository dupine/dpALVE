package com.world.fxmaven.view;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import com.world.fxmaven.environment.TerrainMap;
import com.world.fxmaven.core.ChunkManager;
import java.util.concurrent.atomic.AtomicReference;

public class MapCanvasView extends Pane {

    private AnimationTimer gameLoop;
    private Canvas canvas;
    private GraphicsContext gc;
    private TerrainMap terrain;
    private float cameraX = 0, cameraY = 0, zoom = 1;
    private AtomicReference<ChunkManager> renderState;
    private int tileSize;
    private int chunkSize;
    private boolean showChunkOverlay = false;

    public MapCanvasView(AtomicReference<ChunkManager> renderState, int tileSize, int chunkSize) {
        this.renderState = renderState;
        this.tileSize = tileSize;
        this.chunkSize = chunkSize;
        canvas = new Canvas(800, 600);
        gc = canvas.getGraphicsContext2D();
        getChildren().add(canvas);
        widthProperty().addListener((obs, oldVal, newVal) -> canvas.setWidth(newVal.doubleValue()));
        heightProperty().addListener((obs, oldVal, newVal) -> canvas.setHeight(newVal.doubleValue()));
        startGameLoop();
    }

    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                redraw();
            }
        };
        gameLoop.start();
    }

    private void redraw() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        ChunkManager cm = renderState.get();
        if (cm == null) return;
        int chunkSize = this.chunkSize;
        int tileSize = this.tileSize;
        float cameraX = this.cameraX;
        float cameraY = this.cameraY;
        float zoom = this.zoom;
        int minChunkX = (int)Math.floor(cameraX / chunkSize);
        int minChunkY = (int)Math.floor(cameraY / chunkSize);
        int maxChunkX = (int)Math.ceil((cameraX + canvas.getWidth() / (tileSize * zoom)) / chunkSize);
        int maxChunkY = (int)Math.ceil((cameraY + canvas.getHeight() / (tileSize * zoom)) / chunkSize);
        for (int cy = minChunkY; cy < maxChunkY; cy++) {
            for (int cx = minChunkX; cx < maxChunkX; cx++) {
                com.world.fxmaven.core.Chunk chunk = cm.getChunk(new com.world.fxmaven.utils.Vector2(cx, cy));
                if (chunk == null) continue;
                com.world.fxmaven.environment.TerrainCell[][] cells = chunk.getCells();
                for (int y = 0; y < chunkSize; y++) {
                    for (int x = 0; x < chunkSize; x++) {
                        int mapX = cx * chunkSize + x;
                        int mapY = cy * chunkSize + y;
                        if (cells[x][y] == null) continue;
                        cells[x][y].calcColor();
                        gc.setFill(cells[x][y].getColor());
                        double px = Math.round((mapX - cameraX) * tileSize * zoom);
                        double py = Math.round((mapY - cameraY) * tileSize * zoom);
                        double size = Math.ceil(tileSize * zoom) + 1;
                        gc.fillRect(px, py, size, size);
                    }
                }
                // Overlay chunk
                if (showChunkOverlay) {
                    double chunkPx = (cx * chunkSize - cameraX) * tileSize * zoom;
                    double chunkPy = (cy * chunkSize - cameraY) * tileSize * zoom;
                    double chunkW = chunkSize * tileSize * zoom;
                    double chunkH = chunkSize * tileSize * zoom;
                    gc.setStroke(javafx.scene.paint.Color.ORANGE);
                    gc.setLineWidth(2.0);
                    gc.strokeRect(chunkPx, chunkPy, chunkW, chunkH);
                }
            }
        }
        // Griglia solo se zoom massimo
        if (zoom >= 10.0f) {
            gc.setStroke(javafx.scene.paint.Color.rgb(0,0,0,0.3));
            int w = (int)Math.ceil(canvas.getWidth() / (tileSize * zoom));
            int h = (int)Math.ceil(canvas.getHeight() / (tileSize * zoom));
            int startX = (int)Math.floor(cameraX);
            int startY = (int)Math.floor(cameraY);
            for (int y = 0; y <= h; y++) {
                double yPix = Math.round((startY + y - cameraY) * tileSize * zoom);
                gc.strokeLine(0, yPix, canvas.getWidth(), yPix);
            }
            for (int x = 0; x <= w; x++) {
                double xPix = Math.round((startX + x - cameraX) * tileSize * zoom);
                gc.strokeLine(xPix, 0, xPix, canvas.getHeight());
            }
        }
    }

    public void setCamera(float cameraX, float cameraY, float zoom) {
        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.zoom = zoom;
    }

    // Metodo pubblico per toggle overlay chunk
    public void toggleChunkOverlay() {
        showChunkOverlay = !showChunkOverlay;
    }
}