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

                // WASD kamera
                double az = camera.getAzimuth();
                if (e.getKeyCode() == KeyEvent.VK_W) {
                    Vec3D dir = new Vec3D(Math.cos(az), Math.sin(az), 0).mul(0.01);
                    camera = camera.move(dir);
                }
                if (e.getKeyCode() == KeyEvent.VK_S) {
                    Vec3D dir = new Vec3D(Math.cos(az), Math.sin(az), 0).mul(-0.01);
                    camera = camera.move(dir);
                }
                if (e.getKeyCode() == KeyEvent.VK_A) {
                    Vec3D dir = new Vec3D(Math.cos(az - Math.PI / 2), Math.sin(az - Math.PI / 2), 0).mul(0.01);
                    camera = camera.move(dir);
                }
                if (e.getKeyCode() == KeyEvent.VK_D) {
                    Vec3D dir = new Vec3D(Math.cos(az - Math.PI / 2), Math.sin(az - Math.PI / 2), 0).mul(-0.01);
                    camera = camera.move(dir);
                }
                renderScene();
            }
        });
    }

    private void renderScene() {
        panel.clear();

        try {
            Method mCam = renderer3D.getClass().getMethod("setCamera", Camera.class);
            mCam.invoke(renderer3D, camera);
        } catch (NoSuchMethodException ex) {
            try {
                Method mView = renderer3D.getClass().getMethod("setViewMatrix", Mat4.class);
                mView.invoke(renderer3D, camera.getViewMatrix());
            } catch (Exception ignored) {
                // pokud žádný setter není, pokračujeme bez nastavení (může být potřeba upravit Renderer3D)
            }
        } catch (Exception ignored) {
            // ignore invocation errors
        }

//        renderer3D.render(triangle);
        renderer3D.render(arrow);
        renderer3D.render(cube);

        panel.repaint();
    }


    private void hardClear() {
        panel.clear();

        // TODO
    }

}
