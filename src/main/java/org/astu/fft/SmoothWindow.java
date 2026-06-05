package org.astu.fft;

import static java.lang.Math.PI;
import static java.lang.Math.cos;

/**
 * Smooth window
 *
 * @author ivan
 */
public class SmoothWindow {

    public enum Type {

        /**
         * a.k.a. Square, Rectangular
         */
        NONE,
        /**
         * a.k.a. Triangular
         */
        BARTLETT {
            @Override
            protected double calculate(int n, int size) {
                return (n < size / 2) ? (2. * n / size) : (2. - 2. * n / size);
            }
        },
        HAMMING {
            @Override
            protected double calculate(int n, int size) {
                return 0.54 - 0.46 * cos(2. * PI * n / size);
            }
        },
        BLACKMAN {
            @Override
            protected double calculate(int n, int size) {
                return 0.42 - 0.5 * cos(2. * PI * n / size) + 0.08 * cos(4. * PI * n / size);
            }
        },
        HANNING {
            @Override
            protected double calculate(int n, int size) {
                return 0.5 * (1 - cos(2. * PI * n / size));
            }
        },
        BLACKMAN_HARRIS {
            @Override
            protected double calculate(int n, int size) {
                return 0.36875 - 0.48829 * cos(2. * PI * n / size)
                        + 0.14128 * cos(4. * PI * n / size) - 0.01168 * cos(6. * PI * n / size);
            }
        },
        WELCH {
            @Override
            protected double calculate(int n, int size) {
                double value = ((2. * n) / size - 1);
                return 1 - value * value;
            }
        };

        protected double calculate(int n, int size) {
            return 1;
        }
    }

    private double[] window;

    public SmoothWindow(Type type, int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Illegal window size");
        }

        if (type != null) {
            window = new double[size];
            for (int n = 0; n < size; n++) {
                window[n] = type.calculate(n, size);
            }
        }
    }

    /**
     * Applies smooth window to data
     *
     * @param data original data
     * @return smoothed data
     */
    public double[] apply(double[] data) {
        if (window == null) {
            return data;
        }

        if (data.length != window.length) {
            throw new IllegalArgumentException("Illegal source data");
        }

        double[] result = new double[data.length];
        for (int n = 0; n < data.length; n++) {
            result[n] = data[n] * window[n];
        }
        return result;
    }
}