package controller;

import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Cube;
import model.objectdata.mesh.Mesh;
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

    private double posun = 0.5;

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
        // focus panelu kvuli klavesnici - v EDT
        panel.setFocusable(true);
        javax.swing.SwingUtilities.invokeLater(panel::requestFocusInWindow);
    }

    @Override
    public void initObjects() {
        camera = new Camera(new Vec3D(-7.0, -7.0, 5.0),
                Math.toRadians(40.0),
                Math.toRadians(-27.0),
                1.0,
                true);

        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        renderer3D = new Renderer3D(lineRasterizer, panel);

        arrow = new Arrow();
        cube = new Cube();
    }

    @Override
    public void initListeners(Panel panel) {

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // na klávesu C vymazat plátno
                if (e.getKeyCode() == KeyEvent.VK_C) {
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

                // WASD kamera press - nastavíme flagy, pohyb provádí timer
                if (e.getKeyCode() == KeyEvent.VK_W) moveForward = true;
                if (e.getKeyCode() == KeyEvent.VK_S) moveBack = true;
                if (e.getKeyCode() == KeyEvent.VK_A) moveLeft = true;
                if (e.getKeyCode() == KeyEvent.VK_D) moveRight = true;

                // nepovinné rychlé renderování (timer stejně pravidelně volá)
                renderScene();
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_W) moveForward = false;
                if (e.getKeyCode() == KeyEvent.VK_S) moveBack = false;
                if (e.getKeyCode() == KeyEvent.VK_A) moveLeft = false;
                if (e.getKeyCode() == KeyEvent.VK_D) moveRight = false;
            }
        });
    }

    private void startMovementTimer() {
        int delayMs = 16; // ~60 Hz
        movementTimer = new Timer(delayMs, e -> {
            updateMovement(delayMs / 1000.0);
            renderScene();
        });
        movementTimer.start();
    }

    private void updateMovement(double dt) {
        double speed = posun; // jednotky za sekundu
        Camera cam = camera;

        if (moveForward) cam = cam.forward(speed * dt);
        if (moveBack) cam = cam.backward(speed * dt);
        if (moveLeft) cam = cam.left(speed * dt);
        if (moveRight) cam = cam.right(speed * dt);

        // pokud se kamera posunula, uložíme ji a vypíšeme debug info
        if (cam != camera) {
            camera = cam;
            System.out.println("Camera pos: " + camera.getPosition() + "  viewVec: " + camera.getViewVector());
        }
    }

    private void renderScene() {
        panel.clear();

        // Nepoužívat camera.getViewMatrix() (knihovní Camera je neměněná a obsahuje chybné centrum).
        // Vypočítáme správnou view matici zde a pošleme ji přímo do rendereru.
        Vec3D viewVec = camera.getViewVector();
        double az = camera.getAzimuth();
        double zen = camera.getZenith();
        // up vector stejný výpočet jako v Camera konstruktoru
        Vec3D up = new Vec3D(
                Math.cos(az) * Math.cos(zen + Math.PI / 2),
                Math.sin(az) * Math.cos(zen + Math.PI / 2),
                Math.sin(zen + Math.PI / 2)
        );

        Vec3D eye;
        Vec3D center;
        if (camera.getFirstPerson()) {
            // oko = pozice pozorovatele, střed = oko + viewVec * radius
            eye = camera.getPosition();
            center = eye.add(viewVec.mul(camera.getRadius()));
        } else {
            // 3rd person: oko je pozice posunutá od pozorovatele, střed = pozorovatel
            eye = camera.getPosition().add(viewVec.mul(-camera.getRadius()));
            center = camera.getPosition();
        }

        Mat4 viewMat = new Mat4ViewRH(eye, center, up);
        renderer3D.setViewMatrix(viewMat);

        // projection zůstane řízena rendererem (setDefaultProjection)
        renderer3D.render(arrow);
        renderer3D.render(cube);

        panel.repaint();
    }


    private void hardClear() {
        panel.clear();

        // TODO
    }

}
