package net.fz.decorator;

import java.util.DoubleSummaryStatistics;
import net.fz.core.Layer;

public class MonitoringDecorator extends LayerDecorator {

    private final DoubleSummaryStatistics statistics = new DoubleSummaryStatistics();

    public MonitoringDecorator(Layer wrapped) {
        super(wrapped);
    }

    @Override
    public void forward(boolean training) {
        super.forward(training);
        neurons().forEach(n -> statistics.accept(n.output()));
    }

    public DoubleSummaryStatistics statistics() {
        return statistics;
    }
}
