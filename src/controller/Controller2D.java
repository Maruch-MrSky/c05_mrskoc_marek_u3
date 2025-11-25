package controller;

import model.rasterops.rasterizer.LineRasterizer;
import model.rasterops.rasterizer.LineRasterizerGraphics;
import transforms.Point2D;
import view.Panel;

public class Controller2D implements Controller {

    private final Panel panel;

    public Controller2D(Panel panel) {
        this.panel = panel;

        initObjects();
        initListeners(panel);
    }

    @Override
    public void initObjects() {
        panel.clear();

        LineRasterizer liner = new LineRasterizerGraphics(panel.getRaster());

        panel.repaint();
    }

    @Override
    public void initListeners(Panel panel) {
    }
}
