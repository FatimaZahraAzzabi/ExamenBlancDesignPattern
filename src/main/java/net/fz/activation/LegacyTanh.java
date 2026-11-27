package net.fz.activation;

public class LegacyTanh implements LegacyActivation {
    @Override
    public float calculer(float x) {
        return (float) Math.tanh(x);
    }
}