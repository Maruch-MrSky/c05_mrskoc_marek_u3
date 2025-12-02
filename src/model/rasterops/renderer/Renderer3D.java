package model.rasterops.renderer;

import model.objectdata.Line;
import model.objectdata.mesh.Arrow;
import model.objectdata.mesh.Mesh;
import model.objectdata.mesh.Triangle;
import model.rasterops.rasterizer.LineRasterizer;
import transforms.Point3D;
import transforms.Vec3D;
import view.Panel;

import java.awt.*;


public class Renderer3D {

    private LineRasterizer liner;
    private Panel panel;

    public Renderer3D(LineRasterizer liner, Panel panel) {
        this.liner = liner;
        this.panel = panel;
    }

    public void render(Mesh mesh) {
        for (int i = 0; i < mesh.getIB().size(); i += 2) {
            int index1 = mesh.getIB().get(i);
            int index2 = mesh.getIB().get(i + 1);

            Point3D a = mesh.getVB().get(index1);
            Point3D b = mesh.getVB().get(index2);

            if (mesh instanceof Triangle) { // pro DC objekty

                Line line = new Line(
                        (int) Math.round(a.getX()),
                        (int) Math.round(a.getY()),
                        (int) Math.round(b.getX()),
                        (int) Math.round(b.getY())
                );

                liner.setColor(Color.RED);
                liner.rasterize(line);
            } else { // pro všechny objekty v NDC

                a = a.mul(mesh.getModelMat());
                b = b.mul(mesh.getModelMat());

                test(a, b);
                // 4. krok pipeline: ořezání
                // Prezentace F -> Slide 88
                if(isInView(a, b)) {

                    // 5. krok pipeline: dehomogenizace
                    // prezentace F -> Slide 94

                    Vec3D aToWindow = transformToWindow(new Vec3D(a));
                    Vec3D bToWindow = transformToWindow(new Vec3D(b));

                    Line line = new Line(
                            (int) Math.round(aToWindow.getX()),
                            (int) Math.round(aToWindow.getY()),
                            (int) Math.round(bToWindow.getX()),
                            (int) Math.round(bToWindow.getY())
                    );
                    liner.setColor(Color.WHITE);
                    liner.rasterize(line);
                }
            }

        }
    }

    private Vec3D transformToWindow(Vec3D p) {
        if (panel == null) {
            return p;
        }
        double w = panel.getWidth();
        double h = panel.getHeight();

        double x = (p.getX() + 1.0) / 2.0 * w;
        double y = (1.0 - p.getY()) / 2.0 * h; // flip Y
        double z = p.getZ();

        return new Vec3D(x, y, z);
    }

    private boolean isInView(Point3D a, Point3D b) {
        // TODO Prezentace F -> Slide 88
        // Cohen-Sutherland style: pokud oba body jsou mimo stejnou stranu frustumu, reject
        final int LEFT = 1;   // x < -w
        final int RIGHT = 2;  // x > w
        final int BOTTOM = 4; // y < -w
        final int TOP = 8;    // y > w
        final int NEAR = 16;  // z < 0
        final int FAR = 32;   // z > w

        int outA = computeOutcode(a, LEFT, RIGHT, BOTTOM, TOP, NEAR, FAR);
        int outB = computeOutcode(b, LEFT, RIGHT, BOTTOM, TOP, NEAR, FAR);

        // pokud mají společný bit, oba jsou mimo stejnou stranu -> mimo
        return (outA & outB) == 0;
    }

    private int computeOutcode(Point3D p, int LEFT, int RIGHT, int BOTTOM, int TOP, int NEAR, int FAR) {
        int code = 0;
        if (p.getX() < -p.getW()) code |= LEFT;
        if (p.getX() > p.getW())  code |= RIGHT;
        if (p.getY() < -p.getW()) code |= BOTTOM;
        if (p.getY() > p.getW())  code |= TOP;
        if (p.getZ() < 0)         code |= NEAR;
        if (p.getZ() > p.getW())  code |= FAR;
        return code;
    }

    private void test(Point3D a, Point3D b) {
        boolean tooLeft = (a.getX() < -a.getW());
        boolean tooRight = (a.getX() > a.getW());
        boolean tooUp = (a.getY() > a.getW());
        boolean tooDown = (a.getY() < -a.getW());
        boolean tooBehind = (a.getZ() < 0);
        boolean tooFar = (a.getZ() > a.getW());

        System.out.println("--- FOR POINT A ---");
        System.out.println("Too left? " + tooLeft + ". A.x is: " + a.getX() + ", should be >= -A.w: " + (-a.getW()));
        System.out.println("Too right? " + tooRight + ". A.x is: " + a.getX() + ", should be <= A.w: " + a.getW());
        System.out.println("Too down? " + tooDown + ". A.y is: " + a.getY() + ", should be >= A.w: " + -a.getW());
        System.out.println("Too up? " + tooUp + ". A.y is: " + a.getY() + ", should be <= A.w: " + a.getW());
        System.out.println("Too behind? " + tooBehind + ". A.z is: " + a.getZ() + ", should be >= 0");
        System.out.println("Too far? " + tooFar + ". A.z is: " + a.getZ() + ", should be <= A.w: " + a.getW());

        tooLeft = (b.getX() < -b.getW());
        tooRight = (b.getX() > b.getW());
        tooUp = (b.getY() > b.getW());
        tooDown = (b.getY() < -b.getW());
        tooBehind = (b.getZ() > b.getW());
        tooFar = (b.getZ() < 0);

        System.out.println("--- FOR POINT B ---");
        System.out.println("Too left? " + tooLeft + ". B.x is: " + b.getX() + ", should be >= -A.w: " + (-b.getW()));
        System.out.println("Too right? " + tooRight + ". B.x is: " + b.getX() + ", should be <= A.w: " + b.getW());
        System.out.println("Too down? " + tooDown + ". B.y is: " + b.getY() + ", should be >= A.w: " + (-b.getW()));
        System.out.println("Too up? " + tooUp + ". B.y is: " + b.getY() + ", should be <= A.w: " + b.getW());
        System.out.println("Too behind? " + tooBehind + ". B.z is: " + b.getZ() + ", should be >= 0");
        System.out.println("Too far? " + tooFar + ". B.z is: " + b.getZ() + ", should be <= A.w: " + b.getW());

        System.out.println("=====================");
    }

}
