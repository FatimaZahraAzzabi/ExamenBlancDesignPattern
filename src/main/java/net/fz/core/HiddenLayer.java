package net.fz.core;

import net.fz.activation.ActivationFunction;

public class HiddenLayer extends AbstractLayer {

    HiddenLayer(String prefix, int size, ActivationFunction activation, double bias) {
        super(prefix, size, activation, bias);
        if (activation.isLayerWide()) {
            throw new IllegalArgumentException(activation.name() + " est réservée à la sortie");
        }
    }

    @Override public LayerType type() { return LayerType.HIDDEN; }

    @Override
    public void backward(double[] targets) {
        neurons().forEach(Neuron::computeHiddenDelta);
    }
}
