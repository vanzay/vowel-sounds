package org.astu.audio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * Play audio
 *
 * @author ivan
 */
public class AudioPlayer {

    private static final Logger log = LoggerFactory.getLogger(AudioPlayer.class);

    private final File file;
    private final AudioFileInfo fileInfo;
    private final DataLine.Info dataLineInfo;
    private SourceDataLine dataLine;
    private AudioInputStream audioInputStream;

    public AudioPlayer(File file) throws UnsupportedAudioFileException, AudioException {
        this.file = file;
        fileInfo = new AudioFileInfo(file);

        dataLineInfo = new DataLine.Info(SourceDataLine.class, fileInfo.getAudioFormat());
        if (!AudioSystem.isLineSupported(dataLineInfo)) {
            throw new UnsupportedAudioFileException();
        }
    }

    /**
     * Play a part of audio stream
     *
     * @param from start position in percent
     * @param to   end position in percent
     */
    public void play(int from, int to) {
        if (from < 0) {
            throw new IllegalArgumentException("Position 'from' must be >= 0");
        }
        if (to > 100) {
            throw new IllegalArgumentException("Position 'to' must be <= 100");
        }
        if (from >= to) {
            throw new IllegalArgumentException("Position 'from' must be < position 'to'");
        }

        try {
            stop();

            setPosition(convertPercentToBytes(from));

            dataLine = (SourceDataLine) AudioSystem.getLine(dataLineInfo);
            dataLine.open(fileInfo.getAudioFormat());
            dataLine.start();

            long bytesToPlayCount = convertPercentToBytes(to - from);
            writeToDataLine(bytesToPlayCount);

            // wait until the rest of data be played
            dataLine.drain(); // TODO unstable behaviour (sometimes it duplicates the audio)

            stop();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            log.error("Error playing audio", ex);
        }
    }

    private long convertPercentToBytes(int percent) {
        return (long) (percent / 100. * fileInfo.getLength());
    }

    private void setPosition(long position) throws UnsupportedAudioFileException, IOException {
        AudioUtils.safeClose(audioInputStream);
        // audioInputStream.reset() isn't supported
        // so we just reopen the stream and skip specified number of bytes
        audioInputStream = AudioSystem.getAudioInputStream(file);
        audioInputStream.skip(position);
    }

    private void writeToDataLine(long bytesNumber) throws IOException {
        byte[] buffer = new byte[256];
        int totalBytesCount = 0;
        int readBytesNumber;
        while (((readBytesNumber = audioInputStream.read(buffer)) != -1) && (totalBytesCount < bytesNumber)) {
            totalBytesCount += readBytesNumber;
            dataLine.write(buffer, 0, readBytesNumber);
        }
    }

    public void stop() {
        if (dataLine != null) {
            if (dataLine.isRunning()) {
                dataLine.stop();
            }
            if (dataLine.isOpen()) {
                dataLine.close();
            }
        }
        AudioUtils.safeClose(audioInputStream);
    }
}
