package model.objectdata.mesh;

import transforms.Point3D;

import java.awt.*;

public class Osy extends Mesh {

    private final double length;

    public Osy(double length) {
        this.length = length;
        // osa X
        vertexBuffer.add(new Point3D(-length, 0, 0)); // 0
        vertexBuffer.add(new Point3D(length, 0, 0)); // 1
        // osa Y
        vertexBuffer.add(new Point3D(0, -length, 0)); // 2
        vertexBuffer.add(new Point3D(0, length, 0)); // 3
        // osa Z
        vertexBuffer.add(new Point3D(0, 0, -length)); // 4
        vertexBuffer.add(new Point3D(0, 0, length)); // 5

        addIndices( 0, 1,  // osa X
                    2, 3,  // osa Y
                    4, 5); // osa Z
    }

    // výchozí délka
    public Osy() {
        this(2.0);
    }

    public int getLineColor(int lineIndex) {
        switch (lineIndex) {
            case 0:
                return Color.RED.getRGB();
            case 1:
                return Color.GREEN.getRGB();
            case 2:
                return Color.BLUE.getRGB();
            default:
                return Color.WHITE.getRGB();
        }
    }

    public int getLineCount() {
        return 3;
    }

    public int getAxisColor(int axisIndex) {
        return getLineColor(axisIndex);
    }

    public int getAxisCount() {
        return getLineCount();
    }

    public double getLength() {
        return length;
    }
}
