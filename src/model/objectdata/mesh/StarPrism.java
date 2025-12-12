package model.objectdata.mesh;

import transforms.Point3D;

public class StarPrism extends Mesh {
    private final Point3D mid = new Point3D(-0.3, -0.3, 0.0);
    private final double hight = 0.3;

    public StarPrism() {
        this(0.25, 0.3);
    }

    public StarPrism(double outerR, double height) {
        int points = 5;
        double startAngle = -Math.PI / 2.0;

        // spodní podstava
        for (int i = 0; i < points; i++) {
            double angle = startAngle + i * 2.0 * Math.PI / points; // krok 72°
            double x = mid.getX() + outerR * Math.cos(angle);
            double y = mid.getY() + outerR * Math.sin(angle);
            double z = mid.getZ() - height;
            vertexBuffer.add(new Point3D(x, y, z));
        }

        // horní podstava
        for (int i = 0; i < points; i++) {
            double angle = startAngle + i * 2.0 * Math.PI / points;
            double x = mid.getX() + outerR * Math.cos(angle);
            double y = mid.getY() + outerR * Math.sin(angle);
            double z = mid.getZ() + height;
            vertexBuffer.add(new Point3D(x, y, z));
        }

        // spodní podstava
        addIndices(
                0, 2,
                2, 4,
                4, 1,
                1, 3,
                3, 0
        );

        // horní podstava
        addIndices(
                5, 7,
                7, 9,
                9, 6,
                6, 8,
                8, 5
        );

        // svislé hrany
        addIndices(
                0, 5,
                1, 6,
                2, 7,
                3, 8,
                4, 9
        );
    }
}
