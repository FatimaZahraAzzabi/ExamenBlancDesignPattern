package net.fz.decorator;

import net.fz.core.Connection;
import net.fz.core.Layer;

public class WeightDecayDecorator extends LayerDecorator {

    private final double lambda;

    public WeightDecayDecorator(Layer wrapped, double lambda) {
        super(wrapped);
        if (!(lambda >= 0 && lambda < 1)) {
            throw new IllegalArgumentException("lambda doit être dans [0, 1[");
        }
        this.lambda = lambda;
    }

    @Override
    public void updateWeights(double rate) {
        super.updateWeights(rate);
        neurons().forEach(n -> {
            for (Connection c : n.incoming()) {
                c.setWeight(c.weight() * (1 - rate * lambda));
            }
        });
    }
}
