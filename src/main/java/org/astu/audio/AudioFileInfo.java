package org.astu.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author ivan
 */
public class AudioFileInfo {

    private final AudioFormat audioFormat;
    private final long sampleCount;
    private final int sampleSize;
    private final long length;

    public AudioFileInfo(File file) throws UnsupportedAudioFileException, AudioException {
        try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(file)) {
            // street magic (wait until the stream be fully initialized)
            // otherwise it's possible to get sampleCount < 0
            try {
                TimeUnit.MILLISECONDS.sleep(100);
            } catch (InterruptedException ex) {
                // suppress exception
            }

            audioFormat = audioInputStream.getFormat();
            sampleCount = audioInputStream.getFrameLength();
            sampleSize = audioFormat.getSampleSizeInBits() / 8; // TODO audioFormat.getFrameSize() ?
            length = sampleCount * audioFormat.getFrameSize();
        } catch (IOException ex) {
            throw new AudioException(ex);
        }
    }

    public AudioFormat getAudioFormat() {
        return audioFormat;
    }

    public long getSampleCount() {
        return sampleCount;
    }

    public int getSampleSize() {
        return sampleSize;
    }

    public long getLength() {
        return length;
    }
}
