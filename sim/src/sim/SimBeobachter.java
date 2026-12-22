package sim;

import domainLogic.Geschaeftslogik;

public class SimBeobachter implements Runnable {
    private final Geschaeftslogik g;

    public SimBeobachter(Geschaeftslogik g) {
        this.g = g;
    }

    @Override
    public void run() {
        int anzahl = g.eingelagerteKuchen(null).size();
        System.out.println("[Beobachter] Änderung an GL. Aktuelle Anzahl Kuchen: " + anzahl + "/" + g.getMaxCapacity());
    }
}