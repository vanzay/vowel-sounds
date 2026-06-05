package org.astu.vowel_sounds.gui.files;

import javax.swing.*;
import java.awt.*;
import java.io.File;

import static org.astu.vowel_sounds.gui.FormUtils.showErrorMessage;

/**
 * File chooser
 *
 * @author ivan
 */
public class FileChooser extends JFileChooser {

    private final FileType fileType;

    public FileChooser(FileType fileType) {
        this.fileType = fileType;
        resetChoosableFileFilters();
        addChoosableFileFilter(fileType.getFilter());

        setAcceptAllFileFilterUsed(false);
        setFileSelectionMode(JFileChooser.FILES_ONLY);
        setFileHidingEnabled(false);
    }

    public int showOpenFileChooser(Component parent) {
        setDialogTitle("Открыть");

        int result = showOpenDialog(parent);
        if (result != APPROVE_OPTION) {
            return result;
        }

        for (File file : getSelectedFiles()) {
            if (!file.exists()) {
                showErrorMessage("<html>Файл<br/><font color=blue><b>" + file.getPath()
                        + "</b></font><br/>не существует</html>");
                return CANCEL_OPTION;
            }
        }

        return APPROVE_OPTION;
    }

    public int showSaveFileChooser(Component parent) {
        setDialogTitle("Сохранить");

        int result = showSaveDialog(parent);
        if (result != APPROVE_OPTION) {
            return result;
        }

        // add extension in case if there's no one
        String ext = "." + fileType.getDefaultExtension();
        File file = getSelectedFile();
        if (!file.getPath().toLowerCase().endsWith(ext)) {
            file = new File(file.getPath().concat(ext));
            setSelectedFile(file);
        }

        if (file.exists()) {
            // request for rewriting
            int confirm = JOptionPane.showConfirmDialog(this, "<html>Вы хотите перезаписать файл<br/><font color=blue><b>"
                            + file.getPath() + "</b></font>?</html>", "Подтверждение перезаписи",
                    JOptionPane.YES_NO_OPTION);
            return confirm == JOptionPane.YES_OPTION ? APPROVE_OPTION : CANCEL_OPTION;
        }

        return APPROVE_OPTION;
    }
}
