import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import sim.*;
import verwaltung.Hersteller;

import java.util.List;

public class Sim3Main {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Verwendung: Sim3Main <kapazitaet> <anzahlThreads> <intervallMs>");
            return;
        }

        int kapazitaet;
        int n;
        long intervall;
        try {
            kapazitaet = Integer.parseInt(args[0]);
            n = Integer.parseInt(args[1]);
            intervall = Long.parseLong(args[2]);
        } catch (NumberFormatException e) {
            System.out.println("Argumente muessen Zahlen sein.");
            return;
        }

        Geschaeftslogik g = new Geschaeftslogik(kapazitaet);
        g.addHersteller("Alice");
        g.addHersteller("Bob");
        List<Hersteller> hersteller = List.of(new HerstellerImpl("Alice"), new HerstellerImpl("Bob"));

        KuchenFactory factory = new KuchenFactory(hersteller);

        for (int i = 1; i <= n; i++) {
            new Thread(new Sim3Produzent(g, factory, "Produzent-" + i)).start();
            new Thread(new Sim3Konsument(g, "Konsument-" + i)).start();
            new Thread(new Inspektor(g, "Inspektor-" + i)).start();
        }

        new Thread(new StatusMonitor(g, intervall)).start();
    }
}