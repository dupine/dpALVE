package com.world.fxmaven.core;

import com.world.fxmaven.environment.TerrainMap;
import com.world.fxmaven.view.MapCanvasView;
import com.world.fxmaven.view.MinimapView;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.geometry.Pos;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

public class Application extends javafx.application.Application {

    // Costanti di configurazione
    private static final float SCENE_WIDTH = 1200f;
    private static final float SCENE_HEIGHT = 800f;
    private static final int MAX_VISIBLE_CELLS = 500;

    private float zoom, cameraX, cameraY;
    private int width = 2048, height = 2048;
    private double lastMouseX, lastMouseY;
    private AtomicReference<ChunkManager> renderState = new AtomicReference<>();
    private SimulationManager simulationManager;

    private HBox createBottomBar(Button chunkBtn, Button fullscreenBtn, Button resetViewBtn) {
        HBox bottomBar = new HBox(20);
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setStyle("-fx-background-color: #222; -fx-padding: 10;");
        bottomBar.getChildren().addAll(chunkBtn, fullscreenBtn, resetViewBtn);
        return bottomBar;
    }

    private Scene createScene(BorderPane root, MinimapView minimapView, float sceneWidth, float sceneHeight) {
        StackPane overlayPane = new StackPane(root);
        overlayPane.getChildren().add(minimapView);
        StackPane.setAlignment(minimapView, Pos.TOP_RIGHT);
        return new Scene(overlayPane, (int)sceneWidth, (int)sceneHeight);
    }

    @Override
    public void start(Stage stage) throws IOException {
        TerrainMap terrainMap = new TerrainMap(width, height, 4);
        int tileSize = terrainMap.getScale();
        float sceneWidth = SCENE_WIDTH;
        float sceneHeight = SCENE_HEIGHT;
        zoom = 1.0f;
        cameraX = (terrainMap.getWidth() / 2.0f) - (sceneWidth / (2.0f * tileSize * zoom));
        cameraY = (terrainMap.getHeight() / 2.0f) - (sceneHeight / (2.0f * tileSize * zoom));
        MapCanvasView mapCanvasView = new MapCanvasView(renderState, tileSize, 32);

        BorderPane root = new BorderPane();
        root.setCenter(mapCanvasView);

        MinimapView minimapView = new MinimapView(terrainMap, tileSize, sceneWidth, sceneHeight);
        Scene scene = createScene(root, minimapView, sceneWidth, sceneHeight);

        Runnable updateCameraAndMinimap = () -> {
            mapCanvasView.setCamera(cameraX, cameraY, zoom);
            minimapView.updateMinimap(cameraX, cameraY, zoom);
        };
        java.util.function.BiConsumer<Double, Double> moveCamera = (dx, dy) -> {
            cameraX -= (float) (dx / (tileSize * zoom));
            cameraY -= (float) (dy / (tileSize * zoom));
            updateCameraAndMinimap.run();
        };
        java.util.function.Consumer<Double> zoomCamera = (deltaY) -> {
            float zoomFactor = 1.1f;
            float oldZoom = zoom;
            double mouseX = lastMouseX;
            double mouseY = lastMouseY;
            float minZoomByWidth = sceneWidth / (MAX_VISIBLE_CELLS * tileSize);
            float minZoomByHeight = sceneHeight / (MAX_VISIBLE_CELLS * tileSize);
            float minZoom = Math.max(minZoomByWidth, Math.min(minZoomByHeight, 10.0f));
            if (deltaY > 0) {
                zoom *= zoomFactor;
            } else {
                zoom /= zoomFactor;
            }
            zoom = Math.max(minZoom, Math.min(zoom, 10.0f));
            float mouseCellX = (float)(cameraX + mouseX / (tileSize * oldZoom));
            float mouseCellY = (float)(cameraY + mouseY / (tileSize * oldZoom));
            cameraX = mouseCellX - (float)(mouseX / (tileSize * zoom));
            cameraY = mouseCellY - (float)(mouseY / (tileSize * zoom));
            updateCameraAndMinimap.run();
        };

        scene.widthProperty().addListener((obs, o, n) -> minimapView.updateMinimap(cameraX, cameraY, zoom));
        scene.heightProperty().addListener((obs, o, n) -> minimapView.updateMinimap(cameraX, cameraY, zoom));
        mapCanvasView.widthProperty().addListener((obs, o, n) -> minimapView.updateMinimap(cameraX, cameraY, zoom));
        mapCanvasView.heightProperty().addListener((obs, o, n) -> minimapView.updateMinimap(cameraX, cameraY, zoom));
        mapCanvasView.setOnMouseDragged(e -> minimapView.updateMinimap(cameraX, cameraY, zoom));
        mapCanvasView.setOnScroll(e -> minimapView.updateMinimap(cameraX, cameraY, zoom));
        scene.setOnMouseDragged(event -> {
            double dx = event.getSceneX() - lastMouseX;
            double dy = event.getSceneY() - lastMouseY;
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
            moveCamera.accept(dx, dy);
        });
        scene.setOnScroll(event -> {
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
            zoomCamera.accept(event.getDeltaY());
        });

        Button chunkBtn = new Button("Mostra Chunk");
        Button fullscreenBtn = new Button("Full Screen");
        Button resetViewBtn = new Button("Centra Vista");
        Button saveMinimapBtn = new Button("Salva Minimap");
        HBox bottomBar = createBottomBar(chunkBtn, fullscreenBtn, resetViewBtn);
        bottomBar.getChildren().add(saveMinimapBtn);
        root.setBottom(bottomBar);

        fullscreenBtn.setOnAction(e -> {
            stage.setFullScreen(!stage.isFullScreen());
            fullscreenBtn.setText(stage.isFullScreen() ? "Esci Full Screen" : "Full Screen");
        });
        chunkBtn.setOnAction(e -> mapCanvasView.toggleChunkOverlay());
        resetViewBtn.setOnAction(e -> {
            cameraX = (terrainMap.getWidth() / 2.0f) - (sceneWidth / (2.0f * tileSize * zoom));
            cameraY = (terrainMap.getHeight() / 2.0f) - (sceneHeight / (2.0f * tileSize * zoom));
            updateCameraAndMinimap.run();
        });
        saveMinimapBtn.setOnAction(e -> {
            minimapView.saveMinimapSnapshot("H:\\antonMain\\Desktop\\ALVE\\FXMaven\\images\\screenshots");
        });

        minimapView.updateMinimap(cameraX, cameraY, zoom);

        stage.setTitle("ALVE!");
        stage.setScene(scene);
        stage.show();

        int chunkSize = 32;
        simulationManager = new SimulationManager(terrainMap, chunkSize, renderState);

        scene.setOnMousePressed(event -> {
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
        });

        scene.setOnMouseDragged(event -> {
            double dx = event.getSceneX() - lastMouseX;
            double dy = event.getSceneY() - lastMouseY;
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
            moveCamera.accept(dx, dy);
        });
        scene.setOnScroll(event -> {
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
            zoomCamera.accept(event.getDeltaY());
        });
    }


    public static void main(String[] args) {
        launch();
    }
}