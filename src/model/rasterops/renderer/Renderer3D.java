// java
package model.rasterops.renderer;

import model.objectdata.Line;
import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Mesh;
import model.objectdata.mesh.Osy;
import model.objectdata.mesh.Triangle;
import model.rasterops.rasterizer.LineRasterizer;
import transforms.*;
import view.Panel;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class Renderer3D {

    private LineRasterizer liner;
    private Panel panel;

    private Mat4 view = new Mat4Identity();
    private Mat4 proj = new Mat4Identity();

    public Renderer3D(LineRasterizer liner, Panel panel) {
        this.liner = liner;
        this.panel = panel;
        if (panel != null) {
            setDefaultProjection();
            panel.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    setDefaultProjection();
                }
            });
        }
    }

    private void setDefaultProjection() {
        double aspect = panel.getWidth() > 0 && panel.getHeight() > 0
                ? panel.getWidth() / (double) panel.getHeight() : 1.0;
        this.proj = new Mat4PerspRH(Math.toRadians(80.0), aspect, 0.1, 1000.0);
    }

    public void setCamera(Camera cam) {
        this.view = cam.getViewMatrix();
        if (panel != null) setDefaultProjection();
    }

    public void setViewMatrix(Mat4 view) {
        this.view = view != null ? view : new Mat4Identity();
    }

    public void setProjection(Mat4 proj) {
        this.proj = proj != null ? proj : new Mat4Identity();
    }

    public void render(Mesh mesh) {
        Mat4 mvp;
        if (mesh instanceof Osy) {
            mvp = new Mat4Identity().mul(view).mul(proj);
        } else {
            mvp = mesh.getModelMat().mul(view).mul(proj);
        }

        for (int i = 0; i < mesh.getIB().size(); i += 2) {
            int index1 = mesh.getIB().get(i);
            int index2 = mesh.getIB().get(i + 1);

            Point3D a = mesh.getVB().get(index1);
            Point3D b = mesh.getVB().get(index2);

            if (mesh instanceof Triangle) {
                Line line = new Line(
                        (int) Math.round(a.getX()),
                        (int) Math.round(a.getY()),
                        (int) Math.round(b.getX()),
                        (int) Math.round(b.getY())
                );

                liner.setColor(Color.RED);
                liner.rasterize(line);
            } else {
                a = a.mul(mvp);
                b = b.mul(mvp);

                if (isInView(a, b)) {
                    Vec3D aToWindow = transformToWindow(a);
                    Vec3D bToWindow = transformToWindow(b);

                    int x1 = (int) Math.round(aToWindow.getX());
                    int y1 = (int) Math.round(aToWindow.getY());
                    int x2 = (int) Math.round(bToWindow.getX());
                    int y2 = (int) Math.round(bToWindow.getY());

                    int lineIndex = i / 2;
                    int color = mesh.getLineColor(lineIndex);

                    Line line = new Line(x1, y1, x2, y2, color);
                    liner.setColor(new Color(color));
                    liner.rasterize(line);
                }
            }
        }
    }

    private Vec3D transformToWindow(Point3D p) {
        // Dehomogenizace
        double W = p.getW();
        if (Math.abs(W) > 1e-6) { // Ošetření dělení nulou
            double x = p.getX() / W;
            double y = p.getY() / W;
            double z = p.getZ() / W;

            // Viewport transformace
            double xWindow = (x + 1.0) * panel.getWidth() / 2.0;
            double yWindow = (1.0 - y) * panel.getHeight() / 2.0;
            return new Vec3D(xWindow, yWindow, z);
        } else return new Vec3D();
    }

    private boolean isInView(Point3D a, Point3D b) {
        return isPointInView(a) && isPointInView(b);
    }

    private boolean isPointInView(Point3D p) {
        double W = p.getW();
        if (Math.abs(W) > 1e-6) {
            double x = p.getX() / W;
            double y = p.getY() / W;
            double z = p.getZ() / W;

            return (x >= -1.0 && x <= 1.0) &&
                    (y >= -1.0 && y <= 1.0) &&
                    (z >= 0.0 && z <= 1.0);
        } else return false;

        // Normalizované souřadnice

    }
}
