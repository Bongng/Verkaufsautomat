package io;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KuchenBeanTest {

    @Test
    void setUndGetSorte() {
        KuchenBean kb = new KuchenBean();
        kb.setSorte("Kremkuchen");
        assertEquals("Kremkuchen", kb.getSorte());
    }

    @Test
    void setUndGetHerstellerName() {
        KuchenBean kb = new KuchenBean();
        kb.setHerstellerName("Meier");
        assertEquals("Meier", kb.getHerstellerName());
    }

    @Test
    void setUndGetAllergene() {
        KuchenBean kb = new KuchenBean();
        kb.setAllergene(List.of("Gluten"));
        assertEquals(List.of("Gluten"), kb.getAllergene());
    }

    @Test
    void setUndGetNaehrwert() {
        KuchenBean kb = new KuchenBean();
        kb.setNaehrwert(350);
        assertEquals(350, kb.getNaehrwert());
    }

    @Test
    void setUndGetHaltbarkeitMillis() {
        KuchenBean kb = new KuchenBean();
        kb.setHaltbarkeitMillis(86400000L);
        assertEquals(86400000L, kb.getHaltbarkeitMillis());
    }

    @Test
    void setUndGetPreis() {
        KuchenBean kb = new KuchenBean();
        kb.setPreis("3.50");
        assertEquals("3.50", kb.getPreis());
    }

    @Test
    void setUndGetKremsorte() {
        KuchenBean kb = new KuchenBean();
        kb.setKremsorte("Vanille");
        assertEquals("Vanille", kb.getKremsorte());
    }

    @Test
    void setUndGetObstsorte() {
        KuchenBean kb = new KuchenBean();
        kb.setObstsorte("Apfel");
        assertEquals("Apfel", kb.getObstsorte());
    }

    @Test
    void setUndGetFachnummer() {
        KuchenBean kb = new KuchenBean();
        kb.setFachnummer(2);
        assertEquals(2, kb.getFachnummer());
    }

    @Test
    void setUndGetEinfuegeDatumMillis() {
        KuchenBean kb = new KuchenBean();
        kb.setEinfuegeDatumMillis(123456L);
        assertEquals(123456L, kb.getEinfuegeDatumMillis());
    }

    @Test
    void setUndGetInspektionsdatumMillis() {
        KuchenBean kb = new KuchenBean();
        kb.setInspektionsdatumMillis(654321L);
        assertEquals(654321L, kb.getInspektionsdatumMillis());
    }
}