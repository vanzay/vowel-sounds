package org.astu.vowel_sounds;

import org.astu.fft.FFT;
import org.astu.fft.SmoothWindow;
import org.astu.neural.BackPropagationNeuralNet;
import org.astu.neural.RiedmillerNeuralNet;

import javax.sound.sampled.AudioFormat;

/**
 *
 * @author ivan
 */
public class Config {

    public static final FFT FFT_256 = new FFT(8, SmoothWindow.Type.BLACKMAN_HARRIS);
    public static final int SAMPLE_RATE = 22050;
    public static final AudioFormat AUDIO_RECORD_FORMAT = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, 22050.0F, 16, 1, 2, 22050.0F, false); // формат записи (PCM, 22 kHz, 16 bit, mono)
    public static final String[] NN_LABELS = {"А", "Е", "Ё", "И", "О", "У", "Ы", "Э", "Ю", "Я"};

    private static final int HIDDEN_LAYER_SIZE = 20;

    public static BackPropagationNeuralNet getNeuralNet() {
        return new RiedmillerNeuralNet(AI.HUMAN_VOICE_DATA_SIZE, HIDDEN_LAYER_SIZE, NN_LABELS.length);
    }
}
