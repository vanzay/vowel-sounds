package org.astu.vowel_sounds.gui;

import org.astu.dataset.Dataset;
import org.astu.neural.BackPropagationNeuralNet;
import org.astu.neural.NNFileUtils;
import org.astu.vowel_sounds.AudioDataset;
import org.astu.vowel_sounds.Config;
import org.astu.vowel_sounds.gui.components.TrainingReportPanel;
import org.astu.vowel_sounds.gui.files.FileChooser;
import org.astu.vowel_sounds.gui.files.FileType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

import static org.astu.util.ResourceUtils.getIcon;
import static org.astu.vowel_sounds.gui.FormUtils.buildButton;
import static org.astu.vowel_sounds.gui.FormUtils.showErrorMessage;

/**
 * NN model window
 *
 * @author ivan
 */
public class ModelForm extends JDialog {

    private final JToolBar toolBar = new JToolBar();
    private final JButton openNetButton = buildButton(getIcon("/icons/open.png"), "Открыть модель", this::openNetButtonActionPerformed);
    private final JButton saveButton = buildButton(getIcon("/icons/save.png"), "Сохранить модель", this::saveButtonActionPerformed);
    private final JButton resetButton = buildButton(getIcon("/icons/reset.png"), "Сбросить натсройки", this::resetButtonActionPerformed);
    private final JButton trainButton = buildButton(getIcon("/icons/train.png"), "Обучить модель", this::trainButtonActionPerformed);
    private final JButton openDatasetButton = buildButton(getIcon("/icons/dataset.png"), "Открыть датасет", this::openDatasetButtonActionPerformed);
    private final JPanel optionsPanel = new JPanel();
    private final TrainingReportPanel reportPanel = new TrainingReportPanel();
    private final JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, optionsPanel, reportPanel);
    private final JLabel iterationLabel = new JLabel();
    private final JTextField iterationTextField = new JTextField();
    private final JLabel alphaLabel = new JLabel();
    private final JTextField alphaTextField = new JTextField();
    private final JLabel epsilonLabel = new JLabel();
    private final JTextField epsilonTextField = new JTextField();
    private final JLabel datasetLabel = new JLabel();

    private final FileChooser netFileChooser = new FileChooser(FileType.NET);
    private final FileChooser datasetFileChooser = new FileChooser(FileType.DATASET);

    private BackPropagationNeuralNet neuralNet;

    public ModelForm(Frame owner, String title) {
        super(owner, title, true);
        initComponents();
        resetModel();
    }

    public ModelForm() {
        this(null, "Модель");
    }

    private void initComponents() {
        setSize(480, 320);

        alphaLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        alphaLabel.setText("α");
        alphaLabel.setBounds(10, 8, 20, 20);
        alphaTextField.setBounds(30, 10, 90, 20);

        epsilonLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        epsilonLabel.setText("ε");
        epsilonLabel.setBounds(160, 8, 20, 20);
        epsilonTextField.setBounds(180, 10, 90, 20);

        iterationLabel.setText("Итерации");
        iterationLabel.setBounds(300, 10, 60, 20);
        iterationTextField.setBounds(370, 10, 90, 20);

        datasetLabel.setText("Датасет");
        datasetLabel.setBounds(10, 40, 50, 20);
        openDatasetButton.setBounds(70, 40, 24, 24);

        toolBar.add(openNetButton);
        toolBar.add(saveButton);
        toolBar.addSeparator();
        toolBar.add(trainButton);
        toolBar.add(resetButton);

        optionsPanel.setLayout(null);
        optionsPanel.add(alphaLabel);
        optionsPanel.add(alphaTextField);
        optionsPanel.add(epsilonLabel);
        optionsPanel.add(epsilonTextField);
        optionsPanel.add(iterationLabel);
        optionsPanel.add(iterationTextField);
        optionsPanel.add(datasetLabel);
        optionsPanel.add(openDatasetButton);

        splitPane.setDividerLocation(70);
        splitPane.setContinuousLayout(true);

        getContentPane().add(toolBar, BorderLayout.NORTH);
        getContentPane().add(splitPane, BorderLayout.CENTER);
    }

    private void resetModel() {
        alphaTextField.setText("1");
        epsilonTextField.setText("0.001");
        iterationTextField.setText("100");
        neuralNet = null;
    }

    public BackPropagationNeuralNet getNeuralNet() {
        return neuralNet;
    }

    void openNetButtonActionPerformed(ActionEvent e) {
        netFileChooser.setMultiSelectionEnabled(false);
        if (netFileChooser.showOpenFileChooser(this) != FileChooser.APPROVE_OPTION) {
            return;
        }

        neuralNet = (BackPropagationNeuralNet) NNFileUtils.open(netFileChooser.getSelectedFile().getPath());
        if (neuralNet == null) {
            showErrorMessage("Некорректный формат файла или файл поврежден");
            return;
        }

        alphaTextField.setText(Double.toString(neuralNet.getAlpha()));
        epsilonTextField.setText(Double.toString(neuralNet.getEpsilon()));
        iterationTextField.setText(Integer.toString(neuralNet.getEpochs()));
        reportPanel.draw(neuralNet.getReport());
    }

    void saveButtonActionPerformed(ActionEvent e) {
        if (neuralNet == null || !neuralNet.isTrained()) {
            showErrorMessage("Нейронная сеть не обучена");
            return;
        }

        netFileChooser.setMultiSelectionEnabled(false);
        if (netFileChooser.showSaveFileChooser(this) != FileChooser.APPROVE_OPTION) {
            return;
        }

        if (!NNFileUtils.save(neuralNet, netFileChooser.getSelectedFile().getPath())) {
            showErrorMessage("Не удалось сохранить модель");
        }
    }

    void resetButtonActionPerformed(ActionEvent e) {
        resetModel();
        reportPanel.clear();
    }

    void trainButtonActionPerformed(ActionEvent e) {
        if (datasetFileChooser.getSelectedFile() == null) {
            showErrorMessage("Датасет не выбран");
            return;
        }

        double alpha = parseDouble(alphaTextField.getText());
        double epsilon = parseDouble(epsilonTextField.getText());
        double iteration = parseDouble(iterationTextField.getText());
        if (checkParameter("α", alpha, -5., 5.)
                || checkParameter("ε", epsilon, 0., 1.)
                || checkParameter("Итерации", iteration, 10., 1000.)) {
            return;
        }

        neuralNet = Config.getNeuralNet();
        neuralNet.setAlpha(alpha);
        neuralNet.setEpsilon(epsilon);
        neuralNet.setEpochs((int) iteration);

        trainNeuralNet(datasetFileChooser.getSelectedFile());
    }

    private Double parseDouble(String str) {
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }

    private boolean checkParameter(String name, Double num, Double min, Double max) {
        if (num == null || num.isNaN()) {
            showErrorMessage("Неверный формат параметра " + name);
            return true;
        }
        if (num < min || num > max) {
            showErrorMessage("<html>Недопустимое занчение параметра " + name + "[-" + min + "," + max + "]: <font color=blue><b>"
                    + num + "</b></font></html>");
            return true;
        }
        return false;
    }

    private void trainNeuralNet(File datasetFile) {
        ProgressForm progressForm = new ProgressForm(this);
        progressForm.setVisible(true);
        new Thread(() -> {
            Dataset dataset = new AudioDataset();
            dataset.setFile(datasetFile);
            neuralNet.train(dataset, progressForm);

            progressForm.setVisible(false);
            reportPanel.draw(neuralNet.getReport());
        }).start();
    }

    void openDatasetButtonActionPerformed(ActionEvent e) {
        datasetFileChooser.setMultiSelectionEnabled(false);
        datasetFileChooser.showOpenFileChooser(this);
    }
}
