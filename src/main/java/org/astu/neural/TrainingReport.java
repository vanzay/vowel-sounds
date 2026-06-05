package org.astu.neural;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ivan
 */
public class TrainingReport implements Serializable {
    private final List<Double> errors = new ArrayList<>();
    private long time;

    public Double[] getErrors() {
        return errors.toArray(new Double[0]);
    }

    public void addError(double error) {
        errors.add(error);
    }

    public void setTime(long time) {
        this.time = time;
    }

    public long getTime() {
        return time;
    }
}
