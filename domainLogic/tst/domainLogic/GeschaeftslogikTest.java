package domainLogic;

import kuchen.Allergen;
import kuchen.Kuchen;
import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;
import verwaltung.Verkaufsobjekt;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GeschaeftslogikTest {

    @Test
    void theValueForCapacityShouldNotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> new Geschaeftslogik(-1));
    }

    @Test
    void capacityZeroShouldBeAllowed() {
        Geschaeftslogik g = new Geschaeftslogik(0);
        assertEquals(0, g.getMaxCapacity());
    }

    @Test
    void checkExceptionMessage() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> new Geschaeftslogik(-1));
        String text = "Gesamtkapazität darf nicht negativ sein!";
        assertEquals(text, exception.getMessage());
    }

    @Test
    void testDeleteHerstellerRestriktiv_null() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        assertThrows(IllegalArgumentException.class, () -> g.deleteHerstellerRestriktiv(null));
    }

    @Test
    void testDeleteHerstellerRestriktiv_existiertNicht() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> g.deleteHerstellerRestriktiv(h));
    }

    @Test
    void testDeleteHerstellerRestriktiv_hatNochKuchen() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        assertThrows(IllegalArgumentException.class, () -> g.deleteHerstellerRestriktiv(h));
    }

    @Test
    void testDeleteHerstellerRestriktiv_erfolgreich() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        g.deleteHerstellerRestriktiv(h);

        assertFalse(g.herstellerExists("lol"));
    }

    @Test
    void testDeleteHerstellerCascading_null() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        assertThrows(IllegalArgumentException.class, () -> g.deleteHerstellerCascading(null));
    }

    @Test
    void testDeleteHerstellerCascading_existiertNicht() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        Hersteller h = new HerstellerImpl("lol");
        assertThrows(IllegalArgumentException.class, () -> g.deleteHerstellerCascading(h));
    }

    @Test
    void testDeleteHerstellerCascading_entferntHersteller() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        g.deleteHerstellerCascading(h);

        assertFalse(g.herstellerExists("lol"));
    }

    @Test
    void testDeleteHerstellerCascading_entferntKuchen() {
        Geschaeftslogik g = new Geschaeftslogik(10);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        g.deleteHerstellerCascading(h);

        assertTrue(g.eingelagerteKuchen(null).isEmpty());
    }

    @Test
    void testDeleteKuchen_fachnummerZuKlein() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.deleteKuchen(0));
    }

    @Test
    void testDeleteKuchen_fachnummerZuGross() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.deleteKuchen(6));
    }

    @Test
    void testDeleteKuchen_fachLeer() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.deleteKuchen(1));
    }

    @Test
    void testSetInspektionsdatum_fachnummerZuKlein() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.setInspektionsdatum(0));
    }

    @Test
    void testSetInspektionsdatum_fachLeer() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.setInspektionsdatum(1));
    }

    @Test
    void testSetInspektionsdatum_erfolgreich() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.setInspektionsdatum(1);

        assertNotNull(k1.getInspektionsdatum());
    }

    @Test
    void testSwapFachnummer_tauschtErstenKuchen() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);

        g.swapFachnummer(1, 2);

        assertEquals(2, k1.getFachnummer());
    }

    @Test
    void testSwapFachnummer_tauschtZweitenKuchen() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);

        g.swapFachnummer(1, 2);

        assertEquals(1, k2.getFachnummer());
    }

    @Test
    void testSwapFachnummer_fachnummerUngueltig() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.swapFachnummer(0, 1));
    }

    @Test
    void testSwapFachnummer_mitLeeremFach() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        g.swapFachnummer(1, 4);

        assertEquals(4, k1.getFachnummer());
    }

    @Test
    void testSwapFachnummer_gleichesFach() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        g.swapFachnummer(1, 1);

        assertEquals(1, k1.getFachnummer());
    }

    @Test
    void testObserver_wirdBeiAddHerstellerBenachrichtigt() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        boolean[] called = {false};
        g.addObserver(() -> called[0] = true);

        g.addHersteller("lol");

        assertTrue(called[0]);
    }

    @Test
    void testRemoveObserver_wirdNichtMehrBenachrichtigt() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        boolean[] called = {false};
        Runnable observer = () -> called[0] = true;
        g.addObserver(observer);
        g.removeObserver(observer);

        g.addHersteller("lol");

        assertFalse(called[0]);
    }

    @Test
    void testGetAllergene_vorhandene() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        Collection<Allergen> allergene1 = new ArrayList<>();
        allergene1.add(Allergen.Gluten);
        Collection<Allergen> allergene4 = new ArrayList<>();
        allergene4.add(Allergen.Sesamsamen);

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, allergene1, 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObsttorteImpl("lol", "lol", h, allergene4, 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);

        List<String> containingAllergene = new ArrayList<>();
        containingAllergene.add(Allergen.Gluten.toString());
        containingAllergene.add(Allergen.Sesamsamen.toString());

        assertEquals(new HashSet<>(containingAllergene), new HashSet<>(g.getAllergene(true)));
    }

    @Test
    void testGetAllergene_nichtVorhandene() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        Collection<Allergen> allergene1 = new ArrayList<>();
        allergene1.add(Allergen.Gluten);
        Collection<Allergen> allergene4 = new ArrayList<>();
        allergene4.add(Allergen.Sesamsamen);

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, allergene1, 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObsttorteImpl("lol", "lol", h, allergene4, 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);

        List<String> restAllergene = new ArrayList<>();
        restAllergene.add(Allergen.Erdnuss.toString());
        restAllergene.add(Allergen.Haselnuss.toString());

        assertEquals(new HashSet<>(restAllergene), new HashSet<>(g.getAllergene(false)));
    }

    @Test
    void testAddHersteller_null() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.addHersteller(null));
    }

    @Test
    void testAddHersteller_leer() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.addHersteller("   "));
    }

    @Test
    void testAddHersteller_existiertSchon() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        g.addHersteller("lol");
        assertThrows(IllegalArgumentException.class, () -> g.addHersteller("  lol  "));
    }

    @Test
    void testHerstellerExists_null() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.herstellerExists(null));
    }

    @Test
    void testHerstellerExists_leer() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.herstellerExists(""));
    }

    @Test
    void testAddKuchen_null() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.addKuchen(null));
    }

    @Test
    void testAddKuchen_herstellerNichtRegistriert() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertThrows(IllegalArgumentException.class, () -> g.addKuchen(k1));
    }

    @Test
    void testAddKuchen_kapazitaetVoll() {
        Geschaeftslogik g = new Geschaeftslogik(1);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        assertThrows(IllegalStateException.class, () -> g.addKuchen(k2));
    }

    @Test
    void testAddKuchen_vergibtErstesFreiesFach() {
        Geschaeftslogik g = new Geschaeftslogik(3);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k3 = new ObsttorteImpl("lol", "lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));

        g.addKuchen(k1);
        g.addKuchen(k2);
        g.deleteKuchen(1);
        g.addKuchen(k3);

        assertEquals(1, k3.getFachnummer());
    }

    @Test
    void testEingelagerteKuchen_alle() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k3 = new ObsttorteImpl("lol", "lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);
        g.addKuchen(k3);

        assertEquals(3, g.eingelagerteKuchen("").size());
    }

    @Test
    void testEingelagerteKuchen_kremkuchen() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k3 = new ObsttorteImpl("lol", "lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);
        g.addKuchen(k3);

        assertEquals(1, g.eingelagerteKuchen("kremkuchen").size());
    }

    @Test
    void testEingelagerteKuchen_obstkuchen() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k3 = new ObsttorteImpl("lol", "lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);
        g.addKuchen(k3);

        assertEquals(1, g.eingelagerteKuchen("obstkuchen").size());
    }

    @Test
    void testEingelagerteKuchen_obsttorte() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k3 = new ObsttorteImpl("lol", "lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);
        g.addKuchen(k2);
        g.addKuchen(k3);

        assertEquals(1, g.eingelagerteKuchen("obsttorte").size());
    }

    @Test
    void testEingelagerteKuchen_gibtsNicht() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        assertEquals(0, g.eingelagerteKuchen("gibtsnicht").size());
    }

    @Test
    void testRestoreKuchen_setztFachnummer() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.restoreKuchen(k1, 3, new Date(10000), new Date(20000));

        assertEquals(3, k1.getFachnummer());
    }

    @Test
    void testRestoreKuchen_setztEinfuegeDatum() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        Date d1 = new Date(10000);
        g.restoreKuchen(k1, 3, d1, new Date(20000));

        assertEquals(d1, k1.getEinfuegeDatum());
    }

    @Test
    void testRestoreKuchen_setztInspektionsdatum() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        Date d2 = new Date(20000);
        g.restoreKuchen(k1, 3, new Date(10000), d2);

        assertEquals(d2, k1.getInspektionsdatum());
    }

    @Test
    void testRestoreKuchen_null() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.restoreKuchen(null, 1, new Date(), null));
    }

    @Test
    void testRestoreKuchen_herstellerNichtRegistriert() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertThrows(IllegalArgumentException.class, () -> g.restoreKuchen(k1, 1, new Date(), null));
    }

    @Test
    void testRestoreKuchen_fachnummerZuKlein() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());
        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertThrows(IllegalArgumentException.class, () -> g.restoreKuchen(k1, 0, new Date(), null));
    }

    @Test
    void testRestoreKuchen_fachnummerZuGross() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());
        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        assertThrows(IllegalArgumentException.class, () -> g.restoreKuchen(k1, 6, new Date(), null));
    }

    @Test
    void testRestoreKuchen_fachBelegt() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        KuchenAbstract k2 = new ObstkuchenImpl("lol", h, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.restoreKuchen(k1, 1, new Date(), null);

        assertThrows(IllegalStateException.class, () -> g.restoreKuchen(k2, 1, new Date(), null));
    }

    @Test
    void testGetHerstellerMitKuchenAnzahl_mitKuchen() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h1 = new HerstellerImpl("lol");
        g.addHersteller(h1.getName());

        KuchenAbstract k1 = new KremkuchenImpl("lol", h1, new ArrayList<>(), 1, Duration.ofSeconds(30), new BigDecimal("0.32"));
        g.addKuchen(k1);

        Map<Hersteller, Integer> map = g.getHerstellerMitKuchenAnzahl();
        assertEquals(1, map.get(h1));
    }

    @Test
    void testGetHerstellerMitKuchenAnzahl_ohneKuchen() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h2 = new HerstellerImpl("lol2");
        g.addHersteller(h2.getName());

        Map<Hersteller, Integer> map = g.getHerstellerMitKuchenAnzahl();
        assertEquals(0, map.get(h2));
    }

    @Test
    void testDeleteHerstellerRestriktiv_nameNull() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = mock(Hersteller.class);
        when(h.getName()).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> g.deleteHerstellerRestriktiv(h));
    }

    @Test
    void testDeleteHerstellerCascading_nameNull() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = mock(Hersteller.class);
        when(h.getName()).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> g.deleteHerstellerCascading(h));
    }

    @Test
    void testSetInspektionsdatum_fachnummerZuGross() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        assertThrows(IllegalArgumentException.class, () -> g.setInspektionsdatum(6));
    }

    @Test
    void testSwapFachnummer_beideFaecherLeer() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        g.swapFachnummer(1, 2);
        assertTrue(g.eingelagerteKuchen(null).isEmpty());
    }

    @Test
    void testAddKuchen_keinKuchenAbstract() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        Hersteller h = new HerstellerImpl("lol");
        g.addHersteller(h.getName());

        Kuchen k = mock(Kuchen.class, withSettings().extraInterfaces(Verkaufsobjekt.class));
        when(k.getHersteller()).thenReturn(h);

        assertThrows(IllegalArgumentException.class, () -> g.addKuchen((Kuchen & Verkaufsobjekt) k));
    }


}