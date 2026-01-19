package edu.tk.game3d.controller;

import edu.tk.game3d.engine.GameLoop;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.CullFace;
import javafx.scene.transform.Rotate;

import java.net.URL;
import java.util.HashSet;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;

public class BaseController implements Initializable {

    @FXML
    private Group root;
    private Group playerGroup;
    private PerspectiveCamera camera;
    private Group cameraRig;
    private double orbitAngle = 0.0;
    private GameLoop gameLoop;
    private boolean isSetup = false;

    private Rotate rotateX = new Rotate(0, Rotate.X_AXIS);
    private Rotate rotateY = new Rotate(0, Rotate.Y_AXIS);
    private Rotate rotateZ = new Rotate(0, Rotate.Z_AXIS);

    private final Set<KeyCode> pressedKeys = new HashSet<>();

    final float ROT_SPEED = 60.0f;
    final float ZOOM_SPEED = 500.0f;
    final float ORBIT_SPEED = 60.0f;

    PhongMaterial material = new PhongMaterial();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        material.setDiffuseMap(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/edu/tk/game3d/textures/Texture_3_Diffuse.png"))));
        material.setSpecularColor(Color.BLACK);

        Box box = new Box();
        box.setMaterial(material);
        box.setCullFace(CullFace.BACK);
        box.setWidth(200.0);
        box.setHeight(200.0);
        box.setDepth(200.0);

        playerGroup = new Group(box);
        playerGroup.getTransforms().addAll(rotateX, rotateY, rotateZ);

        root.getChildren().add(playerGroup);
        camera = new PerspectiveCamera(true);

        gameLoop = new GameLoop() {

            /**
             * Immer aktiv
             */
            @Override
            public void handle(long now) {
                super.handle(now);
            }

            /**
             * Nur aktiv, solange GameLoop nicht pausiert wurde.
             */
            @Override
            public void tick(float secondsSinceLastFrame) {
                setup();
                rotateY.setAngle(rotateY.getAngle() + secondsSinceLastFrame * ROT_SPEED);
                processInput(secondsSinceLastFrame);
            }
        };
        gameLoop.start();
    }

    public void setup() {
        if (isSetup) {
            return;
        }

        root.getScene().setCamera(camera);
        camera.setFieldOfView(35);
        camera.setTranslateZ(-1000);
        camera.setNearClip(0.1);
        camera.setFarClip(2000);

        rotateX.setAngle(30);

        cameraRig = new Group();
        cameraRig.getChildren().add(camera);
        root.getChildren().add(cameraRig);

        setupInputHandlers();

        isSetup = true;
        System.out.println("SETUP DONE");
    }

    private void setupInputHandlers() {
        var scene = root.getScene();
        scene.setOnKeyPressed(event -> pressedKeys.add(event.getCode()));
        scene.setOnKeyReleased(event -> pressedKeys.remove(event.getCode()));
    }

    private void processInput(float delta) {
        if (pressedKeys.contains(KeyCode.UP)) {
            rotateX.setAngle(rotateX.getAngle() - ROT_SPEED * delta);
        }
        if (pressedKeys.contains(KeyCode.DOWN)) {
            rotateX.setAngle(rotateX.getAngle() + ROT_SPEED * delta);
        }
        if (pressedKeys.contains(KeyCode.W)) {

            // Nach vorne zoomen = Kamera näher an die Szene → Z-Wert erhöhen (weniger negativ)
            double newZ = camera.getTranslateZ() + ZOOM_SPEED * delta;
            if (newZ <= -50) { // Mindestabstand: nicht näher als 50 Einheiten an die Box
                camera.setTranslateZ(newZ);
            }
        }
        if (pressedKeys.contains(KeyCode.S)) {

            // Zurückzoomen = Kamera weiter weg → Z-Wert verringern (stärker negativ)
            double newZ = camera.getTranslateZ() - ZOOM_SPEED * delta;
            if (newZ >= -1000) { // Maximaler Abstand
                camera.setTranslateZ(newZ);
            }
        }
        if (pressedKeys.contains(KeyCode.A)) {
            orbitAngle += ORBIT_SPEED * delta; // gegen den Uhrzeigersinn
        }
        if (pressedKeys.contains(KeyCode.D)) {
            orbitAngle -= ORBIT_SPEED * delta; // im Uhrzeigersinn
        }

        cameraRig.getTransforms().setAll(new Rotate(orbitAngle, Rotate.Y_AXIS));

        // Rotation begrenzen
        double currentX = rotateX.getAngle();
        if (currentX > 85) rotateX.setAngle(85);
        else if (currentX < -85) rotateX.setAngle(-85);
    }

    public void togglePause() {
        if (gameLoop.isPaused()) {
            gameLoop.play();
            System.out.println("PLAYING");
        } else {
            gameLoop.pause();
            System.out.println("PAUSED");
        }
    }

}
