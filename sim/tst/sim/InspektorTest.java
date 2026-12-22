package sim;

import domainLogic.Geschaeftslogik;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InspektorTest {

    @Test
    void runBeendetBeiKapazitaetNull() {
        Geschaeftslogik g = new Geschaeftslogik(0);
        Inspektor inspektor = new Inspektor(g, "I1");

        inspektor.run();

        assertEquals(0, g.eingelagerteKuchen(null).size());
    }
}