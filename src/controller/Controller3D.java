package controller;

import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Controller3D implements Controller {

    private final Panel panel;

    public Controller3D(Panel panel) {
        this.panel = panel;
    }

    @Override
    public void initObjects() {

    }

    @Override
    public void initListeners(Panel panel) {

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // na klávesu C vymazat plátno
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    //TODO
                }
            }
        });

    }

    private void renderScene() {
        panel.clear();

        panel.repaint();
    }


    private void hardClear() {
        panel.clear();

        // TODO
    }

}
