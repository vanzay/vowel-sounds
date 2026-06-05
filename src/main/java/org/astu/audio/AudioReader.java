package org.astu.audio;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * Audio data reader
 *
 * @author ivan
 */
public class AudioReader {

    private static final double MAX_AMPLITUDE = 32767.0;
    private final File file;
    private final long sampleCount;
    private final int sampleSize;
    private AudioInputStream audioInputStream;

    public AudioReader(File file) throws UnsupportedAudioFileException, AudioException {
        this.file = file;

        AudioFileInfo fileInfo = new AudioFileInfo(file);

        AudioFormat audioFormat = fileInfo.getAudioFormat();

        // TODO audioFormat.getEncoding() != AudioFormat.Encoding.PCM_SIGNED
        // TODO audioFormat.getSampleRate() != AudioPoperties.SAMPLE_RATE

        if (audioFormat.getChannels() != 1) {
            throw new UnsupportedAudioFileException();
        }

        sampleSize = fileInfo.getSampleSize();
        if (sampleSize != 1 && sampleSize != 2) {
            throw new UnsupportedAudioFileException();
        }

        DataLine.Info dataLineInfo = new DataLine.Info(SourceDataLine.class, audioFormat);
        if (!AudioSystem.isLineSupported(dataLineInfo)) {
            throw new UnsupportedAudioFileException();
        }

        sampleCount = fileInfo.getSampleCount();
        if (sampleCount < 0) {
            throw new AudioException("Can't initialize audio stream correctly");
        }

        try {
            audioInputStream = AudioSystem.getAudioInputStream(file);
        } catch (IOException e) {
            throw new AudioException(e);
        }
    }

    public long getSampleCount() {
        return sampleCount;
    }

    public long setPosition(long position) throws AudioException {
        AudioUtils.safeClose(audioInputStream);
        try {
            audioInputStream = AudioSystem.getAudioInputStream(file);
            return audioInputStream.skip(sampleSize * position); // TODO do we need sampleSize here?
        } catch (UnsupportedAudioFileException | IOException e) {
            throw new AudioException(e);
        }
    }

    public double[] load() throws AudioException, IOException {
        setPosition(0);

        double[] data = new double[(int) sampleCount];
        int readBytesNumber;
        int offset = 0;
        while ((readBytesNumber = read(data, offset, 256)) > 0) {
            offset += readBytesNumber;
        }
        return data;
    }

    public int read(double[] dest) throws IOException {
        return read(dest, 0, dest.length);
    }

    public int read(double[] dest, int offset, int length) throws IOException {
        byte[] buffer = new byte[sampleSize * length];
        int readBytesNumber = audioInputStream.read(buffer);
        if (readBytesNumber > 0) {
            if (sampleSize == 1) {
                for (int i = 0; i < readBytesNumber; i++) {
                    dest[offset + i] = buffer[i] / 1024.; // TODO check
                }
            } else if (sampleSize == 2) {
                readBytesNumber >>= 1;
                for (int i = 0; i < readBytesNumber; i++) {
                    dest[offset + i] = ((buffer[sampleSize * i] & 255) | (buffer[sampleSize * i + 1] << 8)) / MAX_AMPLITUDE;
                }
            }
            for (int i = readBytesNumber; i < length && offset + i < dest.length; i++) {
                dest[offset + i] = 0;
            }
        }
        return readBytesNumber;
    }
}
