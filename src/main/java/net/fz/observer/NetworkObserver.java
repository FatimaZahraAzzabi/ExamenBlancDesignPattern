package net.fz.observer;

import net.fz.core.NeuralNetwork;

public interface NetworkObserver {
    void onStateChanged(NeuralNetwork source, StateChangeEvent event);
}
