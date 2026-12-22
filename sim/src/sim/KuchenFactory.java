package sim;

import domainLogic.*;
import kuchen.Allergen;
import verwaltung.Hersteller;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Random;

public class KuchenFactory {
    private final Random random = new Random();
    private final List<Hersteller> herstellerListe;

    public KuchenFactory(List<Hersteller> herstellerListe) {
        this.herstellerListe = herstellerListe;
    }

    public KuchenAbstract erzeugeZufaelligenKuchen() {
        Hersteller h = herstellerListe.get(random.nextInt(herstellerListe.size()));
        int wahl = random.nextInt(3);

        if (wahl == 0) {
            return new KremkuchenImpl("Butter", h, List.of(Allergen.Gluten), 350, Duration.ofHours(24), new BigDecimal("4.50"));
        } else if (wahl == 1) {
            return new ObstkuchenImpl("Apfel", h, List.of(Allergen.Gluten, Allergen.Erdnuss), 280, Duration.ofHours(18), new BigDecimal("3.80"));
        } else {
            return new ObsttorteImpl("Sahne", "Erdbeere", h, List.of(Allergen.Gluten, Allergen.Haselnuss), 520, Duration.ofHours(36), new BigDecimal("6.20"));
        }
    }
}