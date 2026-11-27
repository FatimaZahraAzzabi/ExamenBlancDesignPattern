package net.fz.core;

import net.fz.activation.ActivationFunction;

public final class LayerFactory {

    private LayerFactory() { }

    static Layer create(LayerType type, int index, int size,
                        ActivationFunction activation, double bias) {
        return switch (type) {
            case INPUT -> new InputLayer(size);
            case HIDDEN -> new HiddenLayer("h" + index + "_", size, activation, bias);
            case OUTPUT -> new OutputLayer(size, activation, bias);
        };
    }
}
