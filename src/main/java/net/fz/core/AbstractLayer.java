package net.fz.core;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fz.activation.ActivationFunction;

public abstract class AbstractLayer implements Layer {

    private final List<Neuron> neurons = new ArrayList<>();

    AbstractLayer(String prefix, int size, ActivationFunction activation, double bias) {
        if (size <= 0) {
            throw new IllegalArgumentException("Une couche doit contenir au moins un neurone");
        }
        for (int i = 0; i < size; i++) {
            neurons.add(new Neuron(prefix + (i + 1), activation, bias));
        }
    }

    @Override
    public final void forward(boolean training) {
        double[] sums = neurons.stream().mapToDouble(this::netInput).toArray();
        for (int i = 0; i < sums.length; i++) {
            neurons.get(i).activate(sums[i], sums);
        }
    }

    protected double netInput(Neuron neuron) {
        return neuron.weightedSum();
    }

    @Override
    public void updateWeights(double learningRate) {
        neurons.forEach(n -> n.learn(learningRate));
    }

    @Override
    public List<Neuron> neurons() {
        return Collections.unmodifiableList(neurons);
    }
}
