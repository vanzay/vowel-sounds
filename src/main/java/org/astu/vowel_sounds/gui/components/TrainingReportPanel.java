package org.astu.vowel_sounds.gui.components;

import org.astu.neural.TrainingReport;

import java.awt.*;

/**
 * Draw training report
 *
 * @author ivan
 */
public class TrainingReportPanel extends BasePanel {

    @Override
    public Color getBackgroundColor() {
        return Color.lightGray;
    }

    @Override
    public void clear() {
        fillBackground();
        drawGrid();
        repaint();
    }

    private void drawGrid() {
        Graphics g = image.getGraphics();
        g.setColor(Color.gray);
        int stepX = dimension.width / 10;
        for (int x = 0; x < dimension.width; x += stepX) {
            g.drawLine(x, 0, x, dimension.height);
        }
        int stepY = dimension.height / 10;
        for (int y = dimension.height; y > 0; y -= stepY) {
            g.drawLine(0, y, dimension.width, y);
        }
    }

    public void draw(TrainingReport report) {
        fillBackground();
        drawGrid();

        // plot
        Double[] errors = report.getErrors();
        double scale = dimension.height / errors[0];
        int prevX = 0;
        int prevY = dimension.height - (int) (errors[0] * scale);

        Graphics g = image.getGraphics();
        g.setColor(Color.red);
        for (int i = 0; i < errors.length - 1; i++) {
            int x = i * dimension.width / errors.length;
            int y = dimension.height - (int) (errors[i] * scale);
            g.drawLine(prevX, prevY, x, y);
            prevX = x;
            prevY = y;
        }
        g.drawLine(prevX, prevY, dimension.width, prevY);

        drawLegend(errors[0], errors[errors.length - 1], errors.length, report.getTime());

        repaint();
    }

    private void drawLegend(double firstError, double lastError, int iterations, long trainingTime) {
        String[] messages = new String[]{
                "Начальный(E): " + String.format("%.5f", firstError),
                "Последний(E): " + String.format("%.5f", lastError),
                "Итерации: " + iterations,
                "Время: " + formatTime(trainingTime)
        };

        Graphics g = image.getGraphics();
        FontMetrics fontMetrics = g.getFontMetrics();
        int legendWidth = getMaxWidth(fontMetrics, messages);
        int legendLeft = dimension.width - legendWidth - 10;

        // legend border
        g.setColor(Color.darkGray);
        g.fillRect(legendLeft, 0, legendWidth + 9, 80);
        g.setColor(Color.black);
        g.drawRect(legendLeft, 0, legendWidth + 9, 80);

        // legend info
        g.setColor(Color.orange);
        for (int i = 0; i < messages.length; i++) {
            g.drawString(messages[i], legendLeft + 5, 15 + 20 * i);
        }
    }

    private static int getMaxWidth(FontMetrics fontMetrics, String... messages) {
        int maxWidth = fontMetrics.stringWidth(messages[0]);
        for (String message : messages) {
            int width = fontMetrics.stringWidth(message);
            if (fontMetrics.stringWidth(message) > maxWidth) {
                maxWidth = width;
            }
        }
        return maxWidth;
    }

    private static String formatTime(long time) {
        long msec = time % 1000;
        time /= 1000;
        long sec = time % 60;
        time /= 60;
        long min = time % 60;
        time /= 60;
        long hour = time % 60;
        return hour + ":" + min + ":" + sec + "." + msec;
    }
}
