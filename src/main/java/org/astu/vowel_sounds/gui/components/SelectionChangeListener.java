package org.astu.vowel_sounds.gui.components;

/**
 *
 * @author ivan
 */
@FunctionalInterface
public interface SelectionChangeListener {
    void selectionChanged(int from, int to);
}
