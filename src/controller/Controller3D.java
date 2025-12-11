// java
package controller;

import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Cube;
import model.objectdata.mesh.Mesh;
import model.objectdata.mesh.Triangle;
import model.rasterops.rasterizer.LineRasterizer;
import model.rasterops.rasterizer.LineRasterizerGraphics;
import model.rasterops.renderer.Renderer3D;
import transforms.*;
import view.Panel;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.lang.reflect.Method;

public class Controller3D implements Controller {

    private final Panel panel;
    private Renderer3D renderer3D;
    private LineRasterizer lineRasterizer;

    private Camera camera;

    private Mesh triangle;
    private Mesh arrow;
    private Mesh cube;

    private double uhel = 22.5d;
    private double posun = 0.01;

    Mat4 maticePosunu, maticeRotace;

    // pro plynulý pohyb kamery
    private volatile boolean moveForward = false;
    private volatile boolean moveBack = false;
    private volatile boolean moveLeft = false;
    private volatile boolean moveRight = false;

    private Timer movementTimer;

    public Controller3D(Panel panel) {
        this.panel = panel;

        initObjects();
        initListeners(panel);
        startMovementTimer();
        renderScene();
        // focus panelu kvuli klavesnici
        panel.setFocusable(true);
        panel.requestFocusInWindow();
    }

    @Override
    public void initObjects() {
        camera = new Camera(new Vec3D(-7.0, -7.0, 7.0),
                Math.toRadians(45.0),
                Math.toRadians(-35.0),
                1.0,
                true);
//        camera = new Camera(new Vec3D(-5.0, -5.0, 5.0),
//                Math.toRadians(45.0),
//                Math.toRadians(-30.0),
//                1.0,
//                true);

        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        renderer3D = new Renderer3D(lineRasterizer, panel);

//        triangle = new Triangle();
        arrow = new Arrow();
        cube = new Cube();
    }

    @Override
    public void initListeners(Panel panel) {

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                boolean movementKey = false;

                // na klávesu C vymazat plátno
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    // zatim reset vsech transformaci
                    arrow.setModelMat(new Mat4Identity());
                    cube.setModelMat(new Mat4Identity());
                }
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    maticeRotace = new Mat4RotZ(Math.toRadians(uhel));
                    arrow.setModelMat(arrow.getModelMat().mul(maticeRotace));
                    cube.setModelMat(cube.getModelMat().mul(maticeRotace));
                }
                if (e.getKeyCode() == KeyEvent.VK_T) {
                    maticePosunu = new Mat4Transl(posun, 0, 0);
                    arrow.setModelMat(arrow.getModelMat().mul(maticePosunu));
                    cube.setModelMat(cube.getModelMat().mul(maticePosunu));
                }

                // WASD - pouze nastavíme příznaky, reálný pohyb provádí Timer
                double az = camera.getAzimuth();
                if (e.getKeyCode() == KeyEvent.VK_W) {
                    moveForward = true;
                    movementKey = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_S) {
                    moveBack = true;
                    movementKey = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_A) {
                    moveLeft = true;
                    movementKey = true;
                }
                if (e.getKeyCode() == KeyEvent.VK_D) {
                    moveRight = true;
                    movementKey = true;
                }

                // render jen pokud to není jen zahájení plynulého pohybu
                if (!movementKey) {
                    renderScene();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                // uvolnění klávesy - zrušit příznaky plynulého pohybu
                if (e.getKeyCode() == KeyEvent.VK_W) moveForward = false;
                if (e.getKeyCode() == KeyEvent.VK_S) moveBack = false;
                if (e.getKeyCode() == KeyEvent.VK_A) moveLeft = false;
                if (e.getKeyCode() == KeyEvent.VK_D) moveRight = false;
            }
        });
    }

    private void renderScene() {
        panel.clear();
        renderer3D.setCamera(camera);
        renderer3D.render(arrow);
        renderer3D.render(cube);

        panel.repaint();
    }

    private void startMovementTimer() {
        // Timer ~60Hz; pokud je aktivní nějaký pohyb, upraví kameru a přerenderuje scénu
        movementTimer = new Timer(16, e -> {
            boolean moved = false;
            if (moveForward) {
                camera = camera.forward(posun);
                moved = true;
            }
            if (moveBack) {
                camera = camera.backward(posun);
                moved = true;
            }
            if (moveLeft) {
                camera = camera.left(posun);
                moved = true;
            }
            if (moveRight) {
                camera = camera.right(posun);
                moved = true;
            }
            if (moved) {
                renderScene();
            }
        });
        movementTimer.start();
    }

    private void printCameraDebug() {
        Vec3D p = camera.getPosition();
        Vec3D e = camera.getEye();
        System.out.printf("DEBUG CAMERA pos=(%.3f, %.3f, %.3f) eye=(%.3f, %.3f, %.3f) az=%.3f zen=%.3f fp=%b radius=%.3f%n",
                p.getX(), p.getY(), p.getZ(),
                e.getX(), e.getY(), e.getZ(),
                camera.getAzimuth(), camera.getZenith(), camera.getFirstPerson(), camera.getRadius());
    }

    private void hardClear() {
        panel.clear();
        // TODO
    }

}
