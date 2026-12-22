package gui;

import javafx.beans.property.*;

import java.util.Date;

public class KuchenRow {
    private final IntegerProperty fachnummer;
    private final StringProperty sorte;
    private final StringProperty hersteller;
    private final StringProperty preis;
    private final IntegerProperty naehrwert;
    private final LongProperty haltbarkeitSekunden;
    private final ObjectProperty<Date> inspektionsdatum;
    private final StringProperty allergene;

    public KuchenRow(int fachnummer, String sorte, String hersteller, String preis,
                     int naehrwert, long haltbarkeitSekunden, Date inspektionsdatum, String allergene) {
        this.fachnummer = new SimpleIntegerProperty(fachnummer);
        this.sorte = new SimpleStringProperty(sorte);
        this.hersteller = new SimpleStringProperty(hersteller);
        this.preis = new SimpleStringProperty(preis);
        this.naehrwert = new SimpleIntegerProperty(naehrwert);
        this.haltbarkeitSekunden = new SimpleLongProperty(haltbarkeitSekunden);
        this.inspektionsdatum = new SimpleObjectProperty<>(inspektionsdatum);
        this.allergene = new SimpleStringProperty(allergene);
    }

    public int getFachnummer() {
        return fachnummer.get();
    }

    public IntegerProperty fachnummerProperty() {
        return fachnummer;
    }

    public String getSorte() {
        return sorte.get();
    }

    public StringProperty sorteProperty() {
        return sorte;
    }

    public String getHersteller() {
        return hersteller.get();
    }

    public StringProperty herstellerProperty() {
        return hersteller;
    }

    public String getPreis() {
        return preis.get();
    }

    public StringProperty preisProperty() {
        return preis;
    }

    public int getNaehrwert() {
        return naehrwert.get();
    }

    public IntegerProperty naehrwertProperty() {
        return naehrwert;
    }

    public long getHaltbarkeitSekunden() {
        return haltbarkeitSekunden.get();
    }

    public LongProperty haltbarkeitSekundenProperty() {
        return haltbarkeitSekunden;
    }

    public Date getInspektionsdatum() {
        return inspektionsdatum.get();
    }

    public ObjectProperty<Date> inspektionsdatumProperty() {
        return inspektionsdatum;
    }

    public String getAllergene() {
        return allergene.get();
    }

    public StringProperty allergeneProperty() {
        return allergene;
    }
}