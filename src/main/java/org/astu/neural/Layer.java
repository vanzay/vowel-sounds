package org.astu.neural;

import java.io.Serializable;

/**
 * NN layer
 *
 * @author ivan
 */
record Layer(Neuron[] neurons) implements Serializable {

    Layer(int size) {
        this(new Neuron[size]);
        for (int i = 0; i < size; i++) {
            this.neurons[i] = new Neuron();
        }
    }
}
