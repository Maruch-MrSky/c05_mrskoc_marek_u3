package model.objectdata;

import transforms.Point2D;

import java.awt.*;

public class Line {
    private final Point2D start;
    private final Point2D end;
    private final int color;

    public Line(Point2D start, Point2D end) {
        this.start = start;
        this.end = end;
        this.color = Color.WHITE.getRGB();
    }

    public Line(Point2D start, Point2D end, int color) {
        this.start = start;
        this.end = end;
        this.color = color;
    }

    public Line(int x1, int y1, int x2, int y2) {
        this.start = new Point2D(x1, y1);
        this.end = new Point2D(x2, y2);
        this.color = Color.WHITE.getRGB();
    }

    public Line(int x1, int y1, int x2, int y2, int color) {
        this.start = new Point2D(x1, y1);
        this.end = new Point2D(x2, y2);
        this.color = color;
    }

    public Point2D getStart() {
        return start;
    }

    public Point2D getEnd() {
        return end;
    }

    public int getColor() {
        return color;
    }


    /**
     *
     * @return true, pokud je usecka vodorovna
     */
    public boolean isHorizontal() {
        // TODO
        return true;
    }

    /**
     * Prohodit podle y1 a y2
     */
    public void orientate() {
        //TODO
    }

    /**
     * Zjisti zda existuje prusecnik scanline s hranou
     * @param y souradnice scanline
     * @return true pokud existuje, jinak false
     */
    public boolean intersectionExists(int y) {
        // TODO
        return true;
    }

    /**
     * Vypocita a vrati x-ovou soradniciprusecniku se scanline
     * @param y souradnice scanline
     * @return souradnice x
     */
    public int getIntersection(int y) {
        // TODO
        return 0;
    }




}
