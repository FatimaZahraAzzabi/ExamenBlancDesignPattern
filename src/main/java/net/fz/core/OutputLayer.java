package net.fz.core;

import net.fz.activation.ActivationFunction;

public class OutputLayer extends AbstractLayer {

    OutputLayer(int size, ActivationFunction activation, double bias) {
        super("out", size, activation, bias);
    }

    @Override public LayerType type() { return LayerType.OUTPUT; }

    @Override
    public void backward(double[] targets) {
        for (int i = 0; i < targets.length; i++) {
            neurons().get(i).computeOutputDelta(targets[i]);
        }
    }
}
