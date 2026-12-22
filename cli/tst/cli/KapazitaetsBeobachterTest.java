package cli;

import cli.KapazitaetsBeobachter;
import domainLogic.Geschaeftslogik;
import kuchen.Kuchen;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KapazitaetsBeobachterTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void runBeiKapazitaetNullGibtNichtsAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        when(g.getMaxCapacity()).thenReturn(0);
        KapazitaetsBeobachter beobachter = new KapazitaetsBeobachter(g);

        beobachter.run();

        assertEquals("", outContent.toString());
    }

    @Test
    void runUnter90ProzentGibtKeineWarnungAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        when(g.getMaxCapacity()).thenReturn(10);
        when(g.eingelagerteKuchen(null)).thenReturn(Collections.nCopies(9, mock(Kuchen.class)));
        KapazitaetsBeobachter beobachter = new KapazitaetsBeobachter(g);

        beobachter.run();

        assertEquals("", outContent.toString());
    }

    @Test
    void runUeber90ProzentGibtWarnungAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        when(g.getMaxCapacity()).thenReturn(10);
        when(g.eingelagerteKuchen(null)).thenReturn(List.of(
                mock(Kuchen.class), mock(Kuchen.class), mock(Kuchen.class), mock(Kuchen.class), mock(Kuchen.class),
                mock(Kuchen.class), mock(Kuchen.class), mock(Kuchen.class), mock(Kuchen.class), mock(Kuchen.class)
        ));
        KapazitaetsBeobachter beobachter = new KapazitaetsBeobachter(g);

        beobachter.run();

        assertTrue(outContent.toString().contains("WARNUNG: Mehr als 90% der Kapazität erreicht (10/10)!"));
    }

    @Test
    void runFragtEingelagerteKuchenAb() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        when(g.getMaxCapacity()).thenReturn(5);
        when(g.eingelagerteKuchen(null)).thenReturn(Collections.emptyList());
        KapazitaetsBeobachter beobachter = new KapazitaetsBeobachter(g);

        beobachter.run();

        verify(g).eingelagerteKuchen(null);
    }
}