package net.fz.core;

import java.util.List;

abstract class NetworkState {

    abstract NetworkStatus status();

    void train(NeuralNetwork net, List<TrainingSample> data, int epochs, double rate) {
        throw refused("train");
    }

    void fit(NeuralNetwork net) {
        throw refused("fit");
    }

    double[] predict(NeuralNetwork net, double[] input) {
        throw refused("predict");
    }

    void checkModifiable(String operation) {
        throw refused(operation);
    }

    private IllegalStateException refused(String operation) {
        return new IllegalStateException(
                "Opération '" + operation + "' interdite dans l'état " + status());
    }
}
