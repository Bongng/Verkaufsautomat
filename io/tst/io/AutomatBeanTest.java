package io;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AutomatBeanTest {

    @Test
    void setUndGetMaxCapacity() {
        AutomatBean bean = new AutomatBean();
        bean.setMaxCapacity(10);
        assertEquals(10, bean.getMaxCapacity());
    }

    @Test
    void setUndGetHerstellerNamen() {
        AutomatBean bean = new AutomatBean();
        bean.setHerstellerNamen(List.of("Baeckerei A", "Baeckerei B"));
        assertEquals(List.of("Baeckerei A", "Baeckerei B"), bean.getHerstellerNamen());
    }

    @Test
    void setUndGetKuchen() {
        AutomatBean bean = new AutomatBean();
        KuchenBean kb = new KuchenBean();
        kb.setSorte("Obstkuchen");
        bean.setKuchen(List.of(kb));
        assertEquals(1, bean.getKuchen().size());
    }
}