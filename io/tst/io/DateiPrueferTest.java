package io;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DateiPrueferTest {

    @Test
    void pruefeDateinameGueltig() {
        assertDoesNotThrow(() -> DateiPruefer.pruefeDateiname("test_automat.ser"));
    }

    @Test
    void pruefeDateinameNull() {
        assertThrows(IllegalArgumentException.class, () -> DateiPruefer.pruefeDateiname(null));
    }

    @Test
    void pruefeDateinameLeer() {
        assertThrows(IllegalArgumentException.class, () -> DateiPruefer.pruefeDateiname("   "));
    }

    @Test
    void pruefeDateinameMitSlash() {
        assertThrows(IllegalArgumentException.class, () -> DateiPruefer.pruefeDateiname("ordner/datei.ser"));
    }

    @Test
    void pruefeDateinameMitBackslash() {
        assertThrows(IllegalArgumentException.class, () -> DateiPruefer.pruefeDateiname("ordner\\datei.ser"));
    }

    @Test
    void pruefeDateinameMitPunkten() {
        assertThrows(IllegalArgumentException.class, () -> DateiPruefer.pruefeDateiname("../datei.ser"));
    }
}