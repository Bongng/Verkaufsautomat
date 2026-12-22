package sim;

import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProduzentTest {

    @Test
    void runBeendetSofortBeiInterrupt() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        KuchenFactory factory = new KuchenFactory(List.of(new HerstellerImpl("H1")));
        Produzent p = new Produzent(g, factory, "P1");

        Thread.currentThread().interrupt();
        p.run();
        Thread.interrupted();

        assertEquals(0, g.eingelagerteKuchen(null).size());
    }
}