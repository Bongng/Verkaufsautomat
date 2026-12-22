package sim;

import domainLogic.HerstellerImpl;
import domainLogic.KuchenAbstract;
import org.junit.jupiter.api.Test;
import verwaltung.Hersteller;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class KuchenFactoryTest {

    @Test
    void erzeugeZufaelligenKuchenGibtKuchenZurueck() {
        Hersteller h = new HerstellerImpl("Baecker A");
        KuchenFactory factory = new KuchenFactory(List.of(h));

        KuchenAbstract kuchen = factory.erzeugeZufaelligenKuchen();

        assertNotNull(kuchen);
    }

    @Test
    void erzeugeZufaelligenKuchenVerwendetVorhandenenHersteller() {
        Hersteller h = new HerstellerImpl("Baecker B");
        KuchenFactory factory = new KuchenFactory(List.of(h));

        KuchenAbstract kuchen = factory.erzeugeZufaelligenKuchen();

        assertEquals(h, kuchen.getHersteller());
    }
}