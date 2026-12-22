package sim;

import domainLogic.Geschaeftslogik;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SimBeobachterTest {

    @Test
    void runGibtAktuelleAnzahlAus() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        SimBeobachter beobachter = new SimBeobachter(g);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream alt = System.out;
        System.setOut(new PrintStream(out));
        try {
            beobachter.run();
        } finally {
            System.setOut(alt);
        }

        assertTrue(out.toString().contains("0/5"));
    }
}