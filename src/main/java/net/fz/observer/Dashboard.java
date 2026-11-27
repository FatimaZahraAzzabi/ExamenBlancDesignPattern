package net.fz.observer;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import ma.enset.neural.core.NeuralNetwork;

/** Tableau de bord : conserve l'historique et affiche des statistiques. */
public class Dashboard implements NetworkObserver {

    private final List<StateChangeEvent> history = new ArrayList<>();
    private final PrintStream out;

    public Dashboard(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onStateChanged(NeuralNetwork net, StateChangeEvent e) {
        history.add(e);
        String error = Double.isNaN(e.error()) ? "-" : String.format(Locale.ROOT, "%.5f", e.error());
        out.printf("[Dashboard] %s -> %s | transitions=%d | couches=%d neurones=%d connexions=%d"
                        + " | époques=%d | erreur=%s%n",
                e.previous(), e.current(), history.size(), net.layerCount(),
                net.neuronCount(), net.connectionCount(), e.epochs(), error);
    }

    public List<StateChangeEvent> history() {
        return List.copyOf(history);
    }
}
