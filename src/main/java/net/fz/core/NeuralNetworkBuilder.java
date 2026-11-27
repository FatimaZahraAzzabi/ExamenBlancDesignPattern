package net.fz.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fz.activation.ActivationFunction;
import net.fz.activation.Identity;

public class NeuralNetworkBuilder {

    private record Spec(LayerType type, int size, ActivationFunction activation) { }

    private final List<Spec> specs = new ArrayList<>();
    private long seed = 42;

    public NeuralNetworkBuilder input(int size) {
        if (!specs.isEmpty()) {
            throw new IllegalStateException("La couche d'entrée doit être la première, et unique");
        }
        specs.add(new Spec(LayerType.INPUT, size, new Identity()));
        return this;
    }

    public NeuralNetworkBuilder hidden(int size, ActivationFunction activation) {
        requireOpen();
        specs.add(new Spec(LayerType.HIDDEN, size, activation));
        return this;
    }

    public NeuralNetworkBuilder output(int size, ActivationFunction activation) {
        requireOpen();
        specs.add(new Spec(LayerType.OUTPUT, size, activation));
        return this;
    }

    public NeuralNetworkBuilder seed(long seed) {
        this.seed = seed;
        return this;
    }

    public NeuralNetwork build() {
        if (specs.isEmpty() || specs.get(specs.size() - 1).type() != LayerType.OUTPUT) {
            throw new IllegalStateException("Il faut une couche d'entrée et une couche de sortie");
        }
        Random random = new Random(seed);
        List<Layer> layers = new ArrayList<>();
        for (int i = 0; i < specs.size(); i++) {
            Spec spec = specs.get(i);
            Layer layer = LayerFactory.create(spec.type(), i, spec.size(),
                    spec.activation(), random.nextDouble() - 0.5);
            if (i > 0) {
                for (Neuron to : layer.neurons()) {
                    for (Neuron from : layers.get(i - 1).neurons()) {
                        Neuron.connect(from, to, random.nextDouble());
                    }
                }
            }
            layers.add(layer);
        }
        return new NeuralNetwork(layers);
    }

    private void requireOpen() {
        if (specs.isEmpty() || specs.get(specs.size() - 1).type() == LayerType.OUTPUT) {
            throw new IllegalStateException("Ordre attendu : entrée, couches cachées, sortie");
        }
    }
}
