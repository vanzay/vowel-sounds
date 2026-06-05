package org.astu.dataset;

/**
 *
 * @author ivan
 */
public class UnsupportedDatasetFileException extends Exception {
    public UnsupportedDatasetFileException() {
        super();
    }

    public UnsupportedDatasetFileException(String message) {
        super(message);
    }

    public UnsupportedDatasetFileException(String message, Throwable cause) {
        super(message, cause);
    }

    public UnsupportedDatasetFileException(Throwable cause) {
        super(cause);
    }
}
