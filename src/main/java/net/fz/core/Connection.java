package net.fz.core;

public class Connection {

    private final Neuron source;
    private final Neuron destination;
    private double weight;

    public Connection(Neuron source, Neuron destination, double weight) {
        this.source = source;
        this.destination = destination;
        setWeight(weight);
    }

    public Neuron source() { return source; }
    public Neuron destination() { return destination; }
    public double weight() { return weight; }

    public void setWeight(double weight) {
        if (!(weight >= 0 && weight <= 1)) {
            throw new IllegalArgumentException("Le poids doit être dans [0, 1] : " + weight);
        }
        this.weight = weight;
    }

    void adjust(double delta) {
        weight = Math.min(1.0, Math.max(0.0, weight + delta));
    }
}

