package net.fz.core;

import java.util.List;

class ConstructionState extends NetworkState {

    @Override NetworkStatus status() { return NetworkStatus.CONSTRUCTION; }

    @Override
    void train(NeuralNetwork net, List<TrainingSample> data, int epochs, double rate) {
        net.changeState(new TrainingState());
        net.runTraining(data, epochs, rate);
    }

    /** Passage direct à l'état d'exécution, avec les poids courants. */
    @Override
    void fit(NeuralNetwork net) {
        net.changeState(new TrainedState());
    }

    @Override void checkModifiable(String operation) { /* autorisé */ }
}
