package sim;

import domainLogic.Geschaeftslogik;
import domainLogic.KuchenAbstract;
import kuchen.Kuchen;

import java.util.List;
import java.util.Random;

public class Konsument implements Runnable {
    private final Geschaeftslogik g;
    private final String name;
    private final Random random = new Random();

    public Konsument(Geschaeftslogik g, String name) {
        this.g = g;
        this.name = name;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            List<Kuchen> liste = g.eingelagerteKuchen(null);
            if (liste.isEmpty()) {
                System.out.println("[" + name + "] Automat ist leer, nichts zu löschen.");
                continue;
            }
            Kuchen k = liste.get(random.nextInt(liste.size()));
            if (k instanceof KuchenAbstract ka) {
                try {
                    g.deleteKuchen(ka.getFachnummer());
                    System.out.println("[" + name + "] Gelöscht: Fach " + ka.getFachnummer());
                } catch (IllegalArgumentException e) {
                    System.out.println("[" + name + "] Konnte Fach " + ka.getFachnummer() + " nicht löschen (bereits weg).");
                }
            }
        }
    }
}