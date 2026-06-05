package org.astu.vowel_sounds.gui;

import org.astu.audio.AudioException;
import org.astu.audio.AudioPlayer;
import org.astu.audio.AudioRecorder;
import org.astu.audio.AudioUtils;
import org.astu.vowel_sounds.Config;
import org.astu.vowel_sounds.gui.components.WavPanel;
import org.astu.vowel_sounds.gui.files.FileChooser;
import org.astu.vowel_sounds.gui.files.FileType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collections;

import static org.astu.util.ResourceUtils.getIcon;
import static org.astu.vowel_sounds.gui.FormUtils.*;

/**
 * Audio recording window
 *
 * @author ivan
 */
public class RecordForm extends JDialog {

    private static final Logger log = LoggerFactory.getLogger(RecordForm.class);

    private final JToolBar toolBar = new JToolBar();
    private final JButton playButton = buildButton(getIcon("/icons/play.png"), "Прослушать", this::playButtonActionPerformed);
    private final JButton recordButton = buildButton(getIcon("/icons/record.png"), "Записать", this::recordButtonActionPerformed);
    private final JButton stopButton = buildButton(getIcon("/icons/stop.png"), "Остановить", this::stopButtonActionPerformed);
    private final JButton saveButton = buildButton(getIcon("/icons/save.png"), "Сохранить", this::saveButtonActionPerformed);
    private final JLabel recordingLabel = new JLabel(getIcon("/icons/recording.gif"));
    private final WavPanel wavPanel = new WavPanel();

    private final AudioRecorder audioRecorder = new AudioRecorder(Config.AUDIO_RECORD_FORMAT);
    private final FileChooser wavFileChooser = new FileChooser(FileType.WAV);

    public RecordForm(Frame owner, String title) {
        super(owner, title, true);
        initComponents();
    }

    public RecordForm() {
        this(null, "Запись звука");
    }

    private void initComponents() {
        setSize(480, 240);
        setResizable(false);

        stopButton.setEnabled(false);
        recordingLabel.setVisible(false);

        toolBar.add(playButton);
        toolBar.add(recordButton);
        toolBar.add(stopButton);
        toolBar.addSeparator();
        toolBar.add(saveButton);
        toolBar.addSeparator();
        toolBar.add(recordingLabel);

        getContentPane().add(toolBar, BorderLayout.NORTH);
        getContentPane().add(wavPanel, BorderLayout.CENTER);
    }

    @Override
    protected void processWindowEvent(WindowEvent e) {
        super.processWindowEvent(e);

        if (e.getID() == WindowEvent.WINDOW_CLOSING && getDefaultCloseOperation() == WindowConstants.DO_NOTHING_ON_CLOSE) {
            showErrorMessage("Сначала необходимо остановить запись");
        }
    }

    void saveButtonActionPerformed(ActionEvent e) {
        File file = audioRecorder.getFile();
        if (file == null || !file.canRead()) {
            showErrorMessage("Данные для сохранения не заданы или их невозможно прочитать");
            return;
        }

        wavFileChooser.setMultiSelectionEnabled(false);
        if (wavFileChooser.showSaveFileChooser(this) != FileChooser.APPROVE_OPTION
                || wavFileChooser.getSelectedFile().equals(file)) {
            return;
        }

        try {
            Files.copy(file.toPath(), wavFileChooser.getSelectedFile().toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            log.error("Error copying file", ex);
            showWarningMessage("Не удалось сохранить файл");
        }
    }

    void playButtonActionPerformed(ActionEvent e) {
        try {
            AudioPlayer player = new AudioPlayer(audioRecorder.getFile());
            player.play(0, 100);
        } catch (UnsupportedAudioFileException | AudioException ex) {
            log.error("Error playing audio", ex);
        }
    }

    void recordButtonActionPerformed(ActionEvent e) {
        toggleComponentsOnRecording(true);
        audioRecorder.start();
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    }

    void stopButtonActionPerformed(ActionEvent e) {
        audioRecorder.stop();

        try {
            double[] audioData = AudioUtils.loadAudio(audioRecorder.getFile());
            wavPanel.clearSelection();
            wavPanel.draw(audioData, Collections.emptyList());
        } catch (UnsupportedAudioFileException | AudioException | IOException ex) {
            log.error("Error reading audio", ex);
        }

        toggleComponentsOnRecording(false);
        setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
    }

    private void toggleComponentsOnRecording(boolean recordingOn) {
        stopButton.setEnabled(recordingOn);
        recordingLabel.setVisible(recordingOn);

        playButton.setEnabled(!recordingOn);
        recordButton.setEnabled(!recordingOn);
        saveButton.setEnabled(!recordingOn);
    }
}
