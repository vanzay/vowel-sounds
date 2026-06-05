package org.astu.neural;

import org.astu.dataset.Dataset;
import org.astu.util.ProgressObserver;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Riedmiller modification for back propagation NN
 *
 * @author ivan
 */
public class RiedmillerNeuralNet extends BackPropagationNeuralNet implements Serializable {

    // Riedmiller algorithm constants
    private static final double INC_DELTA = 1.2;
    private static final double DEC_DELTA = 0.5;
    private static final double MAX_DELTA = 50.0;

    public RiedmillerNeuralNet(int... layerSizes) {
        super(layerSizes);
    }

    /**
     * Riedmiller modification
     */
    private void correctWeights() {
        for (int i = 0; i < layers.length - 1; i++) {
            for (Neuron neuron : layers[i].neurons()) {
                for (Link link : neuron.links) {
                    link.Ew = getNumberSign(link.Ew);

                    double mult = link.Ew * link.sign;
                    if (mult > 0) {
                        link.delta *= INC_DELTA;
                    } else if (mult < 0) {
                        link.delta *= DEC_DELTA;
                    }

                    link.delta = Math.min(link.delta, MAX_DELTA);
                    link.weight -= link.delta * link.Ew;

                    // saving signs from the current step and cleaning up for the next one
                    link.sign = getNumberSign(link.Ew);
                    link.Ew = 0;
                }
            }
        }
    }

    private void initSigns() {
        for (int i = 0; i < layers.length - 1; i++) {
            for (Neuron neuron : layers[i].neurons()) {
                for (Link link : neuron.links) {
                    link.sign = getNumberSign(link.Ew);
                }
            }
        }
    }

    @Override
    public void train(Dataset dataset, ProgressObserver observer) {
        long time = System.currentTimeMillis();

        observer.setMaximum(getEpochs());
        observer.setValue(0);

        setReport(new TrainingReport());

        prepare();

        // learning loop
        for (int epoch = 0; epoch < getEpochs(); epoch++) {
            final List<Double> errors = new ArrayList<>();

            int dataCount = dataset.forEachItem(item -> {
                forward(item.data());
                backward(item.target());
                errors.add(calculateError());
            });

            if (epoch == 0) {
                // for the first iteration signs from prev step are the same as at the current step
                initSigns();
            }

            correctWeights();

            double error = errors.stream().mapToDouble(Double::doubleValue).sum() / dataCount;
            getReport().addError(error);

            observer.setValue(epoch);

            if (Math.abs(error) <= getEpsilon()) {
                break;
            }
        }

        getReport().setTime(System.currentTimeMillis() - time);
        setTrained(true);
    }

    private static byte getNumberSign(double x) {
        if (x < 0) {
            return -1;
        } else if (x > 0) {
            return 1;
        }
        return 0;
    }
}
