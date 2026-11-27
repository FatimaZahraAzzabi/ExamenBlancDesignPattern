package net.fz;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.StreamHandler;
import java.util.logging.LogRecord;
import net.fz.activation.*;
import net.fz.core.*;
import net.fz.decorator.*;
import net.fz.observer.Dashboard;
import net.fz.security.AuthenticationService;
import net.fz.security.Role;
import net.fz.security.SecurityContext;

public class Main {

    public static void main(String[] args) {
        configureLogging();

        AuthenticationService auth = new AuthenticationService();
        auth.register("admin", "admin123".toCharArray(), Role.ADMIN);
        auth.register("etudiant", "etu123".toCharArray(), Role.USER);

        NeuralNetwork net = new NeuralNetworkBuilder()
                .input(3)
                .hidden(5, new LegacyActivationAdapter(new LegacyTanh())) // ADAPTER
                .output(2, new Sigmoid())
                .seed(42)
                .build();
        net.addObserver(new Dashboard(System.out));

        title("1. Sécurité : appel sans authentification");
        attempt(() -> net.fit());

        auth.login("admin", "admin123".toCharArray());

        title("2. State : predict avant l'entraînement");
        attempt(() -> net.predict(new double[]{1, 1, 0}));

        title("3. Decorator : fonctionnalités ajoutées à la couche cachée");
        net.decorate(1, MonitoringDecorator::new);
        net.decorate(1, layer -> new WeightDecayDecorator(layer, 0.00001));
        System.out.println(net.describe());

        title("4. Entraînement (y0 = x0 ET x1 ; y1 = x1 OU x2)");
        List<TrainingSample> data = dataset();
        net.train(data, 5000, 0.5);

        title("5. Prédictions");
        for (TrainingSample s : data) {
            System.out.printf(Locale.ROOT, "x=%s attendu=%s prédit=%s%n",
                    Arrays.toString(s.input()), Arrays.toString(s.target()),
                    format(quietly(() -> net.predict(s.input()))));
        }

        title("6. Sécurité : un USER peut prédire mais pas entraîner");
        auth.login("etudiant", "etu123".toCharArray());
        System.out.println("predict : " + format(net.predict(new double[]{1, 1, 0})));
        attempt(() -> net.train(data, 1, 0.1));

        title("7. SoftMax en sortie : problème de la majorité");
        auth.login("admin", "admin123".toCharArray());
        NeuralNetwork classifier = new NeuralNetworkBuilder()
                .input(3)
                .hidden(5, new LegacyActivationAdapter(new LegacyTanh()))
                .output(2, new SoftMax())
                .seed(7)
                .build();
        classifier.addObserver(new Dashboard(System.out));
        classifier.train(majority(), 3000, 0.2);
        System.out.println(classifier.describe());
        System.out.println("(1,1,0) -> " + format(classifier.predict(new double[]{1, 1, 0})));
        System.out.println("(0,0,1) -> " + format(classifier.predict(new double[]{0, 0, 1})));

        title("8. fit : de CONSTRUCTION à l'exécution, avec des poids fixés à la main");
        NeuralNetwork manual = new NeuralNetworkBuilder()
                .input(2).output(1, new Identity()).build();
        manual.addObserver(new Dashboard(System.out));
        manual.setWeight(1, 0, 0, 0.5);
        manual.setWeight(1, 0, 1, 0.25);
        manual.setBias(1, 0, 1.0);
        manual.fit();
        System.out.println("S = 2*0.5 + 4*0.25 + 1 = " + manual.predict(new double[]{2, 4})[0]);

        tests(auth);
        SecurityContext.logout();
    }

    // ---------- Tests complémentaires ----------

