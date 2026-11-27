package net.fz.core;


import java.util.List;

public interface Layer {

    LayerType type();

    List<Neuron> neurons();

    void forward(boolean training);

    void backward(double[] targets);

    void updateWeights(double learningRate);

    default String describe() {
        return type() + "(" + neurons().size() + " neurones, "
                + neurons().get(0).activation().name() + ")";
    }
}
