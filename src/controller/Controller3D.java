// java
package controller;

import model.objectdata.mesh.*;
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
    private Mesh osy;
    private Mesh tetrahedron;
    private Mesh starPrism;

    private double uhel = 22.5d;
    private double posun = 0.01;

    Mat4 maticePosunu, maticeRotace;
    private Mat4 proj;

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
        camera = new Camera(new Vec3D(2.2, 2.2, 3.0),
                Math.PI * 1.25,
                -1 * (Math.PI / 4),
                5, true);
//        camera = new Camera(new Vec3D(-5.0, -5.0, 5.0),
//                Math.toRadians(45.0),
//                Math.toRadians(-30.0),
//                5.0, true);
        proj = new Mat4PerspRH(Math.toRadians(90), (double) panel.getHeight()/panel.getWidth(), 0.1, 100);


        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        renderer3D = new Renderer3D(lineRasterizer, panel);

//        triangle = new Triangle();
//        arrow = new Arrow();
        cube = new Cube();
        osy = new Osy();
        tetrahedron = new Tetrahedron();
        starPrism = new StarPrism();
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
//                    arrow.setModelMat(new Mat4Identity());
                    cube.setModelMat(new Mat4Identity());
                    osy.setModelMat(new Mat4Identity());
                    tetrahedron.setModelMat(new Mat4Identity());
                    starPrism.setModelMat(new Mat4Identity());

                }
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    maticeRotace = new Mat4RotZ(Math.toRadians(uhel));
//                    arrow.setModelMat(arrow.getModelMat().mul(maticeRotace));
                    cube.setModelMat(cube.getModelMat().mul(maticeRotace));
                    tetrahedron.setModelMat(tetrahedron.getModelMat().mul(maticeRotace));
                    starPrism.setModelMat(starPrism.getModelMat().mul(maticeRotace));
                }
                if (e.getKeyCode() == KeyEvent.VK_T) {
                    maticePosunu = new Mat4Transl(posun, 0, 0);
//                    arrow.setModelMat(arrow.getModelMat().mul(maticePosunu));
                    cube.setModelMat(cube.getModelMat().mul(maticePosunu));
                    tetrahedron.setModelMat(tetrahedron.getModelMat().mul(maticePosunu));
                    starPrism.setModelMat(starPrism.getModelMat().mul(maticePosunu));
                }

                // WASD - zahájení pohybu kamery (samotný pohyb řeší timer)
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
                // render pokud nebyl pohyb
                if (!movementKey) {
                    renderScene();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                // uvolnění klávesy - zrušit pohyb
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
        //renderer3D.render(arrow);
        renderer3D.render(cube);
        renderer3D.render(osy);
        renderer3D.render(tetrahedron);
        renderer3D.render(starPrism);
        printCameraDebug();

        panel.repaint();
    }

    private void startMovementTimer() {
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
