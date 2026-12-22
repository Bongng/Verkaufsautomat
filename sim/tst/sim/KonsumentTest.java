package sim;

import domainLogic.Geschaeftslogik;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KonsumentTest {

    @Test
    void runBeendetSofortBeiInterrupt() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Konsument k = new Konsument(g, "K1");

        Thread.currentThread().interrupt();
        k.run();
        Thread.interrupted();

        assertEquals(0, g.eingelagerteKuchen(null).size());
    }
}