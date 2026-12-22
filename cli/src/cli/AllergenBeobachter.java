package cli;

import domainLogic.Geschaeftslogik;

import java.util.HashSet;
import java.util.Set;

public class AllergenBeobachter implements Runnable {
    private final Geschaeftslogik g;
    private Set<String> letzteAllergene;

    public AllergenBeobachter(Geschaeftslogik g) {
        this.g = g;
        this.letzteAllergene = new HashSet<>(g.getAllergene(true));
    }

    @Override
    public void run() {
        Set<String> aktuell = new HashSet<>(g.getAllergene(true));
        if (!aktuell.equals(letzteAllergene)) {
            System.out.println("Allergene haben sich geändert: " + aktuell);
            letzteAllergene = aktuell;
        }
    }
}