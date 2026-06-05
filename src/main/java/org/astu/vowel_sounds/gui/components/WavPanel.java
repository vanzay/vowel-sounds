package org.astu.vowel_sounds.gui.components;

import java.awt.*;
import java.util.List;

/**
 * Draw audio wave
 *
 * @author ivan
 */
public class WavPanel extends BasePanel {

    private final HorizontalSelection selection = new HorizontalSelection();

    public WavPanel() {
        selection.setSelectionChangeListener((from, to) -> {
            drawSelection(from, to);
            repaint();
        });
        addMouseListener(selection);
        addMouseMotionListener(selection);
    }

    @Override
    public void sizeChanged() {
        selection.setLimit(dimension.width);
    }

    /**
     * Returns selection start in percent
     *
     * @return selection start in percent
     */
    public int getSelectionStart() {
        return selection.isEmpty() ? 0 : (int) ((double) selection.getStart() / dimension.width * 100);
    }

    /**
     * Returns selection end in percent
     *
     * @return selection end in percent
     */
    public int getSelectionEnd() {
        return selection.isEmpty() ? 100 : (int) ((double) selection.getEnd() / dimension.width * 100);
    }

    public Color getBackgroundColor() {
        return Color.BLACK;
    }

    private void drawSelection(int from, int to) {
        Graphics g = image.getGraphics();
        g.setColor(Color.DARK_GRAY);
        g.setXORMode(Color.BLACK);
        g.fillRect(from, 0, to - from, dimension.height);
    }

    public void clearSelection() {
        if (selection.isEmpty()) {
            return;
        }
        drawSelection(selection.getStart(), selection.getEnd());
        selection.reset(0);
    }

    public void draw(double[] data, List<Integer> labels) {
        fillBackground();

        final double scaleX = (double) dimension.width / data.length;
        final double scaleY = dimension.height / 2.;
        final int frameLength = labels.isEmpty() ? 0 : data.length / labels.size();

        int prevX = 0;
        int prevY = dimension.height / 2;

        Graphics g = image.getGraphics();
        g.setColor(Color.green);
        for (int x = 0; x < data.length; x++) {
            if (frameLength > 0 && x % frameLength == 0) {
                int label = labels.get(Math.min(x / frameLength, labels.size() - 1));
                g.setColor(label >= 0 ? Color.red : Color.green);
            }
            int newX = (int) (x * scaleX);
            int newY = (int) (scaleY * (1. - data[x]));
            g.drawLine(prevX, prevY, newX, newY);
            prevX = newX;
            prevY = newY;
        }

        repaint();
    }
}
