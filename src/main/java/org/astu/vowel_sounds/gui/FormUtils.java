package org.astu.vowel_sounds.gui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.event.ActionListener;

/**
 *
 * @author ivan
 */
public class FormUtils {

    private static final Border menuBorder = BorderFactory.createEmptyBorder(4, 6, 4, 0);

    public static JButton buildButton(Icon icon, String toolTipText, ActionListener actionListener) {
        JButton button = new JButton(icon);
        button.setToolTipText(toolTipText);
        button.addActionListener(actionListener);
        button.setFocusPainted(false);
        return button;
    }

    public static JMenuItem buildMenuItem(String text, Icon icon, ActionListener actionListener) {
        JMenuItem menuItem = new JMenuItem(text, icon);
        menuItem.setBorder(menuBorder);
        menuItem.addActionListener(actionListener);
        return menuItem;
    }

    public static JMenu buildMenu(String text, Icon icon) {
        JMenu menu = new JMenu(text);
        menu.setBorder(menuBorder);
        menu.setIcon(icon);
        return menu;
    }

    public static void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(null, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(null, message, "Внимание", JOptionPane.INFORMATION_MESSAGE);
    }
}
