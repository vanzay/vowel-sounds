package org.astu.vowel_sounds.gui;

import org.astu.dataset.Dataset;
import org.astu.dataset.UnsupportedDatasetFileException;
import org.astu.vowel_sounds.AudioDataset;
import org.astu.vowel_sounds.Config;
import org.astu.vowel_sounds.gui.files.FileChooser;
import org.astu.vowel_sounds.gui.files.FileType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.astu.util.ResourceUtils.getIcon;
import static org.astu.vowel_sounds.gui.FormUtils.*;

/**
 * Dataset window
 *
 * @author ivan
 */
public class DatasetForm extends JDialog {

    private static final Logger log = LoggerFactory.getLogger(DatasetForm.class);

    private final JToolBar toolBar = new JToolBar();
    private final JButton newButton = buildButton(getIcon("/icons/new.png"), "Записать новый звук", this::newButtonActionPerformed);
    private final JButton addButton = buildButton(getIcon("/icons/add.png"), "Добавить файл в список", this::addButtonActionPerformed);
    private final JButton deleteButton = buildButton(getIcon("/icons/delete.png"), "Удалить файл из списка", this::deleteButtonActionPerformed);
    private final JButton resetButton = buildButton(getIcon("/icons/reset.png"), "Сбросить натсройки нейронной сети", this::resetButtonActionPerformed);
    private final JButton saveButton = buildButton(getIcon("/icons/save.png"), "Сформировать датасет", this::saveButtonActionPerformed);
    private final JList<String> dataLabelList = new JList<>();
    private final JList<String> fileList = new JList<>();
    private final JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, dataLabelList, fileList);

    private final RecordForm recordForm = new RecordForm(); // TODO move to main menu?

    private final FileChooser datasetFileChooser = new FileChooser(FileType.DATASET);
    private final FileChooser wavFileChooser = new FileChooser(FileType.WAV);

    private final Dataset dataset = new AudioDataset(Config.FFT_256);
    private final String[] dataLabels = Config.NN_LABELS;
    private final List<List<String>> files = initFiles();

    public DatasetForm(Frame owner, String title) {
        super(owner, title, true);
        initComponents();
    }

    public DatasetForm() {
        this(null, "Датасет");
    }

    private void initComponents() {
        setSize(480, 320);

        dataLabelList.setFont(new Font("Dialog", Font.BOLD, 12));
        dataLabelList.setForeground(Color.blue);
        dataLabelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dataLabelList.addListSelectionListener(this::dataLabelListValueChanged);
        dataLabelList.setListData(dataLabels);
        dataLabelList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
                return label;
            }
        });
        fileList.setFont(new Font("Dialog", Font.PLAIN, 12));
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        toolBar.add(newButton);
        toolBar.add(addButton);
        toolBar.add(deleteButton);
        toolBar.addSeparator();
        toolBar.add(saveButton);
        toolBar.add(resetButton);

        splitPane.setDividerLocation(35);
        splitPane.setContinuousLayout(true);

        getContentPane().add(toolBar, BorderLayout.NORTH);
        getContentPane().add(splitPane, BorderLayout.CENTER);
    }

    private List<List<String>> initFiles() {
        List<List<String>> files = new ArrayList<>(dataLabels.length);
        for (int i = 0; i < dataLabels.length; i++) {
            files.add(new ArrayList<>());
        }
        return files;
    }

    void newButtonActionPerformed(ActionEvent e) {
        recordForm.setLocationRelativeTo(this);
        recordForm.setVisible(true);
    }

    void addButtonActionPerformed(ActionEvent e) {
        int index = dataLabelList.getSelectedIndex();

        if (index < 0) {
            showErrorMessage("Не выбрана буква для добавления");
            return;
        }

        wavFileChooser.setMultiSelectionEnabled(true);
        if (wavFileChooser.showOpenFileChooser(this) == FileChooser.APPROVE_OPTION) {
            List<String> selectedLabelFiles = files.get(index);
            for (File file : wavFileChooser.getSelectedFiles()) {
                selectedLabelFiles.add(file.getPath());
            }
            fileList.setListData(selectedLabelFiles.toArray(new String[0]));
        }
    }

    void deleteButtonActionPerformed(ActionEvent e) {
        int index = fileList.getSelectedIndex();

        if (index < 0) {
            showErrorMessage("Не выбрано имя файла для удаления");
            return;
        }

        List<String> selectedLabelFiles = files.get(dataLabelList.getSelectedIndex());
        selectedLabelFiles.remove(index);
        fileList.setListData(selectedLabelFiles.toArray(new String[0]));
        if (index >= fileList.getModel().getSize()) {
            index = fileList.getModel().getSize() - 1;
        }
        fileList.setSelectedIndex(index);
    }

    void resetButtonActionPerformed(ActionEvent e) {
        for (List<String> file : files) {
            file.clear();
        }
    }

    void saveButtonActionPerformed(ActionEvent e) {
        datasetFileChooser.setMultiSelectionEnabled(false);
        if (datasetFileChooser.showSaveFileChooser(this) != FileChooser.APPROVE_OPTION) {
            return;
        }

        ProgressForm progressForm = new ProgressForm(this);
        progressForm.setVisible(true);
        new Thread(() -> {
            try {
                dataset.setFile(datasetFileChooser.getSelectedFile());
                int dataCount = dataset.build(files, progressForm);
                progressForm.setVisible(false);
                if (dataCount == 0) {
                    showErrorMessage("Не задано ни одного файла для обучения");
                }
            } catch (UnsupportedDatasetFileException | IOException ex) {
                log.error("Error while preparing dataset", ex);
                showWarningMessage("Не удалось созать датасет");
            }
        }).start();
    }

    void dataLabelListValueChanged(ListSelectionEvent e) {
        List<String> selectedLabelFiles = files.get(dataLabelList.getSelectedIndex());
        fileList.setListData(selectedLabelFiles.toArray(new String[0]));
    }
}
