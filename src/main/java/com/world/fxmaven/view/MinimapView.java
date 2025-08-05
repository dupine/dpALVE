package com.world.fxmaven.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.AnchorPane;
import com.world.fxmaven.environment.TerrainMap;
import com.world.fxmaven.environment.TerrainCell;
import javafx.scene.paint.Color;
import javafx.embed.swing.SwingFXUtils;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class MinimapView extends AnchorPane {
    private final Canvas minimapCanvas;
    private final TerrainMap terrainMap;
    private float cameraX, cameraY, zoom;
    private int tileSize;
    private double sceneWidth, sceneHeight;

    public MinimapView(TerrainMap terrainMap, int tileSize, float sceneWidth, float sceneHeight) {
        this.terrainMap = terrainMap;
        this.tileSize = tileSize;
        this.sceneWidth = sceneWidth;
        this.sceneHeight = sceneHeight;
        setPrefSize(180, 180);
        setStyle("-fx-background-color: transparent; -fx-border-color: #888; -fx-border-width: 1;");
        setVisible(false);
        setMouseTransparent(true);
        minimapCanvas = new Canvas(180, 180);
        getChildren().add(minimapCanvas);
        AnchorPane.setTopAnchor(minimapCanvas, 0.0);
        AnchorPane.setLeftAnchor(minimapCanvas, 0.0);
    }

    public void updateMinimap(float cameraX, float cameraY, float zoom) {
        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.zoom = zoom;
        double mapW = terrainMap.getWidth();
        double mapH = terrainMap.getHeight();
        double viewW = sceneWidth / (tileSize * zoom);
        double viewH = sceneHeight / (tileSize * zoom);
        boolean show = mapW > viewW || mapH > viewH;
        setVisible(show);
        if (!show) return;
        GraphicsContext mgc = minimapCanvas.getGraphicsContext2D();
        mgc.clearRect(0, 0, 180, 180);
        for (int y = 0; y < 180; y++) {
            for (int x = 0; x < 180; x++) {
                int mapX = (int)(x * mapW / 180.0);
                int mapY = (int)(y * mapH / 180.0);
                TerrainCell cell = terrainMap.getCell(mapX, mapY);
                if (cell != null) {
                    cell.calcColor();
                    mgc.setFill(cell.getColor());
                    mgc.fillRect(x, y, 1, 1);
                }
            }
        }
        double scaleX = 180.0 / mapW;
        double scaleY = 180.0 / mapH;
        double vx = cameraX * scaleX;
        double vy = cameraY * scaleY;
        double vw = viewW * scaleX;
        double vh = viewH * scaleY;
        mgc.setStroke(Color.RED);
        mgc.setLineWidth(2);
        mgc.strokeRect(vx, vy, vw, vh);
    }

    /**
     * Salva la minimappa come PNG nel percorso specificato, usando il seed come nome file.
     */
    public void saveMinimapSnapshot(String directoryPath) {
        long seed = terrainMap.getSeed();
        String fileName = seed + ".png";
        File dir = new File(directoryPath);
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, fileName);
        try {
            javafx.scene.image.WritableImage image = minimapCanvas.snapshot(null, null);
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
