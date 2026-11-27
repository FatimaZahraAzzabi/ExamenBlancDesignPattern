package net.fz.activation;

public interface ActivationFunction {

    double activate(double s, double[] layerSums);

    double derivative(double s);

    default double outputDelta(double s, double output, double target) {
        return (output - target) * derivative(s);
    }

    default boolean isLayerWide() {
        return false;
    }

    String name();
}
