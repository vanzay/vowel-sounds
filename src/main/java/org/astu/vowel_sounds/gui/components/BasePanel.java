package org.astu.vowel_sounds.gui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;

/**
 * Base panel functionality
 *
 * @author ivan
 */
public abstract class BasePanel extends JPanel {

    protected Image image;
    protected Dimension dimension;

    public BasePanel() {
        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {
                dimension = getSize();
                image = new BufferedImage(dimension.width, dimension.height, BufferedImage.TYPE_INT_ARGB);
                sizeChanged();
                clear();
            }
        });
    }

    public void sizeChanged() {
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderImage(g);
    }

    private void renderImage(Graphics g) {
        g.drawImage(image, 0, 0, null);
    }

    public abstract Color getBackgroundColor();

    public void clear() {
        fillBackground();
        repaint();
    }

    protected void fillBackground() {
        Graphics g = image.getGraphics();
        g.setColor(getBackgroundColor());
        g.fillRect(0, 0, dimension.width, dimension.height);
    }
}
