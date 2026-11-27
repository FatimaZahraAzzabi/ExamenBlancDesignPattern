package net.fz.core;

import java.util.List;

public final class NetworkMemento {

    private final List<Double> parameters;

    NetworkMemento(List<Double> parameters) {
        this.parameters = List.copyOf(parameters);
    }

    List<Double> parameters() {
        return parameters;
    }
}
