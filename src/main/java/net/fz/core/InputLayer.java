package net.fz.core;

import net.fz.activation.Identity;

public class InputLayer extends AbstractLayer {

    InputLayer(int size) {
        super("in", size, new Identity(), 0);
    }

    @Override
    protected double netInput(Neuron neuron) {
        return neuron.injected();
    }

    @Override public LayerType type() { return LayerType.INPUT; }
    @Override public void backward(double[] targets) {  }
    @Override public void updateWeights(double learningRate) {}
}
