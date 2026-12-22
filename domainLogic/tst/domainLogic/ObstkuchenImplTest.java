package domainLogic;

import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ObstkuchenImplTest {

    @Test
    void testObstsorteNull() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new ObstkuchenImpl(null, h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testObstsorteLeer() {
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> new ObstkuchenImpl("  ", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32")));
    }

    @Test
    void testGetObstsorteTrim() {
        Hersteller h = new HerstellerImpl("lol");
        ObstkuchenImpl k = new ObstkuchenImpl("  Apfel  ", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertEquals("Apfel", k.getObstsorte());
    }
}