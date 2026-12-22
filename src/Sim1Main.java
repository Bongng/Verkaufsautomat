import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import sim.Konsument;
import sim.KuchenFactory;
import sim.Produzent;
import sim.SimBeobachter;
import verwaltung.Hersteller;

import java.util.List;

public class Sim1Main {
    public static void main(String[] args) {
        int kapazitaet = 0;
        if (args.length >= 1) {
            try {
                kapazitaet = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Ungültige Kapazität, nutze 0.");
            }
        }

        Geschaeftslogik g = new Geschaeftslogik(kapazitaet);
        g.addHersteller("Alice");
        g.addHersteller("Bob");
        List<Hersteller> hersteller = List.of(new HerstellerImpl("Alice"), new HerstellerImpl("Bob"));

        g.addObserver(new SimBeobachter(g));

        KuchenFactory factory = new KuchenFactory(hersteller);
        new Thread(new Produzent(g, factory, "Produzent-1")).start();
        new Thread(new Konsument(g, "Konsument-1")).start();
    }
}