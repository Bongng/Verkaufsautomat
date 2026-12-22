package io;

import domainLogic.Geschaeftslogik;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JosPersistenzTest {

    private static final String TEST_DATEI = "test_jos_automat.ser";

    @AfterEach
    void aufraeumen() {
        new File(TEST_DATEI).delete();
    }

    @Test
    void saveMitNullGeschaeftslogikWirftException() {
        assertThrows(IllegalArgumentException.class, () -> JosPersistenz.save(null, TEST_DATEI));
    }

    @Test
    void saveMitUngueltigemDateinamenWirftException() {
        Geschaeftslogik gl = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> JosPersistenz.save(gl, "../verboten.ser"));
    }

    @Test
    void saveUndLoadBehaeltKapazitaet() throws Exception {
        Geschaeftslogik gl = new Geschaeftslogik(5);
        gl.addHersteller("TestHersteller");

        JosPersistenz.save(gl, TEST_DATEI);
        Geschaeftslogik geladen = JosPersistenz.load(TEST_DATEI);

        assertEquals(5, geladen.getMaxCapacity());
    }

    @Test
    void saveUndLoadBehaeltHersteller() throws Exception {
        Geschaeftslogik gl = new Geschaeftslogik(5);
        gl.addHersteller("TestHersteller");

        JosPersistenz.save(gl, TEST_DATEI);
        Geschaeftslogik geladen = JosPersistenz.load(TEST_DATEI);

        assertEquals(1, geladen.getHerstellerMitKuchenAnzahl().size());
    }
}