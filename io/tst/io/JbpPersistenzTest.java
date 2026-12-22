package io;

import domainLogic.Geschaeftslogik;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JbpPersistenzTest {

    private static final String TEST_DATEI = "test_jbp_automat.xml";

    @AfterEach
    void aufraeumen() {
        new File(TEST_DATEI).delete();
    }

    @Test
    void saveMitNullGeschaeftslogikWirftException() {
        assertThrows(IllegalArgumentException.class, () -> JbpPersistenz.save(null, TEST_DATEI));
    }

    @Test
    void saveMitUngueltigemDateinamenWirftException() {
        Geschaeftslogik gl = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> JbpPersistenz.save(gl, "pfad/datei.xml"));
    }

    @Test
    void saveUndLoadBehaeltKapazitaet() throws Exception {
        Geschaeftslogik gl = new Geschaeftslogik(4);
        gl.addHersteller("Baecker");

        JbpPersistenz.save(gl, TEST_DATEI);
        Geschaeftslogik geladen = JbpPersistenz.load(TEST_DATEI);

        assertEquals(4, geladen.getMaxCapacity());
    }

    @Test
    void saveUndLoadBehaeltHersteller() throws Exception {
        Geschaeftslogik gl = new Geschaeftslogik(4);
        gl.addHersteller("Baecker");

        JbpPersistenz.save(gl, TEST_DATEI);
        Geschaeftslogik geladen = JbpPersistenz.load(TEST_DATEI);

        assertEquals(1, geladen.getHerstellerMitKuchenAnzahl().size());
    }
}