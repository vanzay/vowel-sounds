package org.astu.audio;

import org.astu.fft.FFT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/**
 *
 * @author ivan
 */
public class AudioUtils {

    private static final Logger log = LoggerFactory.getLogger(AudioUtils.class);

    public static double[] loadAudio(File file) throws UnsupportedAudioFileException, AudioException, IOException {
        AudioReader audioReader = new AudioReader(file);
        return audioReader.load();
    }

    public static double[][] getSpectrogram(double[] audioData, FFT fft) {
        int frameSize = fft.getSize();
        double[][] spectrogram = new double[audioData.length / frameSize][];
        for (int i = 0; i < spectrogram.length; i++) {
            int from = i * frameSize;
            int to = from + frameSize;
            spectrogram[i] = fft.process(Arrays.copyOfRange(audioData, from, to));
        }
        return spectrogram;
    }

    public static double[][] convertPowerToDb(double[][] spectrogram) {
        int rows = spectrogram.length;
        int cols = spectrogram[0].length;
        double[][] spectrogramDb = new double[rows][cols];

        final double minPower = 1e-10;  // a small threshold to avoid log(0)

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                double power = spectrogram[i][j];

                if (power < minPower) {
                    power = minPower;
                }

                spectrogramDb[i][j] = 10.0 * Math.log10(power);
            }
        }

        return spectrogramDb;
    }

    /**
     * Safely close closeable objects (like io streams e.t.c.)
     *
     * @param obj the object to close
     */
    public static void safeClose(Closeable obj) {
        if (obj != null) {
            try {
                obj.close();
            } catch (IOException ex) {
                log.error("Error closing stream", ex);
            }
        }
    }
}
