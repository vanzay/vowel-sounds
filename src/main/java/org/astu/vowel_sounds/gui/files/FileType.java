package org.astu.vowel_sounds.gui.files;

import javax.swing.filechooser.FileFilter;
import java.util.Set;

/**
 * File type
 *
 * @author ivan
 */
public enum FileType {

    WAV(new ExtensionFileFilter("Звуковой файл", Set.of("wav")), "wav"),
    DATASET(new ExtensionFileFilter("Датасет", Set.of("ds")), "ds"),
    NET(new ExtensionFileFilter("Модель нейронной сети", Set.of("nn")), "nn");

    FileType(FileFilter filter, String defaultExtension) {
        this.filter = filter;
        this.defaultExtension = defaultExtension;
    }

    public FileFilter getFilter() {
        return filter;
    }

    public String getDefaultExtension() {
        return defaultExtension;
    }

    private final FileFilter filter;
    private final String defaultExtension;
}
