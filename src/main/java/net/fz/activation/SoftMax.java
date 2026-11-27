package net.fz.activation;

import java.util.Arrays;

public class SoftMax implements ActivationFunction {

    @Override
    public double activate(double s, double[] layerSums) {
        double max = Arrays.stream(layerSums).max().orElse(s);
        double total = Arrays.stream(layerSums).map(v -> Math.exp(v - max)).sum();
        return Math.exp(s - max) / total;
    }

    @Override
    public double derivative(double s) {
        throw new UnsupportedOperationException("SoftMax est réservée à la couche de sortie");
    }

    @Override
    public double outputDelta(double s, double output, double target) {
        return output - target;
    }

    @Override public boolean isLayerWide() { return true; }
    @Override public String name() { return "SoftMax"; }
}
