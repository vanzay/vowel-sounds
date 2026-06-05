package org.astu.vowel_sounds;

import org.astu.neural.NeuralNet;

import java.util.ArrayList;
import java.util.List;

import static org.astu.vowel_sounds.Config.NN_LABELS;

/**
 *
 * @author ivan
 */
public class AI {

    private static final int MIN_FREQ = 20;
    private static final int MIN_FREQ_INDEX = getFreqIndex(MIN_FREQ);
    private static final int MAX_FREQ = 6000;
    private static final int MAX_FREQ_INDEX = getFreqIndex(MAX_FREQ);

    public static final int HUMAN_VOICE_DATA_SIZE = MAX_FREQ_INDEX - MIN_FREQ_INDEX;

    /**
     * Converts frequency to index in array of frequencies
     *
     * @param freq source frequency
     * @return frequency index
     */
    private static int getFreqIndex(int freq) {
        if (freq < MIN_FREQ) {
            freq = MIN_FREQ;
        }
        if (freq > MAX_FREQ) {
            freq = MAX_FREQ;
        }
        return freq * Config.FFT_256.getSize() / Config.SAMPLE_RATE;
    }

    public static double[] getHumanVoiceData(double[] frameData) {
        double[] buffer = new double[HUMAN_VOICE_DATA_SIZE];
        System.arraycopy(frameData, MIN_FREQ_INDEX, buffer, 0, buffer.length);
        return buffer;
    }

    public static List<Integer> process(double[][] spectrogram, NeuralNet net) {
        List<Integer> labels = segmentation(spectrogram);
        applyMedianFilter(labels, 3);

        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i) == 1) {
                double[] data = getHumanVoiceData(spectrogram[i]);
                int value = net.recognize(data);
                labels.set(i, value);
            } else {
                labels.set(i, -1);
            }
        }

        return labels;
    }

    private static List<Integer> segmentation(double[][] spectrogram) {
        int fromFreqIndex = getFreqIndex(200);
        int toFreqIndex = getFreqIndex(1100);

        List<Integer> flags = new ArrayList<>(spectrogram.length);

        for (double[] frame : spectrogram) {
            double vowel = 0;
            for (int i = fromFreqIndex; i < toFreqIndex; i++) {
                vowel += frame[i];
            }
            //vowel /= toFreqIndex-fromFreqIndex;

            double noise = 0;
            for (int i = toFreqIndex; i < MAX_FREQ_INDEX; i++) {
                noise += frame[i];
            }
            //noise /= toFreqIndex-fromFreqIndex;

            if ((vowel > 0.01) && (noise < 0.04)) {
                flags.add(1);
            } else {
                flags.add(0);
            }
        }
        return flags;
    }

    private static void applyMedianFilter(List<Integer> flags, int window) {
        int median;
        for (int i = window; i < flags.size() - window; i++) {
            median = 0;
            for (int j = i - window; j <= i + window; j++) {
                median += flags.get(j);
            }
            flags.set(i, median > window ? 1 : 0);
        }
    }

    public static List<List<String>> splitToSegments(List<Integer> labels) {
        List<List<String>> segments = new ArrayList<>();
        boolean consonant = true;
        for (int value : labels) {
            if (value >= 0) {
                if (consonant) {
                    List<String> segment = new ArrayList<>();
                    segments.add(segment);
                    consonant = false;
                }
                segments.getLast().add(NN_LABELS[value]);
            } else {
                consonant = true;
            }
        }
        return segments;
    }
}
