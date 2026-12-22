package sim;

import domainLogic.Geschaeftslogik;
import kuchen.Kuchen;

import java.util.List;

public class StatusMonitor implements Runnable {
    private final Geschaeftslogik g;
    private final long intervallMs;

    public StatusMonitor(Geschaeftslogik g, long intervallMs) {
        this.g = g;
        this.intervallMs = intervallMs;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(intervallMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            List<Kuchen> liste = g.eingelagerteKuchen(null);
            System.out.println("[Monitor] Aktuelle Anzahl Kuchen: " + liste.size() + "/" + g.getMaxCapacity());
            System.out.println("[Monitor] Vorhandene Allergene: " + g.getAllergene(true));
        }
    }
}