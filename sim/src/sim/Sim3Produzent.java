package sim;

import domainLogic.Geschaeftslogik;
import domainLogic.KuchenAbstract;

public class Sim3Produzent implements Runnable {
    private final Geschaeftslogik g;
    private final KuchenFactory factory;
    private final String name;

    public Sim3Produzent(Geschaeftslogik g, KuchenFactory factory, String name) {
        this.g = g;
        this.factory = factory;
        this.name = name;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            KuchenAbstract k = factory.erzeugeZufaelligenKuchen();
            synchronized (g) {
                if (g.getMaxCapacity() <= 0) {
                    System.out.println("[" + name + "] Kapazität ist 0, beende.");
                    g.notifyAll();
                    return;
                }
                while (g.eingelagerteKuchen(null).size() >= g.getMaxCapacity()) {
                    try {
                        System.out.println("[" + name + "] Voll, warte...");
                        g.notifyAll();
                        g.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                g.addKuchen(k);
                System.out.println("[" + name + "] Eingefügt: Fach " + k.getFachnummer());
                g.notifyAll();
            }
        }
    }
}