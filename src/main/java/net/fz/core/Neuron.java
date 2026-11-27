package net.fz.core;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fz.activation.ActivationFunction;

public class Neuron {

    private final String id;
    private final List<Connection> incoming = new ArrayList<>();
    private final List<Connection> outgoing = new ArrayList<>();
    private ActivationFunction activation;
    private double bias;

    private double injected;   // valeur x_i (neurones d'entrée seulement)
    private double sum;        // S = somme(X_i * W_i) + b
    private double output;
    private double gain = 1.0; // facteur appliqué par un décorateur (ex. Dropout)
    private double delta;      // terme d'erreur (rétropropagation)

    Neuron(String id, ActivationFunction activation, double bias) {
        this.id = id;
        this.activation = activation;
        this.bias = bias;
    }

    static Connection connect(Neuron from, Neuron to, double weight) {
        Connection c = new Connection(from, to, weight);
        from.outgoing.add(c);
        to.incoming.add(c);
        return c;
    }

    double weightedSum() {
        double s = bias;
        for (Connection c : incoming) {
            s += c.source().output * c.weight();
        }
        return s;
    }

    void activate(double s, double[] layerSums) {
        sum = s;
        output = activation.activate(s, layerSums);
        gain = 1.0;
    }

    /** Multiplie la sortie (et le gradient) par un facteur. */
    public void scaleOutput(double factor) {
        gain *= factor;
        output *= factor;
    }

    void computeOutputDelta(double target) {
        delta = activation.outputDelta(sum, output, target) * gain;
    }

    void computeHiddenDelta() {
        double downstream = 0;
        for (Connection c : outgoing) {
            downstream += c.weight() * c.destination().delta;
        }
        delta = activation.derivative(sum) * gain * downstream;
    }

    void learn(double learningRate) {
        for (Connection c : incoming) {
            c.adjust(-learningRate * delta * c.source().output);
        }
        bias -= learningRate * delta;
    }

    void inject(double value) { injected = value; }
    double injected() { return injected; }
    void setBias(double bias) { this.bias = bias; }

    public String id() { return id; }
    public double bias() { return bias; }
    public double output() { return output; }
    public ActivationFunction activation() { return activation; }
    public List<Connection> incoming() { return Collections.unmodifiableList(incoming); }
    public List<Connection> outgoing() { return Collections.unmodifiableList(outgoing); }
}
