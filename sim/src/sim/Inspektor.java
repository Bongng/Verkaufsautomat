package sim;

import domainLogic.Geschaeftslogik;
import domainLogic.KuchenAbstract;
import kuchen.Kuchen;

import java.util.List;
import java.util.Random;

public class Inspektor implements Runnable {
    private final Geschaeftslogik g;
    private final String name;
    private final Random random = new Random();

    public Inspektor(Geschaeftslogik g, String name) {
        this.g = g;
        this.name = name;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            synchronized (g) {
                if (g.getMaxCapacity() <= 0) {
                    return;
                }
                List<Kuchen> liste = g.eingelagerteKuchen(null);
                if (!liste.isEmpty()) {
                    Kuchen k = liste.get(random.nextInt(liste.size()));
                    if (k instanceof KuchenAbstract ka) {
                        g.setInspektionsdatum(ka.getFachnummer());
                        System.out.println("[" + name + "] Inspiziert: Fach " + ka.getFachnummer());
                    }
                }
            }
        }
    }
}