package domainLogic;

import kuchen.Allergen;
import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class KremkuchenImplTest {

    @Test
    void testKremsorteNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl(null, h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testKremsorteLeer() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl("   ", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testGetKremsorteTrim() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("  Sahne  ", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals("Sahne", k.getKremsorte());
    }

    @Test
    void testHerstellerNull() {
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl("lol", null, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testAllergeneNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl("lol", h, null, 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testHaltbarkeitNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl("lol", h, new ArrayList<>(), 1, null, new BigDecimal("0.32")));
    }

    @Test
    void testPreisNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), null));
    }

    @Test
    void testPreisNegativ() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("-1.00")));
    }

    @Test
    void testNaehrwertNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new KremkuchenImpl("lol", h, new ArrayList<>(), 0, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testGetAllergeneUnmodifiable() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        Collection<Allergen> a = k.getAllergene();
        assertThrows(UnsupportedOperationException.class, () -> a.add(Allergen.Gluten));
    }

    @Test
    void testGetInspektionsdatumNull() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertNull(k.getInspektionsdatum());
    }

    @Test
    void testGetEinfuegeDatumNull() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertNull(k.getEinfuegeDatum());
    }

    @Test
    void testHaltbarkeitOhneEinfuegeDatum() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals(Duration.ofSeconds(30), k.getHaltbarkeit());
    }

    @Test
    void testGetGesamtHaltbarkeit() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals(Duration.ofSeconds(30), k.getGesamtHaltbarkeit());
    }

    @Test
    void testSetFachnummerDoppelt() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k);

        assertThrows(IllegalStateException.class, () -> g.addKuchen(k));
    }

    @Test
    void testGetHersteller() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 100, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals(h, k.getHersteller());
    }

    @Test
    void testGetNaehrwert() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 100, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals(100, k.getNaehrwert());
    }

    @Test
    void testGetPreis() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 100, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals(new BigDecimal("0.32"), k.getPreis());
    }

    @Test
    void testHaltbarkeit_laeuftNoch() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofHours(1), new BigDecimal("0.32"));
        k.setEinfuegeDatum(new Date());

        assertFalse(k.getHaltbarkeit().isNegative());
    }

    @Test
    void testHaltbarkeit_abgelaufen() {
        Hersteller h = new HerstellerImpl("lol");
        KremkuchenImpl k = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(10), new BigDecimal("0.32"));
        k.setEinfuegeDatum(new Date(System.currentTimeMillis() - 60_000));

        assertEquals(Duration.ZERO, k.getHaltbarkeit());
    }



}