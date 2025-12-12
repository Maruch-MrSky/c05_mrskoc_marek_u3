package model.objectdata.mesh;

import model.objectdata.Line;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.awt.Color;

public abstract class Mesh {

    // Prezentace F -> Slide 6
    // seznam vertexu
    List<Point3D> vertexBuffer = new ArrayList<>();
    // seznam hran
    List<Integer> indexBuffer = new ArrayList<>();
    List<Color> colors = new ArrayList<>();
    boolean isSelected = false;
    Mat4 modelMat = new Mat4Identity();

    protected void addIndices(Integer... indices) {
        indexBuffer.addAll(Arrays.asList(indices));
    }

    public List<Point3D> getVB() {
        return vertexBuffer;
    }

    public List<Integer> getIB() {
        return indexBuffer;
    }

    public Mat4 getModelMat() {
        return modelMat;
    }

    public void setModelMat(Mat4 modelMat) {
        this.modelMat = modelMat;
    }

    public int getLineColor(int lineIndex) {
        return Color.WHITE.getRGB();
    }

    public int getLineCount() {
        return indexBuffer.size() / 2;
    }
}
