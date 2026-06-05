package org.astu.vowel_sounds.gui.files;

import javax.swing.filechooser.FileFilter;
import java.io.File;
import java.util.List;
import java.util.Set;

/**
 * File filter by extension
 *
 * @author ivan
 */
public class ExtensionFileFilter extends FileFilter {

    private final Set<String> extensions;
    private final String description;

    public ExtensionFileFilter(String description, Set<String> extensions) {
        this.extensions = extensions;
        List<String> extensionsWithDot = extensions.stream().map(ext -> "." + ext).toList();
        this.description = (description == null ? "" : description + " ")
                + "(" + String.join(", ", extensionsWithDot) + ")";
    }

    @Override
    public boolean accept(File file) {
        if (file == null) {
            return false;
        }
        if (file.isDirectory()) {
            return true;
        }
        String ext = extractExtension(file);
        return extensions.contains(ext.toLowerCase());
    }

    @Override
    public String getDescription() {
        return description;
    }

    private static String extractExtension(File file) {
        if (file == null) {
            return "";
        }
        String fileName = file.getName();
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }
}