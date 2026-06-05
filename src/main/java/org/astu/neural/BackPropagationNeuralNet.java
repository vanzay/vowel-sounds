package org.astu.neural;

import java.io.Serializable;
import java.util.Random;

/**
 * Back propagation NN
 *
 * @author ivan
 */
public abstract class BackPropagationNeuralNet extends NeuralNet implements Serializable {

    private static final Random RANDOM = new Random();

    private final Activation activation = new SigmoidActivation();
    private double alpha = 1;           // learning coefficient
    Layer[] layers;

    /**
     *
     * @param layerSizes layer sizes
     */
    public BackPropagationNeuralNet(int... layerSizes) {
        if (layerSizes.length < 3) {
            throw new IllegalArgumentException("Number of layers must be >= 3");
        }

        layers = new Layer[layerSizes.length];
        for (int i = 0; i < layerSizes.length; i++) {
            layers[i] = new Layer(layerSizes[i]);
        }

        for (int i = 0; i < layerSizes.length - 1; i++) {
            initLinks(layers[i], layers[i + 1]);
        }
    }

    private void initLinks(Layer fromLayer, Layer toLayer) {
        int toLayerSize = toLayer.neurons().length;
        for (Neuron neuron : fromLayer.neurons()) {
            neuron.links = new Link[toLayerSize];
            for (int i = 0; i < toLayerSize; i++) {
                neuron.links[i] = new Link();
            }
        }
    }

    protected void prepare() {
        for (int i = 0; i < layers.length - 1; i++) {
            for (Neuron neuron : layers[i].neurons()) {
                for (Link link : neuron.links) {
                    link.weight = getRandomWeight();
                    link.delta = 0.1;
                    link.Ew = 0;
                }
            }
        }
    }

    protected void forward(double[] data) {
        for (int i = 0; i < layers[0].neurons().length; i++) {
            // there's no activation on the first layer
            Neuron neuron = layers[0].neurons()[i];
            neuron.in = data[i];
            neuron.out = data[i];
        }

        for (int i = 1; i < layers.length; i++) {
            Neuron[] neurons = layers[i].neurons();
            for (int j = 0; j < neurons.length; j++) {
                Neuron neuron = neurons[j];
                neuron.in = calcNeuronIn(j, layers[i - 1]);
                neuron.out = activation.doActivation(neuron.in, alpha);
            }
        }
    }

    private double calcNeuronIn(int currNeuronIndex, Layer prevLayer) {
        double in = 0;
        for (Neuron neuron : prevLayer.neurons()) {
            in += neuron.links[currNeuronIndex].weight * neuron.out;
        }
        return in;
    }

    /**
     * Backward propagation
     *
     * @param target index of element for learning target
     */
    protected void backward(int target) {
        // last layer
        Neuron[] lastLayerNeurons = layers[layers.length - 1].neurons();
        for (int i = 0; i < lastLayerNeurons.length; i++) {
            Neuron neuron = lastLayerNeurons[i];
            neuron.Ey = neuron.out - (target == i ? 1 : 0);
            neuron.Ex = neuron.Ey * activation.doDerivative(neuron.out, alpha);
        }

        // rest layers
        for (int i = layers.length - 2; i >= 0; i--) {
            Neuron[] fromLayerNeurons = layers[i].neurons();
            Neuron[] toLayerNeurons = layers[i + 1].neurons();
            // weight error
            for (Neuron neuron : fromLayerNeurons) {
                for (int j = 0; j < toLayerNeurons.length; j++) {
                    neuron.links[j].Ew += toLayerNeurons[j].Ex * neuron.out;
                }
            }
            // out error
            for (Neuron neuron : fromLayerNeurons) {
                neuron.Ey = 0;
                for (int j = 0; j < toLayerNeurons.length; j++) {
                    neuron.Ey += toLayerNeurons[j].Ex * neuron.links[j].weight;
                }
            }
            // int error
            for (Neuron neuron : fromLayerNeurons) {
                neuron.Ex = neuron.Ey * activation.doDerivative(neuron.out, alpha);
            }
        }
    }

    protected double calculateError() {
        double error = 0;
        for (Neuron neuron : layers[layers.length - 1].neurons()) {
            error += neuron.Ey * neuron.Ey;
        }
        return error / 2;
    }

    @Override
    public int recognize(double[] data) {
        forward(data);

        // searching for the index of neuron with maximum output
        int result = 0;
        Neuron[] lastLayerNeurons = layers[layers.length - 1].neurons();
        double max = lastLayerNeurons[0].out;
        for (int i = 1; i < lastLayerNeurons.length; i++) {
            Neuron neuron = lastLayerNeurons[i];
            if (neuron.out > max) {
                max = neuron.out;
                result = i;
            }
        }

        return result;
    }

    public void setAlpha(double alpha) {
        this.alpha = alpha;
    }

    public double getAlpha() {
        return alpha;
    }

    private static double getRandomWeight() {
        return RANDOM.nextInt(200) / 100. - 1;  // [-1,00 .. 1,00]
    }
}
