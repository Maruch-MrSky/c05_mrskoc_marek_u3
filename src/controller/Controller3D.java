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

    private double uhel = 45.d;
    private double posun = 0.1;

    Mat4 maticePosunu, maticeRotace;

    public Controller3D(Panel panel) {
        this.panel = panel;

        initObjects();
        initListeners(panel);
        renderScene();
    }

    @Override
    public void initObjects() {
        camera = new Camera();

        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        renderer3D = new Renderer3D(lineRasterizer, panel);

        triangle = new Triangle();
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
                }
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    maticeRotace = new Mat4RotZ(Math.toRadians(uhel));
                    arrow.setModelMat(arrow.getModelMat().mul(maticeRotace));
                }
                if (e.getKeyCode() == KeyEvent.VK_T) {
                    maticePosunu = new Mat4Transl(posun, 0, 0);
                    arrow.setModelMat(arrow.getModelMat().mul(maticePosunu));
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

        renderer3D.render(triangle);
        renderer3D.render(arrow);
        renderer3D.render(cube);

        panel.repaint();
    }


    private void hardClear() {
        panel.clear();

        // TODO
    }

}
