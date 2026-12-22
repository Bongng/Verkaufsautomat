package sim;

import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Sim3ProduzentTest {

    @Test
    void runBeendetBeiKapazitaetNull() {
        Geschaeftslogik g = new Geschaeftslogik(0);
        KuchenFactory factory = new KuchenFactory(List.of(new HerstellerImpl("H1")));
        Sim3Produzent p = new Sim3Produzent(g, factory, "P3");

        p.run();

        assertEquals(0, g.eingelagerteKuchen(null).size());
    }
}