    private static void tests(AuthenticationService auth) {
        Logger trace = Logger.getLogger("neural.trace");
        trace.setLevel(Level.WARNING); // on masque les traces pour lire les résultats
        double[] x = {1, 0, 1};

        title("9. Valeurs refusées");
        NeuralNetwork net = network();
        check("poids 1.5 refusé", fails(() -> net.setWeight(1, 0, 0, 1.5)));
        check("SoftMax refusée en couche cachée", fails(() -> new NeuralNetworkBuilder()
                .input(2).hidden(2, new SoftMax()).output(1, new Sigmoid()).build()));
        net.fit();
        check("entrée de mauvaise taille refusée", fails(() -> net.predict(new double[]{1})));
        check("second fit refusé", fails(net::fit));

        title("10. Aucune prédiction pendant l'apprentissage");
        NeuralNetwork locked = network();
        locked.addObserver((source, event) -> {
            if (event.current() == NetworkStatus.TRAINING) {
                check("predict refusé en TRAINING", fails(() -> source.predict(x)));
            }
        });
        locked.train(dataset(), 1, 0.5);

        title("11. Decorator : le dropout n'agit pas sur predict");
        NeuralNetwork plain = network();
        NeuralNetwork dropped = network();
        dropped.decorate(1, layer -> new DropoutDecorator(layer, 0.5, 1));
        plain.fit();
        dropped.fit();
        check("mêmes sorties", Arrays.equals(plain.predict(x), dropped.predict(x)));

        title("12. Memento : sauvegarde et restauration des poids");
        double[] before = plain.predict(x);
        NetworkMemento saved = plain.createMemento();
        plain.train(dataset(), 50, 0.5);
        check("l'entraînement change la sortie", !Arrays.equals(before, plain.predict(x)));
        plain.restore(saved);
        check("restore rétablit la sortie", Arrays.equals(before, plain.predict(x)));

        title("13. Échec pendant l'apprentissage : retour en CONSTRUCTION");
        NeuralNetwork broken = network();
        broken.decorate(1, layer -> new LayerDecorator(layer) {
            @Override public void updateWeights(double rate) {
                throw new ArithmeticException("panne simulée");
            }
        });
        check("l'erreur est signalée", fails(() -> broken.train(dataset(), 5, 0.5)));
        check("état CONSTRUCTION", broken.status() == NetworkStatus.CONSTRUCTION);

        title("14. Limite : avec des poids positifs, XOR est impossible");
        NeuralNetwork xor = new NeuralNetworkBuilder().input(2)
                .hidden(4, new LegacyActivationAdapter(new LegacyTanh()))
                .output(1, new Sigmoid()).build();
        xor.train(List.of(
                new TrainingSample(new double[]{0, 0}, new double[]{0}),
                new TrainingSample(new double[]{0, 1}, new double[]{1}),
                new TrainingSample(new double[]{1, 0}, new double[]{1}),
                new TrainingSample(new double[]{1, 1}, new double[]{0})), 3000, 0.2);
        check("erreur supérieure à 0.16", xor.lastError() > 0.16);

        title("15. Sécurité : mauvais mot de passe, puis aucun utilisateur");
        check("mot de passe refusé",
                fails(() -> auth.login("admin", "faux".toCharArray())));
        check("predict refusé sans connexion", fails(() -> net.predict(x)));

        title("16. Journalisation : le mot de passe est masqué");
        trace.setLevel(Level.FINE);
        auth.login("admin", "admin123".toCharArray());
        trace.setLevel(Level.INFO);
    }

    private static NeuralNetwork network() {
        return new NeuralNetworkBuilder().input(3)
                .hidden(5, new LegacyActivationAdapter(new LegacyTanh()))
                .output(2, new Sigmoid()).build();
    }

    private static boolean fails(Runnable action) {
        try {
            action.run();
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "[OK]    " : "[ECHEC] ") + label);
    }

    /** Les 8 combinaisons binaires de trois entrées. */
    static List<TrainingSample> dataset() {
        List<TrainingSample> data = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            int a = (i >> 2) & 1, b = (i >> 1) & 1, c = i & 1;
            data.add(new TrainingSample(new double[]{a, b, c},
                    new double[]{a & b, b | c}));
        }
        return data;
    }

    /** Deux classes : au moins deux entrées à 1, ou non. */
    static List<TrainingSample> majority() {
        return dataset().stream().map(s -> {
            boolean major = Arrays.stream(s.input()).sum() >= 2;
            return new TrainingSample(s.input(),
                    major ? new double[]{1, 0} : new double[]{0, 1});
        }).toList();
    }

    private static <T> T quietly(java.util.function.Supplier<T> action) {
        Logger trace = Logger.getLogger("neural.trace");
        Level previous = trace.getLevel();
        trace.setLevel(Level.WARNING);
        try {
            return action.get();
        } finally {
            trace.setLevel(previous);
        }
    }

    private static void attempt(Runnable action) {
        try {
            action.run();
        } catch (SecurityException | IllegalStateException e) {
            System.out.println("Refusé (" + e.getClass().getSimpleName() + ") : " + e.getMessage());
        }
    }

    private static void title(String text) {
        System.out.println("\n=== " + text + " ===");
    }

    private static String format(double[] v) {
        return String.join(", ", Arrays.stream(v)
                .mapToObj(d -> String.format(Locale.ROOT, "%.3f", d)).toList());
    }

    private static void configureLogging() {
        Logger trace = Logger.getLogger("neural.trace");
        trace.setUseParentHandlers(false);
        trace.setLevel(Level.INFO); // Level.FINE pour tracer toutes les méthodes
        StreamHandler handler = new StreamHandler(System.out, new SimpleFormatter() {
            @Override public String format(LogRecord r) {
                return "[LOG] " + r.getMessage() + System.lineSeparator();
            }
        }) {
            @Override public synchronized void publish(LogRecord r) {
                super.publish(r);
                flush();
            }
        };
        handler.setLevel(Level.ALL);
        trace.addHandler(handler);
    }
}
