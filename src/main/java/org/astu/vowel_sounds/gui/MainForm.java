package org.astu.vowel_sounds.gui;

import org.astu.audio.AudioException;
import org.astu.audio.AudioPlayer;
import org.astu.audio.AudioRecorder;
import org.astu.audio.AudioUtils;
import org.astu.vowel_sounds.AI;
import org.astu.vowel_sounds.Config;
import org.astu.vowel_sounds.gui.components.SpectrogramPanel;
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
import java.util.List;

import static org.astu.util.ResourceUtils.getIcon;
import static org.astu.vowel_sounds.gui.FormUtils.*;

/**
 * Main window
 *
 * @author ivan
 */
public class MainForm extends JFrame {

    private static final Logger log = LoggerFactory.getLogger(MainForm.class);

    private final JMenuBar mainMenuBar = new JMenuBar();
    private final JMenu neuroNetMenu = new JMenu("Нейронная сеть");
    private final JMenuItem datasetMenuItem = buildMenuItem("Датасет", getIcon("/icons/dataset.png"), this::datasetMenuItemActionPerformed);
    private final JMenuItem modelMenuItem = buildMenuItem("Модель", getIcon("/icons/model.png"), this::modelMenuItemActionPerformed);
    private final JMenu optionsMenu = new JMenu("Настройки");
    private final JMenuItem volumeMenuItem = buildMenuItem("Громкость звука", getIcon("/icons/volume.png"), this::volumeMenuItemActionPerformed);
    private final JMenu frequencyMenu = buildMenu("Частота дискретизации", getIcon("/icons/sample_rate.png"));
    private final JRadioButtonMenuItem radioButtonMenuItem11025 = new JRadioButtonMenuItem();
    private final JRadioButtonMenuItem radioButtonMenuItem22050 = new JRadioButtonMenuItem();
    private final JRadioButtonMenuItem radioButtonMenuItem44100 = new JRadioButtonMenuItem();
    private final JMenu informationMenu = new JMenu("Справка");
    private final JMenuItem helpMenuItem = buildMenuItem("Помощь", getIcon("/icons/help.png"), this::helpMenuItemActionPerformed);
    private final JMenuItem aboutMenuItem = buildMenuItem("О программе", getIcon("/icons/about.png"), this::aboutMenuItemActionPerformed);

    private final WavPanel wavPanel = new WavPanel();

    private final JPanel controlPanel = new JPanel();
    private final JButton playButton = buildButton(getIcon("/icons/play.png"), "Прослушать", this::playButtonActionPerformed);
    private final JButton recordButton = buildButton(getIcon("/icons/record.png"), "Записать", this::recordButtonActionPerformed);
    private final JButton stopButton = buildButton(getIcon("/icons/stop.png"), "Остановить", this::stopButtonActionPerformed);
    private final JLabel recordingLabel = new JLabel(getIcon("/icons/recording.gif"));
    private final JButton openButton = buildButton(getIcon("/icons/open.png"), "Открыть звуковой файл", this::openButtonActionPerformed);
    private final JButton saveButton = buildButton(getIcon("/icons/save.png"), "Сохранить звуковой файл", this::saveButtonActionPerformed);

