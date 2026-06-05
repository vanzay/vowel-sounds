package org.astu.vowel_sounds;

import org.astu.vowel_sounds.gui.MainForm;

import javax.swing.*;

/**
 * <p>Title: Vowel Sounds</p>
 * <p>Description: Система сегментации и распознавания гласных звуков</p>
 * <p>Copyright: Copyright (c) 2006</p>
 * <p>Company: АлтГТУ</p>
 *
 * @author Зайцев Иван
 * @version 1.0
 */
public class Application {

    public static void main(String[] args) {
        setupUI();
        runApplication();
    }

    private static void setupUI() {
        UIManager.put("FileChooser.lookInLabelText", "Каталог:");
        UIManager.put("FileChooser.saveInLabelText", "Каталог:");
        UIManager.put("FileChooser.fileNameLabelText", "Имя файла:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Тип файла:");

        UIManager.put("FileChooser.openButtonText", "Открыть");
        UIManager.put("FileChooser.openButtonToolTipText", "Открыть");
        UIManager.put("FileChooser.saveButtonText", "Сохранить");
        UIManager.put("FileChooser.saveButtonToolTipText", "Сохранить");
        UIManager.put("FileChooser.cancelButtonText", "Отмена");
        UIManager.put("FileChooser.cancelButtonToolTipText", "Отмена");
        UIManager.put("FileChooser.directoryOpenButtonText", "Открыть папку");
        UIManager.put("FileChooser.directoryOpenButtonToolTipText", "Открыть папку");

        UIManager.put("FileChooser.upFolderToolTipText", "На уровень више");
        UIManager.put("FileChooser.newFolderToolTipText", "Создать папку");
        UIManager.put("FileChooser.listViewButtonToolTipText", "Список");
        UIManager.put("FileChooser.detailsViewButtonToolTipText", "Детально");
        UIManager.put("FileChooser.homeFolderToolTipText", "В начало");

        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
    }

    private static void runApplication() {
        MainForm mainForm = new MainForm();
        mainForm.setLocationRelativeTo(null);
        mainForm.setVisible(true);
    }
}
