package org.astu.util;

import javax.swing.*;
import java.net.URL;
import java.util.Objects;

/**
 *
 * @author ivan
 */
public class ResourceUtils {

    public static ImageIcon getIcon(String name) {
        return new ImageIcon(getResource(name));
    }

    public static URL getResource(String name) {
        return Objects.requireNonNull(ResourceUtils.class.getResource(name));
    }
}
