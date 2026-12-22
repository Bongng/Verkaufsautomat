package io;

import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import domainLogic.KremkuchenImpl;
import domainLogic.KuchenAbstract;
import domainLogic.ObstkuchenImpl;
import domainLogic.ObsttorteImpl;
import kuchen.Allergen;
import kuchen.Kremkuchen;
import kuchen.Kuchen;
import kuchen.Obstkuchen;
import kuchen.Obsttorte;
import verwaltung.Hersteller;

import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class JbpPersistenz {
    private static final String STANDARD_DATEI = "automat_jbp.xml";

    public static void save(Geschaeftslogik gl) throws IOException {
        save(gl, STANDARD_DATEI);
    }

    public static void save(Geschaeftslogik gl, String dateiname) throws IOException {
        DateiPruefer.pruefeDateiname(dateiname);
        if (gl == null) {
            throw new IllegalArgumentException("Geschaeftslogik darf nicht null sein.");
        }

        AutomatBean bean = toBean(gl);
        try (XMLEncoder encoder = new XMLEncoder(
                new BufferedOutputStream(new FileOutputStream(dateiname)))) {
            encoder.writeObject(bean);
        }
    }

    public static Geschaeftslogik load() throws IOException {
        return load(STANDARD_DATEI);
    }

    public static Geschaeftslogik load(String dateiname) throws IOException {
        DateiPruefer.pruefeDateiname(dateiname);
        try (XMLDecoder decoder = new XMLDecoder(
                new BufferedInputStream(new FileInputStream(dateiname)))) {
            Object geladen = decoder.readObject();
            if (!(geladen instanceof AutomatBean bean)) {
                throw new IOException("Ungueltiges Dateiformat in " + dateiname);
            }
            return fromBean(bean);
        }
    }

    private static AutomatBean toBean(Geschaeftslogik gl) {
        AutomatBean bean = new AutomatBean();
        bean.setMaxCapacity(gl.getMaxCapacity());

        List<String> hersteller = new ArrayList<>();
        for (Hersteller h : gl.getHerstellerMitKuchenAnzahl().keySet()) {
            hersteller.add(h.getName());
        }
        bean.setHerstellerNamen(hersteller);

        List<KuchenBean> kuchenListe = new ArrayList<>();
        for (Kuchen k : gl.eingelagerteKuchen(null)) {
            if (k instanceof KuchenAbstract ka) {
                kuchenListe.add(kuchenToBean(ka));
            }
        }
        bean.setKuchen(kuchenListe);
        return bean;
    }

    private static KuchenBean kuchenToBean(KuchenAbstract ka) {
        KuchenBean kb = new KuchenBean();
        kb.setHerstellerName(ka.getHersteller().getName());
        kb.setNaehrwert(ka.getNaehrwert());
        kb.setHaltbarkeitMillis(ka.getGesamtHaltbarkeit().toMillis());
        kb.setPreis(ka.getPreis().toPlainString());
        kb.setFachnummer(ka.getFachnummer());

        if (ka.getEinfuegeDatum() != null) {
            kb.setEinfuegeDatumMillis(ka.getEinfuegeDatum().getTime());
        }
        if (ka.getInspektionsdatum() != null) {
            kb.setInspektionsdatumMillis(ka.getInspektionsdatum().getTime());
        }

        List<String> allergene = new ArrayList<>();
        for (Allergen a : ka.getAllergene()) {
            allergene.add(a.name());
        }
        kb.setAllergene(allergene);

        if (ka instanceof Obsttorte ot) {
            kb.setSorte("Obsttorte");
            kb.setKremsorte(ot.getKremsorte());
            kb.setObstsorte(ot.getObstsorte());
        } else if (ka instanceof Kremkuchen kk) {
            kb.setSorte("Kremkuchen");
            kb.setKremsorte(kk.getKremsorte());
        } else if (ka instanceof Obstkuchen ok) {
            kb.setSorte("Obstkuchen");
            kb.setObstsorte(ok.getObstsorte());
        }
        return kb;
    }

    private static Geschaeftslogik fromBean(AutomatBean bean) {
        Geschaeftslogik gl = new Geschaeftslogik(bean.getMaxCapacity());

        for (String name : bean.getHerstellerNamen()) {
            gl.addHersteller(name);
        }

        for (KuchenBean kb : bean.getKuchen()) {
            Hersteller h = new HerstellerImpl(kb.getHerstellerName());
            List<Allergen> allergene = new ArrayList<>();
            for (String a : kb.getAllergene()) {
                allergene.add(Allergen.valueOf(a));
            }
            Duration haltbarkeit = Duration.ofMillis(kb.getHaltbarkeitMillis());
            BigDecimal preis = new BigDecimal(kb.getPreis());

            KuchenAbstract ka = switch (kb.getSorte()) {
                case "Kremkuchen" -> new KremkuchenImpl(kb.getKremsorte(), h, allergene, kb.getNaehrwert(), haltbarkeit, preis);
                case "Obstkuchen" -> new ObstkuchenImpl(kb.getObstsorte(), h, allergene, kb.getNaehrwert(), haltbarkeit, preis);
                case "Obsttorte" -> new ObsttorteImpl(kb.getKremsorte(), kb.getObstsorte(), h, allergene, kb.getNaehrwert(), haltbarkeit, preis);
                default -> throw new IllegalArgumentException("Unbekannte Kuchensorte: " + kb.getSorte());
            };

            Date einfuegeDatum = kb.getEinfuegeDatumMillis() != null ? new Date(kb.getEinfuegeDatumMillis()) : null;
            Date inspektionsdatum = kb.getInspektionsdatumMillis() != null ? new Date(kb.getInspektionsdatumMillis()) : null;
            gl.restoreKuchen(ka, kb.getFachnummer(), einfuegeDatum, inspektionsdatum);
        }
        return gl;
    }
}