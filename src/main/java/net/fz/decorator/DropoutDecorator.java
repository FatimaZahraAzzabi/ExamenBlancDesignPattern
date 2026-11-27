package net.fz.decorator;

import java.util.Random;
import net.fz.core.Layer;
import net.fz.core.LayerType;

public class DropoutDecorator extends LayerDecorator {

    private final double rate;
    private final Random random;

    public DropoutDecorator(Layer wrapped, double rate, long seed) {
        super(wrapped);
        if (!(rate >= 0 && rate < 1)) {
            throw new IllegalArgumentException("Le taux doit être dans [0, 1[");
        }
        if (wrapped.type() == LayerType.OUTPUT) {
            throw new IllegalArgumentException("Pas de dropout sur la couche de sortie");
        }
        this.rate = rate;
        this.random = new Random(seed);
    }

    @Override
    public void forward(boolean training) {
        super.forward(training);
        if (training) {
            // « inverted dropout » : les neurones conservés sont amplifiés.
            neurons().forEach(n ->
                    n.scaleOutput(random.nextDouble() < rate ? 0 : 1 / (1 - rate)));
        }
    }
}
