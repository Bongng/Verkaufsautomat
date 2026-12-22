import cli.*;
import domainLogic.Geschaeftslogik;



// Deaktiviert --> Hersteller loeschen, Allergene auflisten
// Aktiv --> nur cli.KapazitaetsBeobachter


public class CliMainAlt {
    public static void main(String[] args) {
        int cap = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        Geschaeftslogik g = new Geschaeftslogik(cap);

        Cli cli = new Cli();
        CliDealer dealer = new CliDealer(g);
        dealer.addObserver(new KapazitaetsBeobachter(g)); // nur 1 Beobachter

        cli.addListener(new CliListener() {
            @Override public void ifInsert(InsertEvent e) { dealer.ifInsert(e); }
            @Override public void ifAddHersteller(AddHerstellerEvent e) { dealer.ifAddHersteller(e); }
            @Override public void ifDelete(DeleteEvent e) { dealer.ifDelete(e); }
            @Override public void ifInspect(InspectEvent e) { dealer.ifInspect(e); }
            @Override public void ifList(ListEvent e) { dealer.ifList(e); }
            @Override public void ifListHersteller(ListHerstellerEvent e) { dealer.ifListHersteller(e); }
            @Override public void ifPersistenz(PersistenzEvent e) { dealer.ifPersistenz(e); }
        });

        cli.start();
    }
}