    private final JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.BOTTOM);
    private final SpectrogramPanel spectrogramPanel = new SpectrogramPanel();
    private final JTextArea reportTextArea = new JTextArea();
    private final JScrollPane reportPane = new JScrollPane(reportTextArea);

    private final DatasetForm datasetForm = new DatasetForm();
    private final ModelForm modelForm = new ModelForm();
    private final FileChooser wavFileChooser = new FileChooser(FileType.WAV);

    private final AudioRecorder audioRecorder = new AudioRecorder(Config.AUDIO_RECORD_FORMAT);
    private File activeAudioFile;

    public MainForm() {
        enableEvents(AWTEvent.WINDOW_EVENT_MASK);
        initComponents();
    }

    private void initComponents() {
        setTitle("Сегментация и распознавание гласных звуков");
        setSize(640, 480);
        setResizable(false);
        setJMenuBar(mainMenuBar);

        radioButtonMenuItem11025.setText("11025");
        radioButtonMenuItem11025.addActionListener(this::radioButtonMenuItem11025_actionPerformed);
        radioButtonMenuItem22050.setSelected(true);
        radioButtonMenuItem22050.setText("22050");
        radioButtonMenuItem22050.addActionListener(this::radioButtonMenuItem22050_actionPerformed);
        radioButtonMenuItem44100.setText("44100");
        radioButtonMenuItem44100.addActionListener(this::radioButtonMenuItem44100_actionPerformed);

        mainMenuBar.add(neuroNetMenu);
        neuroNetMenu.add(datasetMenuItem);
        neuroNetMenu.add(modelMenuItem);
        mainMenuBar.add(optionsMenu);
        optionsMenu.add(volumeMenuItem);
        optionsMenu.add(frequencyMenu);

        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(radioButtonMenuItem11025);
        buttonGroup.add(radioButtonMenuItem22050);
        buttonGroup.add(radioButtonMenuItem44100);
        frequencyMenu.add(radioButtonMenuItem11025);
        frequencyMenu.add(radioButtonMenuItem22050);
        frequencyMenu.add(radioButtonMenuItem44100);

        mainMenuBar.add(informationMenu);
        informationMenu.add(helpMenuItem);
        informationMenu.add(aboutMenuItem);

        playButton.setBounds(5, 5, 24, 24);
        recordButton.setBounds(40, 5, 24, 24);
        stopButton.setEnabled(false);
        stopButton.setBounds(75, 5, 24, 24);

        recordingLabel.setBounds(235, 5, 145, 25);
        recordingLabel.setVisible(false);

        openButton.setBounds(565, 5, 24, 24);
        saveButton.setBounds(600, 5, 24, 24);

        wavPanel.setBounds(0, 0, 630, 190);

        controlPanel.setLayout(null);
        controlPanel.setBounds(0, 190, 630, 35);
        controlPanel.add(playButton, null);
        controlPanel.add(recordButton, null);
        controlPanel.add(stopButton, null);
        controlPanel.add(saveButton, null);
        controlPanel.add(openButton, null);
        controlPanel.add(recordingLabel, null);

        tabbedPane.setBounds(0, 225, 630, 197);
        tabbedPane.add("Спектрограмма", spectrogramPanel);
        tabbedPane.add("Отчет", reportPane);

        Container contentPane = getContentPane();
        contentPane.setLayout(null);
        contentPane.add(wavPanel);
        contentPane.add(controlPanel);
        contentPane.add(tabbedPane);
    }

    @Override
    protected void processWindowEvent(WindowEvent e) {
        super.processWindowEvent(e);
        if ((e.getID() == WindowEvent.WINDOW_CLOSING) && (getDefaultCloseOperation() != WindowConstants.DO_NOTHING_ON_CLOSE)) {
            System.exit(0);
        }
    }

    void datasetMenuItemActionPerformed(ActionEvent e) {
        datasetForm.setLocationRelativeTo(this);
        datasetForm.setVisible(true);
    }

    void modelMenuItemActionPerformed(ActionEvent e) {
        modelForm.setLocationRelativeTo(this);
        modelForm.setVisible(true);
    }

    void volumeMenuItemActionPerformed(ActionEvent e) {
        VolumeControlForm soundControlForm = new VolumeControlForm();
        soundControlForm.setLocationRelativeTo(this);
        soundControlForm.setVisible(true);
    }

    void radioButtonMenuItem11025_actionPerformed(ActionEvent e) {
        //
    }

    void radioButtonMenuItem22050_actionPerformed(ActionEvent e) {
        //
    }

    void radioButtonMenuItem44100_actionPerformed(ActionEvent e) {
        //
    }

    void helpMenuItemActionPerformed(ActionEvent e) {
        HelpForm helpForm = new HelpForm();
        helpForm.setLocationRelativeTo(this);
        helpForm.setVisible(true);
    }

    void aboutMenuItemActionPerformed(ActionEvent e) {
        AboutForm aboutForm = new AboutForm();
        aboutForm.setLocationRelativeTo(this);
        aboutForm.setVisible(true);
    }

    void playButtonActionPerformed(ActionEvent e) {
        if (activeAudioFile == null) {
            showErrorMessage("Нет данных для проигрывания");
            return;
        }

        try {
            AudioPlayer player = new AudioPlayer(activeAudioFile);
            player.play(wavPanel.getSelectionStart(), wavPanel.getSelectionEnd());
        } catch (UnsupportedAudioFileException | AudioException ex) {
            log.error("Error playing audio", ex);
        }
    }

    void recordButtonActionPerformed(ActionEvent e) {
        if (modelForm.getNeuralNet() == null || !modelForm.getNeuralNet().isTrained()) {
            showErrorMessage("Нейронная сеть не настроена");
            return;
        }

        toggleComponentsOnRecording(true);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        audioRecorder.start();
    }

    void stopButtonActionPerformed(ActionEvent e) {
        try {
            audioRecorder.stop();

            handleAudioFile(audioRecorder.getFile());

            toggleComponentsOnRecording(false);
            setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        } catch (UnsupportedAudioFileException | AudioException | IOException ex) {
            log.error("Error stopping audio", ex);
        }
    }

    private void toggleComponentsOnRecording(boolean recordingOn) {
        stopButton.setEnabled(recordingOn);
        recordingLabel.setVisible(recordingOn);

        neuroNetMenu.setEnabled(!recordingOn);
        optionsMenu.setEnabled(!recordingOn);
        informationMenu.setEnabled(!recordingOn);
        playButton.setEnabled(!recordingOn);
        recordButton.setEnabled(!recordingOn);
        openButton.setEnabled(!recordingOn);
        saveButton.setEnabled(!recordingOn);
    }

    void openButtonActionPerformed(ActionEvent e) {
        if (modelForm.getNeuralNet() == null || !modelForm.getNeuralNet().isTrained()) {
            showErrorMessage("Нейронная сеть не настроена");
            return;
        }

        wavFileChooser.setMultiSelectionEnabled(false);
        if (wavFileChooser.showOpenFileChooser(this) != FileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            handleAudioFile(wavFileChooser.getSelectedFile());
        } catch (UnsupportedAudioFileException | AudioException | IOException ex) {
            showErrorMessage("<html>Формат файла<br>" + "<font color=blue><b>"
                    + wavFileChooser.getSelectedFile().getPath() + "</b></font><br>"
                    + "не соответствует установленным параметрам!</html>");
        }
    }

    private void handleAudioFile(File file) throws UnsupportedAudioFileException, AudioException, IOException {
        activeAudioFile = file;

        double[] audioData = AudioUtils.loadAudio(file);
        double[][] spectrogram = AudioUtils.getSpectrogram(audioData, Config.FFT_256);
        List<Integer> labels = AI.process(spectrogram, modelForm.getNeuralNet());
        wavPanel.clearSelection();
        wavPanel.draw(audioData, labels);
        spectrogramPanel.draw(AudioUtils.convertPowerToDb(spectrogram));
        reportTextArea.setText(buildReport(labels));
    }

    private static String buildReport(List<Integer> labels) {
        StringBuilder report = new StringBuilder();
        List<List<String>> segments = AI.splitToSegments(labels);
        for (int i = 0; i < segments.size(); i++) {
            List<String> segment = segments.get(i);
            report.append("Сегмент ").append(i + 1).append(": ")
                    .append(String.join(" ", segment))
                    .append("\n");
        }
        return report.toString();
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
}
