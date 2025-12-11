package model.objectdata.mesh;

import transforms.Point3D;

/**
 *
 * @author KŠ
 * 18.11.2025 15:57
 */


public class Cube extends Mesh {
    // TODO
    private final Point3D mid = new Point3D(0.1, 0.3, 0.0);

    public Cube() {
        double r = 0.1; // polovina délky hrany kostky
        // spodní čtverec
        Point3D pA = new Point3D(mid.getX()+r,mid.getY()-r,mid.getZ()-r);
        Point3D pB = new Point3D(mid.getX()+r,mid.getY()+r,mid.getZ()-r);
        Point3D pC = new Point3D(mid.getX()-r,mid.getY()+r,mid.getZ()-r);
        Point3D pD = new Point3D(mid.getX()-r,mid.getY()-r,mid.getZ()-r);
        // horní čtverec
        Point3D pE = new Point3D(mid.getX()+r,mid.getY()-r,mid.getZ()+r);
        Point3D pF = new Point3D(mid.getX()+r,mid.getY()+r,mid.getZ()+r);
        Point3D pG = new Point3D(mid.getX()-r,mid.getY()+r,mid.getZ()+r);
        Point3D pH = new Point3D(mid.getX()-r,mid.getY()-r,mid.getZ()+r);


        vertexBuffer.add(pA); // 0
        vertexBuffer.add(pB); // 1
        vertexBuffer.add(pC); // 2
        vertexBuffer.add(pD); // 3
        vertexBuffer.add(pE); // 4
        vertexBuffer.add(pF); // 5
        vertexBuffer.add(pG); // 6
        vertexBuffer.add(pH); // 7

        addIndices(0, 1,  // AB
                   1, 2,  // BC
                   2, 3,  // CD
                   3, 0,  // DA

                   0, 4,  // AE
                   1, 5,  // BF
                   2, 6,  // CG
                   3, 7,  // DH

                   4, 5,  // EF
                   5, 6,  // FG
                   6, 7,  // GH
                   7, 4); // HE
    }
}
