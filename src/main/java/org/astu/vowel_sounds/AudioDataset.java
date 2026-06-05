package org.astu.vowel_sounds;

import org.astu.audio.AudioException;
import org.astu.audio.AudioUtils;
import org.astu.dataset.Dataset;
import org.astu.dataset.UnsupportedDatasetFileException;
import org.astu.fft.FFT;

import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.astu.vowel_sounds.AI.getHumanVoiceData;

/**
 * Dataset with audio data
 *
 * @author ivan
 */
public class AudioDataset extends Dataset {

    private static final int EMPTY_FRAMES_NUMBER = 5;

    private FFT fft;

    public AudioDataset() {
        super();
    }

    public AudioDataset(FFT fft) {
        super();
        this.fft = fft;
    }

    public List<double[]> handleFile(File file) throws UnsupportedDatasetFileException, IOException {
        double[] audioData;
        try {
            audioData = AudioUtils.loadAudio(file);
        } catch (UnsupportedAudioFileException | AudioException e) {
            throw new UnsupportedDatasetFileException(e);
        }

        // assuming that first frames are empty
        if (audioData.length / fft.getSize() <= EMPTY_FRAMES_NUMBER) {
            return null;
        }

        double[][] spectrogram = AudioUtils.getSpectrogram(audioData, fft);

        double emptyFrameThreshold = getEmptyFrameThreshold(spectrogram);

        List<double[]> dataList = new ArrayList<>();
        for (int i = EMPTY_FRAMES_NUMBER; i < spectrogram.length - 1; i++) {
            double sum = Arrays.stream(spectrogram[i]).sum();
            if (sum < emptyFrameThreshold) {
                continue;
            }

            double[] data = getHumanVoiceData(spectrogram[i]);
            dataList.add(data);
        }
        return dataList;
    }

    private static double getEmptyFrameThreshold(double[][] spectrogram) {
        double threshold = 0;
        for (int i = 0; i < EMPTY_FRAMES_NUMBER; i++) {
            double sum = Arrays.stream(spectrogram[i]).sum();
            if (sum > threshold) {
                threshold = sum;
            }
        }
        return threshold;
    }
}
