package org.astu.vowel_sounds.gui;

import org.astu.audio.VolumeControl;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;
import java.awt.event.WindowEvent;

import static org.astu.vowel_sounds.gui.FormUtils.showErrorMessage;

/**
 * Volume control window
 *
 * @author ivan
 */
public class VolumeControlForm extends JDialog {
    private final JSlider volumeSlider = new JSlider(0, 100);
    private final VolumeControl volumeControl = new VolumeControl();

    public VolumeControlForm(Frame owner, String title) {
        super(owner, title, true);
        initComponents();
    }

    public VolumeControlForm() {
        this(null, "Громкость звука");
    }

    private void initComponents() {
        setSize(400, 100);
        setResizable(false);

        volumeSlider.setBorder(BorderFactory.createEtchedBorder());
        volumeSlider.setPaintTicks(true);
        volumeSlider.setMajorTickSpacing(10);
        volumeSlider.setMinorTickSpacing(1);
        volumeSlider.setPaintLabels(true);
        volumeSlider.addChangeListener(this::volumeSliderStateChanged);

        getContentPane().add(volumeSlider);
    }

    protected void processWindowEvent(WindowEvent e) {
        super.processWindowEvent(e);

        if (e.getID() != WindowEvent.WINDOW_OPENED) {
            return;
        }

        int volume = volumeControl.getVolume();
        if (volume >= 0) {
            volumeSlider.setValue(volume);
            volumeSlider.setEnabled(true);
        } else {
            showErrorMessage("Регулировка громкости не поддерживается системой");
            volumeSlider.setEnabled(false);
        }
    }

    void volumeSliderStateChanged(ChangeEvent e) {
        volumeControl.setVolume(volumeSlider.getValue());
    }
}
