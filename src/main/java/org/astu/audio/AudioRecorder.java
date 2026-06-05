package org.astu.audio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Record audio from mic to file
 *
 * @author ivan
 */
public class AudioRecorder {

    private static final Logger log = LoggerFactory.getLogger(AudioRecorder.class);

    private final AudioFormat audioformat;
    private final DataLine.Info dataLineInfo;
    private TargetDataLine dataLine;
    private AudioInputStream audioInputStream;
    private File file;

    public AudioRecorder(AudioFormat audioFormat) {
        this.audioformat = audioFormat;
        dataLineInfo = new DataLine.Info(TargetDataLine.class, audioFormat);
    }

    public File getFile() {
        return file;
    }

    public void start() {
        try {
            if (file != null) {
                if (!file.delete()) {
                    log.warn("Could not delete file {}", file.getAbsolutePath());
                }
            }
            file = Files.createTempFile("audio", ".wav").toFile();

            dataLine = (TargetDataLine) AudioSystem.getLine(dataLineInfo);
            dataLine.open(audioformat);

            audioInputStream = new AudioInputStream(dataLine);
            dataLine.start();

            Thread recorderThread = new Thread(this::record);
            recorderThread.start();
        } catch (IOException | LineUnavailableException ex) {
            log.error("Error starting recorder", ex);
        }
    }

    private void record() {
        try {
            // recording continues until reading from AudioInputStream is possible (!targetDataLine.stop() && !targetDataLine.close())
            AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, file);
        } catch (IOException ex) {
            log.error("Error while recording", ex);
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
