package net.fz.activation;

public class Sigmoid implements ActivationFunction {
    @Override public double activate(double s, double[] layerSums) { return f(s); }
    @Override public double derivative(double s) { return f(s) * (1 - f(s)); }
    @Override public String name() { return "Sigmoid"; }

    private static double f(double s) { return 1.0 / (1.0 + Math.exp(-s)); }
}
