package net.fz.activation;

public class Identity implements ActivationFunction {
    @Override public double activate(double s, double[] layerSums) { return s; }
    @Override public double derivative(double s) { return 1.0; }
    @Override public String name() { return "Identity"; }
}
