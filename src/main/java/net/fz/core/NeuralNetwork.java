package net.fz.core;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.UnaryOperator;
import net.fz.observer.NetworkObserver;
import net.fz.observer.StateChangeEvent;
import net.fz.security.Role;
import net.fz.security.Secured;

public class NeuralNetwork {

    private final List<Layer> layers;
    private final List<NetworkObserver> observers = new CopyOnWriteArrayList<>();
    private NetworkState state = new ConstructionState();
    private double lastError = Double.NaN;
    private int trainedEpochs;

    NeuralNetwork(List<Layer> layers) {
        this.layers = new ArrayList<>(layers);
    }

    // ----- Opérations déléguées à l'état courant -----

    @Secured(Role.ADMIN)
    public void train(List<TrainingSample> data, int epochs, double learningRate) {
        validate(data, epochs, learningRate);
        state.train(this, data, epochs, learningRate);
    }

    @Secured(Role.ADMIN)
    public void fit() {
        state.fit(this);
    }

    @Secured({Role.ADMIN, Role.USER})
    public double[] predict(double[] input) {
        return state.predict(this, input);
    }

    // ----- Configuration -----

    /** DECORATOR : enveloppe une couche pour lui ajouter un comportement à l'exécution. */
    @Secured(Role.ADMIN)
    public void decorate(int layerIndex, UnaryOperator<Layer> decorator) {
        state.checkModifiable("decorate");
        layers.set(layerIndex, decorator.apply(layers.get(layerIndex)));
    }

    @Secured(Role.ADMIN)
    public void setWeight(int layerIndex, int neuron, int sourceNeuron, double weight) {
        state.checkModifiable("setWeight");
        layers.get(layerIndex).neurons().get(neuron).incoming().get(sourceNeuron)
                .setWeight(weight);
    }

    @Secured(Role.ADMIN)
    public void setBias(int layerIndex, int neuron, double bias) {
        state.checkModifiable("setBias");
        if (layerIndex == 0) {
            throw new IllegalArgumentException("La couche d'entrée n'a pas de biais réglable");
        }
        layers.get(layerIndex).neurons().get(neuron).setBias(bias);
    }

    // ----- Observer -----

    public void addObserver(NetworkObserver observer) { observers.add(observer); }
    public void removeObserver(NetworkObserver observer) { observers.remove(observer); }

    void changeState(NetworkState next) {
        NetworkStatus previous = state.status();
        state = next;
        StateChangeEvent event = new StateChangeEvent(
                previous, next.status(), trainedEpochs, lastError);
        observers.forEach(o -> o.onStateChanged(this, event));
    }


    void runTraining(List<TrainingSample> data, int epochs, double learningRate) {
        NetworkMemento backup = createMemento();
        int previousEpochs = trainedEpochs;
        double previousError = lastError;
        try {
            for (int epoch = 0; epoch < epochs; epoch++) {
                double error = 0;
                for (TrainingSample sample : data) {
                    double[] output = propagate(sample.input(), true);
                    error += squaredError(output, sample.target());
                    for (int l = layers.size() - 1; l > 0; l--) {
                        layers.get(l).backward(sample.target());
                    }
                    layers.forEach(layer -> layer.updateWeights(learningRate));
                }
                lastError = error / data.size();
                if (!Double.isFinite(lastError)) {
                    throw new ArithmeticException("Divergence à l'époque " + epoch);
                }
                trainedEpochs++;
            }
            changeState(new TrainedState());
        } catch (RuntimeException e) {
            restoreParameters(backup);          // les anciens poids sont rétablis
            trainedEpochs = previousEpochs;
            lastError = previousError;
            changeState(new ConstructionState());
            throw e;
        }
    }

    double[] propagate(double[] input, boolean training) {
        requireSize(input, layers.get(0).neurons().size(), "entrée");
        List<Neuron> entry = layers.get(0).neurons();
        for (int i = 0; i < input.length; i++) {
            entry.get(i).inject(input[i]);
        }
        layers.forEach(layer -> layer.forward(training));
        return layers.get(layers.size() - 1).neurons().stream()
                .mapToDouble(Neuron::output).toArray();
    }

    private static double squaredError(double[] output, double[] target) {
        double sum = 0;
        for (int i = 0; i < output.length; i++) {
            sum += Math.pow(output[i] - target[i], 2);
        }
        return sum / output.length;
    }

    private void validate(List<TrainingSample> data, int epochs, double rate) {
        if (data == null || data.isEmpty() || epochs <= 0 || !(rate > 0)) {
            throw new IllegalArgumentException("Paramètres d'apprentissage invalides");
        }
        int in = layers.get(0).neurons().size();
        int out = layers.get(layers.size() - 1).neurons().size();
        for (TrainingSample s : data) {
            requireSize(s.input(), in, "entrée");
            requireSize(s.target(), out, "cible");
        }
    }

    private static void requireSize(double[] vector, int size, String what) {
        if (vector == null || vector.length != size) {
            throw new IllegalArgumentException("Vecteur " + what + " : taille " + size + " attendue");
        }
        for (double v : vector) {
            if (!Double.isFinite(v)) {
                throw new IllegalArgumentException("Vecteur " + what + " : valeur non finie");
            }
        }
    }

    // ----- Memento -----

    public NetworkMemento createMemento() {
        List<Double> values = new ArrayList<>();
        for (Layer layer : layers.subList(1, layers.size())) {
            for (Neuron n : layer.neurons()) {
                values.add(n.bias());
                n.incoming().forEach(c -> values.add(c.weight()));
            }
        }
        return new NetworkMemento(values);
    }

    @Secured(Role.ADMIN)
    public void restore(NetworkMemento memento) {
        if (status() == NetworkStatus.TRAINING) {
            throw new IllegalStateException("Restauration impossible pendant l'apprentissage");
        }
        restoreParameters(memento);
    }

    private void restoreParameters(NetworkMemento memento) {
        var values = memento.parameters().iterator();
        for (Layer layer : layers.subList(1, layers.size())) {
            for (Neuron n : layer.neurons()) {
                n.setBias(values.next());
                n.incoming().forEach(c -> c.setWeight(values.next()));
            }
        }
    }

    // ----- Consultation -----

    public NetworkStatus status() { return state.status(); }
    public double lastError() { return lastError; }
    public int trainedEpochs() { return trainedEpochs; }
    public int layerCount() { return layers.size(); }

    public int neuronCount() {
        return layers.stream().mapToInt(l -> l.neurons().size()).sum();
    }

    public int connectionCount() {
        return layers.stream().flatMap(l -> l.neurons().stream())
                .mapToInt(n -> n.incoming().size()).sum();
    }

    public String describe() {
        return String.join(" -> ", layers.stream().map(Layer::describe).toList());
    }
}
