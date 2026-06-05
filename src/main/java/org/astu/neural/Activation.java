package org.astu.neural;

/**
 *
 * @author ivan
 */
public interface Activation {
    double doActivation(double value, double alpha);

    double doDerivative(double value, double alpha);
}
