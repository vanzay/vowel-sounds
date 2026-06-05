package org.astu.audio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.*;

/**
 * Audio volume control
 *
 * @author ivan
 */
public class VolumeControl {

    private static final Logger log = LoggerFactory.getLogger(VolumeControl.class);

    private FloatControl floatControl;

    public int getVolume() {
        Port.Info lineInfo = Port.Info.SPEAKER; // TODO Port.Info.HEADPHONE
        if (!AudioSystem.isLineSupported(lineInfo)) {
            return -1;
        }

        try {
            Line line = AudioSystem.getLine(lineInfo);
            line.open();
            floatControl = (FloatControl) line.getControl(FloatControl.Type.VOLUME);
            return (int) (floatControl.getValue() * 100);
        } catch (LineUnavailableException ex) {
            log.error("Could not get line", ex);
        }

        return -1;
    }

    public void setVolume(int value) {
        floatControl.setValue((float) (value / 100.));
    }
}
