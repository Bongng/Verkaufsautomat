package cli;

import domainLogic.Geschaeftslogik;

public class KapazitaetsBeobachter implements Runnable {
    private final Geschaeftslogik g;

    public KapazitaetsBeobachter(Geschaeftslogik g) {
        this.g = g;
    }

    @Override
    public void run() {
        int max = g.getMaxCapacity();
        if (max == 0) {
            return;
        }
        int aktuell = g.eingelagerteKuchen(null).size();
        double auslastung = (double) aktuell / max;
        if (auslastung > 0.9) {
            System.out.println("WARNUNG: Mehr als 90% der Kapazität erreicht (" + aktuell + "/" + max + ")!");
        }
    }
}