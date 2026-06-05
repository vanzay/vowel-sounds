package org.astu.neural;

import org.astu.util.ProgressObserver;
import org.astu.dataset.Dataset;

import java.io.Serializable;

/**
 * Neural net
 *
 * @author ivan
 */
public abstract class NeuralNet implements Serializable {
    private int epochs = 100;
    private double epsilon = 0.001;     // learning error goal
    private boolean trained;
    private TrainingReport report;

    public abstract void train(Dataset dataset, ProgressObserver observer);

    public abstract int recognize(double[] data);

    public int getEpochs() {
        return epochs;
    }

    public void setEpochs(int epochs) {
        this.epochs = epochs;
    }

    public double getEpsilon() {
        return epsilon;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
    }

    public boolean isTrained() {
        return trained;
    }

    public void setTrained(boolean trained) {
        this.trained = trained;
    }

    public TrainingReport getReport() {
        return report;
    }

    public void setReport(TrainingReport report) {
        this.report = report;
    }
}
