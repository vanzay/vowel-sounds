package org.astu.vowel_sounds.gui.components;

import java.awt.*;

/**
 * Draw spectrogram
 *
 * @author ivan
 */
public class SpectrogramPanel extends BasePanel {

    private static final Color[] BLUE_SHADES = new Color[256];  // optimization to avoid multiple color creation inside loop

    static {
        for (int i = 0; i < BLUE_SHADES.length; i++) {
            BLUE_SHADES[i] = new Color(0, 0, i);
        }
    }

    private final Color backgroundColor = BLUE_SHADES[30];

    @Override
    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void draw(double[][] spectrogram) {
        fillBackground();

        final double frameWidth = (double) dimension.width / spectrogram.length;
        final double frameHeight = (double) dimension.height / spectrogram[0].length;

        double minAmplitude = spectrogram[0][0];
        double maxAmplitude = spectrogram[0][0];
        for (double[] frames : spectrogram) {
            for (double amplitude : frames) {
                if (amplitude < minAmplitude) {
                    minAmplitude = amplitude;
                }
                if (amplitude > maxAmplitude) {
                    maxAmplitude = amplitude;
                }
            }
        }
        double colorCoef = 255. / (maxAmplitude - minAmplitude);

        int rows = spectrogram.length;
        int cols = spectrogram[0].length;
        Graphics g = image.getGraphics();
        for (int i = 0; i < rows; i++) {
            int x = (int) (i * frameWidth);
            for (int j = 0; j < cols; j++) {
                int color = (int) (colorCoef * (spectrogram[i][j] - minAmplitude));
                g.setColor(BLUE_SHADES[color]);
                int y = dimension.height - (int) (j * frameHeight);
                g.fillRect(x, y, (int) frameWidth + 1, (int) frameHeight + 1);
            }
        }

        repaint();
    }
}
