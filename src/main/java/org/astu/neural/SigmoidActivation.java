package org.astu.neural;

import java.io.Serializable;

/**
 *
 * @author ivan
 */
public class SigmoidActivation implements Activation, Serializable {

    @Override
    public double doActivation(double value, double alpha) {
        return 1. / (1. + Math.exp(-alpha * value));
    }

    @Override
    public double doDerivative(double value, double alpha) {
        return alpha * value * (1 - value);
    }
}
