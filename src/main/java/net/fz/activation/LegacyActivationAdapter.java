package net.fz.activation;

import java.util.Objects;

public class LegacyActivationAdapter implements ActivationFunction {

    private static final float H = 1e-2f;

    private final LegacyActivation legacy;

    public LegacyActivationAdapter(LegacyActivation legacy) {
        this.legacy = Objects.requireNonNull(legacy);
    }

    @Override
    public double activate(double s, double[] layerSums) {
        return legacy.calculer((float) s);
    }

    @Override
    public double derivative(double s) {
        float x = (float) s;
        float plus = x + H;
        float minus = x - H;
        return (legacy.calculer(plus) - legacy.calculer(minus)) / (double) (plus - minus);
    }

    @Override
    public String name() {
        return "Adapter(" + legacy.getClass().getSimpleName() + ")";
    }
}
