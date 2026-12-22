package sim;

import domainLogic.Geschaeftslogik;
import domainLogic.KuchenAbstract;
import kuchen.Kuchen;

import java.util.Date;
import java.util.List;

public class Sim3Konsument implements Runnable {
    private final Geschaeftslogik g;
    private final String name;

    public Sim3Konsument(Geschaeftslogik g, String name) {
        this.g = g;
        this.name = name;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            synchronized (g) {
                if (g.getMaxCapacity() <= 0) {
                    System.out.println("[" + name + "] Kapazität ist 0, beende.");
                    g.notifyAll();
                    return;
                }
                while (g.eingelagerteKuchen(null).isEmpty()) {
                    try {
                        System.out.println("[" + name + "] Leer, warte...");
                        g.notifyAll();
                        g.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                List<Kuchen> liste = g.eingelagerteKuchen(null);
                KuchenAbstract aeltester = null;
                for (Kuchen k : liste) {
                    if (k instanceof KuchenAbstract ka) {
                        if (aeltester == null) {
                            aeltester = ka;
                            continue;
                        }
                        Date d1 = aeltester.getInspektionsdatum();
                        Date d2 = ka.getInspektionsdatum();
                        if (d2 == null && d1 != null) {
                            aeltester = ka;
                        } else if (d1 != null && d2 != null && d2.before(d1)) {
                            aeltester = ka;
                        }
                    }
                }

                if (aeltester != null) {
                    g.deleteKuchen(aeltester.getFachnummer());
                    System.out.println("[" + name + "] Gelöscht (ältestes Datum): Fach " + aeltester.getFachnummer());
                }
                g.notifyAll();
            }
        }
    }
}