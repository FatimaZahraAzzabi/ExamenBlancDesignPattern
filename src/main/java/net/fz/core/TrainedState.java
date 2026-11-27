package net.fz.core;

import java.util.List;

class TrainedState extends NetworkState {

    @Override NetworkStatus status() { return NetworkStatus.TRAINED; }

    @Override
    double[] predict(NeuralNetwork net, double[] input) {
        return net.propagate(input, false);
    }

    /** Un réseau entraîné peut être ré-entraîné. */
    @Override
    void train(NeuralNetwork net, List<TrainingSample> data, int epochs, double rate) {
        net.changeState(new TrainingState());
        net.runTraining(data, epochs, rate);
    }

    /** Attacher une fonctionnalité à une couche reste possible. */
    @Override
    void checkModifiable(String operation) {
        if (!operation.equals("decorate")) {
            super.checkModifiable(operation);
        }
    }
}
