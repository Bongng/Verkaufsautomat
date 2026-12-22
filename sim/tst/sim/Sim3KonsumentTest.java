package sim;

import domainLogic.Geschaeftslogik;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Sim3KonsumentTest {

    @Test
    void runBeendetBeiKapazitaetNull() {
        Geschaeftslogik g = new Geschaeftslogik(0);
        Sim3Konsument k = new Sim3Konsument(g, "K3");

        k.run();

        assertEquals(0, g.eingelagerteKuchen(null).size());
    }
}