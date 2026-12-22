package domainLogic;

import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ObsttorteImplTest {

    @Test
    void testKremsorteNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new ObsttorteImpl(null, "Apfel", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testKremsorteLeer() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new ObsttorteImpl("   ", "Apfel", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testObstsorteNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new ObsttorteImpl("Sahne", null, h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testObstsorteLeer() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new ObsttorteImpl("Sahne", "   ", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testGetKremsorteTrim() {
        Hersteller h = new HerstellerImpl("lol");
        ObsttorteImpl k = new ObsttorteImpl("  Sahne  ", "Apfel", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals("Sahne", k.getKremsorte());
    }

    @Test
    void testGetObstsorteTrim() {
        Hersteller h = new HerstellerImpl("lol");
        ObsttorteImpl k = new ObsttorteImpl("Sahne", "  Apfel  ", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals("Apfel", k.getObstsorte());
    }
}