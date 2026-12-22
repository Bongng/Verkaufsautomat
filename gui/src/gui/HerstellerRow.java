package gui;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class HerstellerRow {
    private final StringProperty name;
    private final IntegerProperty anzahlKuchen;

    public HerstellerRow(String name, int anzahlKuchen) {
        this.name = new SimpleStringProperty(name);
        this.anzahlKuchen = new SimpleIntegerProperty(anzahlKuchen);
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public int getAnzahlKuchen() {
        return anzahlKuchen.get();
    }

    public IntegerProperty anzahlKuchenProperty() {
        return anzahlKuchen;
    }
}