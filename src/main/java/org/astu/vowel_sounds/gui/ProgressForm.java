package org.astu.vowel_sounds.gui;

import org.astu.util.ProgressObserver;

import javax.swing.*;
import java.awt.*;

/**
 * Progress bar window
 *
 * @author ivan
 */
public class ProgressForm extends JDialog implements ProgressObserver {

    private final JProgressBar progressBar = new JProgressBar();

    public ProgressForm(Dialog owner) {
        super(owner, "", false);
        initComponents();
    }

    private void initComponents() {
        setSize(450, 50);
        setResizable(false);
        setUndecorated(true);
        setLocationRelativeTo(getOwner());

        progressBar.setStringPainted(true);

        getContentPane().add(progressBar);
    }

    @Override
    public void setMaximum(int value) {
        progressBar.setMaximum(value);
    }

    @Override
    public void setValue(int value) {
        progressBar.setValue(value);
    }
}
