package domainLogic;

import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import static org.junit.jupiter.api.Assertions.*;

class HerstellerImplTest {

    @Test
    void testKonstruktorNull() {
        assertThrows(IllegalArgumentException.class, () -> new HerstellerImpl(null));
    }

    @Test
    void testKonstruktorLeer() {
        assertThrows(IllegalArgumentException.class, () -> new HerstellerImpl(""));
    }

    @Test
    void testKonstruktorLeerzeichen() {
        assertThrows(IllegalArgumentException.class, () -> new HerstellerImpl("   "));
    }

    @Test
    void testGetNameTrim() {
        Hersteller h = new HerstellerImpl("  lol  ");
        assertEquals("lol", h.getName());
    }

    @Test
    void testEqualsGleicherName() {
        Hersteller h1 = new HerstellerImpl("lol");
        Hersteller h2 = new HerstellerImpl("lol");
        assertEquals(h1, h2);
    }

    @Test
    void testEqualsUnterschiedlicherName() {
        Hersteller h1 = new HerstellerImpl("lol");
        Hersteller h2 = new HerstellerImpl("lol2");
        assertNotEquals(h1, h2);
    }

    @Test
    void testEqualsNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertNotEquals(null, h);
    }

    @Test
    void testHashCodeGleich() {
        Hersteller h1 = new HerstellerImpl("lol");
        Hersteller h2 = new HerstellerImpl("lol");
        assertEquals(h1.hashCode(), h2.hashCode());
    }

    @Test
    void testEqualsGleichesObjekt() {
        Hersteller h = new HerstellerImpl("lol");
        assertEquals(h, h);
    }

    @Test
    void testEqualsAndererTyp() {
        Hersteller h = new HerstellerImpl("lol");
        assertNotEquals(h, "lol");
    }


}