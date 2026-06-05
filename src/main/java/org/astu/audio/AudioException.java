package org.astu.audio;

/**
 *
 * @author ivan
 */
public class AudioException extends Exception {

    public AudioException() {
        super();
    }

    public AudioException(String message) {
        super(message);
    }

    public AudioException(String message, Throwable cause) {
        super(message, cause);
    }

    public AudioException(Throwable cause) {
        super(cause);
    }
}
