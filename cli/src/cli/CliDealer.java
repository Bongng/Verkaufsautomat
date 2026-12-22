package cli;

import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import domainLogic.KuchenAbstract;
import io.JbpPersistenz;
import io.JosPersistenz;
import kuchen.Kuchen;
import verwaltung.Hersteller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CliDealer implements CliListener {
    private Geschaeftslogik g;
    private final List<Runnable> observer = new ArrayList<>();

    public CliDealer(Geschaeftslogik g) {
        this.g = g;
    }

    public void addObserver(Runnable r) {
        if (r != null) {
            observer.add(r);
        }
    }

    private void notifyObserver() {
        for (Runnable r : observer) {
            r.run();
        }
    }

    @Override
    public void ifAddHersteller(AddHerstellerEvent event) {
        try {
            g.addHersteller(event.getName());
            System.out.println("Hersteller hinzugefügt: " + event.getName());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void ifInsert(InsertEvent event) {
        try {
            if (event.getKuchen() instanceof KuchenAbstract ku) {
                g.addKuchen(ku);
                System.out.println("Kuchen wurde im Fach " + ku.getFachnummer() + " hinzugefügt");
                notifyObserver();
            } else {
                System.out.println("Kuchen ist kein KuchenAbstract!");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void ifDelete(DeleteEvent event) {
        try {
            g.deleteKuchen(event.getFachnummer());
            System.out.println("Kuchen im Fach " + event.getFachnummer() + " wurde gelöscht");
            notifyObserver();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void ifDeleteHersteller(DeleteHerstellerEvent event) {
        try {
            g.deleteHerstellerRestriktiv(new HerstellerImpl(event.getName()));
            System.out.println("Hersteller gelöscht: " + event.getName());
            notifyObserver();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void ifInspect(InspectEvent event) {
        try {
            g.setInspektionsdatum(event.getFachnummer());
            System.out.println("Inspektionsdatum wurde vergeben an dem Kuchen im Fach: " + event.getFachnummer());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void ifList(ListEvent event) {
        List<Kuchen> kuchen = g.eingelagerteKuchen(event.getSorte());
        if (kuchen == null || kuchen.isEmpty()) {
            System.out.println("Keine passenden Kuchen im Automat!");
            return;
        }
        for (Kuchen k : kuchen) {
            if (k instanceof KuchenAbstract ku) {
                System.out.println("Fach: " + ku.getFachnummer()
                        + "; Sorte: " + ku.getClass().getSimpleName()
                        + "; Inspektionsdatum: " + ku.getInspektionsdatum()
                        + "; Haltbarkeit (s): " + ku.getHaltbarkeit().toSeconds());
            }
        }
    }

    @Override
    public void ifListHersteller(ListHerstellerEvent event) {
        Map<Hersteller, Integer> map = g.getHerstellerMitKuchenAnzahl();
        if (map == null || map.isEmpty()) {
            System.out.println("Keine Hersteller vorhanden!");
            return;
        }
        for (Map.Entry<Hersteller, Integer> entry : map.entrySet()) {
            System.out.println(entry.getKey().getName() + ": " + entry.getValue());
        }
    }

    @Override
    public void ifListAllergene(ListAllergeneEvent event) {
        List<String> allergene = g.getAllergene(event.isEnthalten());
        System.out.println((event.isEnthalten() ? "Vorhandene" : "Fehlende") + " Allergene: " + allergene);
    }

    @Override
    public void ifPersistenz(PersistenzEvent event) {
        String aktion = event.getAktion();
        String typ = event.getTyp();

        try {
            if (aktion.equals("save")) {
                if (typ.equals("JOS")) {
                    JosPersistenz.save(g);
                    System.out.println("Zustand mit JOS gespeichert.");
                } else if (typ.equals("JBP")) {
                    JbpPersistenz.save(g);
                    System.out.println("Zustand mit JBP gespeichert.");
                }
            } else if (aktion.equals("load")) {
                if (typ.equals("JOS")) {
                    g = JosPersistenz.load();
                    System.out.println("Zustand mit JOS geladen.");
                } else if (typ.equals("JBP")) {
                    g = JbpPersistenz.load();
                    System.out.println("Zustand mit JBP geladen.");
                }
            }
        } catch (Exception e) {
            System.out.println("Fehler bei " + aktion + " (" + typ + "): " + e.getMessage());
        }
    }
}