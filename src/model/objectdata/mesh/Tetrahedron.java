package model.objectdata.mesh;

import transforms.Point3D;

public class Tetrahedron extends Mesh {
    private final Point3D mid = new Point3D(-0.3, 0.3, 0.0);

    public Tetrahedron() {
        double r = 0.15; // vzdálenost vrcholu od středu tetraedru
        double h = r * Math.sqrt(3) / 2.0; // pomocná pro rovnostranný trojúhelník

        // spodnítrojúhelník
        Point3D pA = new Point3D(mid.getX(), mid.getY() - r, mid.getZ() - r);
        Point3D pB = new Point3D(mid.getX() + h, mid.getY() + r / 2.0, mid.getZ() - r);
        Point3D pC = new Point3D(mid.getX() - h, mid.getY() + r / 2.0, mid.getZ() - r);
        // vrchol tetraedru
        Point3D pD = new Point3D(mid.getX(), mid.getY(), mid.getZ() + r);

        vertexBuffer.add(pA); // 0
        vertexBuffer.add(pB); // 1
        vertexBuffer.add(pC); // 2
        vertexBuffer.add(pD); // 3

        addIndices(
                0, 1,  // AB
                1, 2,  // BC
                2, 0,  // CA
                0, 3,  // AD
                1, 3,  // BD
                2, 3); // CD
    }
}