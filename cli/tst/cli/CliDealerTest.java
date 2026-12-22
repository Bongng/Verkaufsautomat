package cli;

import cli.CliDealer;
import cli.ListHerstellerEvent;
import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CliDealerTest {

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
    void ifAddHerstellerRuftGeschaeftslogikAuf() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        CliDealer dealer = new CliDealer(g);

        dealer.ifAddHersteller(new AddHerstellerEvent(this, "Bahlsen"));

        verify(g).addHersteller("Bahlsen");
    }

    @Test
    void ifAddHerstellerGibtErfolgsmeldungAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        CliDealer dealer = new CliDealer(g);

        dealer.ifAddHersteller(new AddHerstellerEvent(this, "Bahlsen"));

        assertTrue(outContent.toString().contains("Hersteller hinzugefügt: Bahlsen"));
    }

    @Test
    void ifAddHerstellerGibtFehlermeldungBeiExceptionAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        doThrow(new IllegalArgumentException("Existiert schon")).when(g).addHersteller("Bahlsen");
        CliDealer dealer = new CliDealer(g);

        dealer.ifAddHersteller(new AddHerstellerEvent(this, "Bahlsen"));

        assertTrue(outContent.toString().contains("Existiert schon"));
    }

    @Test
    void ifListHerstellerGibtAnzahlAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        Map<Hersteller, Integer> map = new HashMap<>();
        map.put(new HerstellerImpl("Bahlsen"), 2);
        when(g.getHerstellerMitKuchenAnzahl()).thenReturn(map);
        CliDealer dealer = new CliDealer(g);

        dealer.ifListHersteller(new ListHerstellerEvent(this));

        assertTrue(outContent.toString().contains("Bahlsen: 2"));
    }

    @Test
    void ifListHerstellerBeiLeererMapGibtHinweisAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        when(g.getHerstellerMitKuchenAnzahl()).thenReturn(Collections.emptyMap());
        CliDealer dealer = new CliDealer(g);

        dealer.ifListHersteller(new ListHerstellerEvent(this));

        assertTrue(outContent.toString().contains("Keine Hersteller vorhanden!"));
    }

    @Test
    void ifListHerstellerBeiNullGibtHinweisAus() {
        Geschaeftslogik g = mock(Geschaeftslogik.class);
        when(g.getHerstellerMitKuchenAnzahl()).thenReturn(null);
        CliDealer dealer = new CliDealer(g);

        dealer.ifListHersteller(new ListHerstellerEvent(this));

        assertTrue(outContent.toString().contains("Keine Hersteller vorhanden!"));
    }
}