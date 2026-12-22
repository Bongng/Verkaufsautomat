package sim;

import domainLogic.Geschaeftslogik;
import domainLogic.KuchenAbstract;

public class Produzent implements Runnable {
    private final Geschaeftslogik g;
    private final KuchenFactory factory;
    private final String name;

    public Produzent(Geschaeftslogik g, KuchenFactory factory, String name) {
        this.g = g;
        this.factory = factory;
        this.name = name;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            KuchenAbstract k = factory.erzeugeZufaelligenKuchen();
            try {
                g.addKuchen(k);
                System.out.println("[" + name + "] Eingefügt: " + k.getClass().getSimpleName() + " in Fach " + k.getFachnummer());
            } catch (IllegalStateException e) {
                System.out.println("[" + name + "] Einfügen fehlgeschlagen: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("[" + name + "] Fehler: " + e.getMessage());
            }
        }
    }
}