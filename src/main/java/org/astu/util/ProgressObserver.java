package org.astu.util;

/**
 *
 * @author ivan
 */
public interface ProgressObserver {

    void setMaximum(int value);

    void setValue(int value);
}
