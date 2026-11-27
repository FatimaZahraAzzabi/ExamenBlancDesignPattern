package net.fz.decorator;

import java.util.List;
import net.fz.core.Layer;
import net.fz.core.LayerType;
import net.fz.core.Neuron;

public abstract class LayerDecorator implements Layer {

    protected final Layer wrapped;

    protected LayerDecorator(Layer wrapped) {
        this.wrapped = wrapped;
    }

    @Override public LayerType type() { return wrapped.type(); }
    @Override public List<Neuron> neurons() { return wrapped.neurons(); }
    @Override public void forward(boolean training) { wrapped.forward(training); }
    @Override public void backward(double[] targets) { wrapped.backward(targets); }
    @Override public void updateWeights(double rate) { wrapped.updateWeights(rate); }

    @Override
    public String describe() {
        return getClass().getSimpleName().replace("Decorator", "") + "[" + wrapped.describe() + "]";
    }
}
