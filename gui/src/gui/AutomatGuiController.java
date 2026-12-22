package gui;

import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import domainLogic.KremkuchenImpl;
import domainLogic.ObstkuchenImpl;
import domainLogic.ObsttorteImpl;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import kuchen.Allergen;
import kuchen.Kremkuchen;
import kuchen.Kuchen;
import kuchen.Obstkuchen;
import kuchen.Obsttorte;
import verwaltung.Hersteller;
import verwaltung.Verkaufsobjekt;

import io.JbpPersistenz;
import io.JosPersistenz;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class AutomatGuiController {

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
    private static final String DEFAULT_OBSTSORTE = "Apfel";
    private static final String DEFAULT_KREMSORTE = "Sahne";

    @FXML private Label kapazitaetLabel;
    @FXML private Label allergeneEnthaltenLabel;
    @FXML private Label allergeneFehlendLabel;
    @FXML private Label statusLabel;

    @FXML private ComboBox<String> filterSorteBox;
    @FXML private ComboBox<String> persistenzTypBox;
    @FXML private TextField dateiNameField;

    @FXML private TableView<HerstellerRow> herstellerTable;
    @FXML private TableColumn<HerstellerRow, String> colHerstellerName;
    @FXML private TableColumn<HerstellerRow, Number> colHerstellerAnzahl;
    @FXML private TextField herstellerNameField;

    @FXML private TableView<KuchenRow> kuchenTable;
    @FXML private TableColumn<KuchenRow, Number> colFach;
    @FXML private TableColumn<KuchenRow, String> colSorte;
    @FXML private TableColumn<KuchenRow, String> colHersteller;
    @FXML private TableColumn<KuchenRow, String> colPreis;
    @FXML private TableColumn<KuchenRow, Number> colNaehrwert;
    @FXML private TableColumn<KuchenRow, Number> colHaltbarkeit;
    @FXML private TableColumn<KuchenRow, Date> colInspektion;
    @FXML private TableColumn<KuchenRow, String> colAllergene;

    @FXML private ComboBox<String> kuchenSorteBox;
    @FXML private ComboBox<String> kuchenHerstellerBox;
    @FXML private TextField preisField;
    @FXML private TextField naehrwertField;
    @FXML private TextField haltbarkeitField;
    @FXML private TextField allergeneField;
    @FXML private TextField obstsorteField;
    @FXML private TextField kremsorteField;

    private final ObservableList<HerstellerRow> herstellerData = FXCollections.observableArrayList();
    private final ObservableList<KuchenRow> kuchenData = FXCollections.observableArrayList();
    private final ExecutorService insertExecutor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "gui-insert-worker");
        t.setDaemon(true);
        return t;
    });

    private Geschaeftslogik automat;
    private final Runnable glObserver = () -> Platform.runLater(this::refreshAll);

    public void setAutomat(Geschaeftslogik automat) {
        if (this.automat != null) {
            this.automat.removeObserver(glObserver);
        }
        this.automat = automat;
        if (this.automat != null) {
            this.automat.addObserver(glObserver);
        }
        refreshAll();
    }

    @FXML
    private void initialize() {
        filterSorteBox.setItems(FXCollections.observableArrayList("Alle", "Kremkuchen", "Obstkuchen", "Obsttorte"));
        filterSorteBox.getSelectionModel().selectFirst();
        filterSorteBox.setOnAction(e -> refreshAll());

        kuchenSorteBox.setItems(FXCollections.observableArrayList("Kremkuchen", "Obstkuchen", "Obsttorte"));
        kuchenSorteBox.getSelectionModel().selectFirst();

        persistenzTypBox.setItems(FXCollections.observableArrayList("JOS", "JBP"));
        persistenzTypBox.getSelectionModel().selectFirst();

        colHerstellerName.setCellValueFactory(c -> c.getValue().nameProperty());
        colHerstellerAnzahl.setCellValueFactory(c -> c.getValue().anzahlKuchenProperty());
        herstellerTable.setItems(herstellerData);

        colFach.setCellValueFactory(c -> c.getValue().fachnummerProperty());
        colSorte.setCellValueFactory(c -> c.getValue().sorteProperty());
        colHersteller.setCellValueFactory(c -> c.getValue().herstellerProperty());
        colPreis.setCellValueFactory(c -> c.getValue().preisProperty());
        colNaehrwert.setCellValueFactory(c -> c.getValue().naehrwertProperty());
        colHaltbarkeit.setCellValueFactory(c -> c.getValue().haltbarkeitSekundenProperty());
        colInspektion.setCellValueFactory(c -> c.getValue().inspektionsdatumProperty());
        colInspektion.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Date item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : DATE_FMT.format(item));
            }
        });
        colAllergene.setCellValueFactory(c -> c.getValue().allergeneProperty());

        SortedList<KuchenRow> sortedKuchen = new SortedList<>(kuchenData);
        sortedKuchen.comparatorProperty().bind(kuchenTable.comparatorProperty());
        kuchenTable.setItems(sortedKuchen);

        colFach.setSortable(true);
        colHersteller.setSortable(true);
        colInspektion.setSortable(true);
        colHaltbarkeit.setSortable(true);

        setupDragAndDrop();
    }

    private void setupDragAndDrop() {
        kuchenTable.setRowFactory(tv -> {
            TableRow<KuchenRow> row = new TableRow<>();

            row.setOnDragDetected(event -> {
                if (!row.isEmpty()) {
                    Dragboard db = row.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(String.valueOf(row.getItem().getFachnummer()));
                    db.setContent(content);
                    event.consume();
                }
            });

            row.setOnDragOver(event -> {
                if (!row.isEmpty() && event.getDragboard().hasString()) {
                    int sourceFach = Integer.parseInt(event.getDragboard().getString());
                    if (sourceFach != row.getItem().getFachnummer()) {
                        event.acceptTransferModes(TransferMode.MOVE);
                    }
                }
                event.consume();
            });

            row.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                boolean success = false;
                if (automat != null && !row.isEmpty() && db.hasString()) {
                    try {
                        int fachA = Integer.parseInt(db.getString());
                        int fachB = row.getItem().getFachnummer();
                        automat.swapFachnummer(fachA, fachB);
                        setStatus("Fach " + fachA + " und Fach " + fachB + " getauscht.");
                        success = true;
                    } catch (Exception ex) {
                        setStatus("Tausch fehlgeschlagen: " + ex.getMessage());
                    }
                }
                event.setDropCompleted(success);
                event.consume();
            });

            return row;
        });
    }

    @FXML
    private void onHerstellerAnlegen() {
        if (automat == null) return;
        String name = herstellerNameField.getText().trim();
        if (name.isEmpty()) {
            setStatus("Bitte einen Herstellernamen eingeben.");
            return;
        }
        try {
            automat.addHersteller(name);
            herstellerNameField.clear();
            setStatus("Hersteller angelegt: " + name);
        } catch (Exception ex) {
            setStatus("Fehler: " + ex.getMessage());
        }
    }

    @FXML
    private void onHerstellerLoeschen() {
        if (automat == null) return;
        HerstellerRow selected = herstellerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Keinen Hersteller ausgewählt.");
            return;
        }
        try {
            automat.deleteHerstellerRestriktiv(new HerstellerImpl(selected.getName()));
            setStatus("Hersteller gelöscht: " + selected.getName());
        } catch (Exception ex) {
            setStatus("Fehler: " + ex.getMessage());
        }
    }

    @FXML
    private void onKuchenEinfuegen() {
        if (automat == null) return;
        String sorte = kuchenSorteBox.getValue();
        String herstellerName = kuchenHerstellerBox.getValue();
        String preisRaw = preisField.getText().trim().replace(',', '.');
        String naehrwertRaw = naehrwertField.getText().trim();
        String haltbarkeitRaw = haltbarkeitField.getText().trim();
        String allergeneRaw = allergeneField.getText().trim();
        String obstsorte = obstsorteField.getText().trim();
        String kremsorte = kremsorteField.getText().trim();

        if (sorte == null || herstellerName == null || herstellerName.isEmpty()) {
            setStatus("Sorte und Hersteller müssen ausgewählt sein.");
            return;
        }

        insertExecutor.submit(() -> {
            try {
                Hersteller hersteller = new HerstellerImpl(herstellerName);
                BigDecimal preis = new BigDecimal(preisRaw);
                int naehrwert = Integer.parseInt(naehrwertRaw);
                Duration haltbarkeit = Duration.ofHours(Long.parseLong(haltbarkeitRaw));
                Set<Allergen> allergene = parseAllergene(allergeneRaw);

                switch (sorte) {
                    case "Kremkuchen" -> {
                        String krem = kremsorte.isEmpty() ? DEFAULT_KREMSORTE : kremsorte;
                        automat.addKuchen(new KremkuchenImpl(krem, hersteller, allergene, naehrwert, haltbarkeit, preis));
                    }
                    case "Obstkuchen" -> {
                        String obst = obstsorte.isEmpty() ? DEFAULT_OBSTSORTE : obstsorte;
                        automat.addKuchen(new ObstkuchenImpl(obst, hersteller, allergene, naehrwert, haltbarkeit, preis));
                    }
                    case "Obsttorte" -> {
                        String obst = obstsorte.isEmpty() ? DEFAULT_OBSTSORTE : obstsorte;
                        String krem = kremsorte.isEmpty() ? DEFAULT_KREMSORTE : kremsorte;
                        automat.addKuchen(new ObsttorteImpl(krem, obst, hersteller, allergene, naehrwert, haltbarkeit, preis));
                    }
                    default -> throw new IllegalArgumentException("Unbekannte Sorte: " + sorte);
                }

                Platform.runLater(() -> setStatus("Kuchen (" + sorte + ") von " + herstellerName + " eingefügt."));
            } catch (Exception ex) {
                Platform.runLater(() -> setStatus("Einfügen fehlgeschlagen: " + ex.getMessage()));
            }
        });
    }

    @FXML
    private void onKuchenEntfernen() {
        if (automat == null) return;
        KuchenRow selected = kuchenTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Keinen Kuchen ausgewählt.");
            return;
        }
        try {
            automat.deleteKuchen(selected.getFachnummer());
            setStatus("Kuchen aus Fach " + selected.getFachnummer() + " entfernt.");
        } catch (Exception ex) {
            setStatus("Fehler: " + ex.getMessage());
        }
    }

    @FXML
    private void onInspektionSetzen() {
        if (automat == null) return;
        KuchenRow selected = kuchenTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Keinen Kuchen ausgewählt.");
            return;
        }
        try {
            automat.setInspektionsdatum(selected.getFachnummer());
            setStatus("Inspektionsdatum für Fach " + selected.getFachnummer() + " aktualisiert.");
        } catch (Exception ex) {
            setStatus("Fehler: " + ex.getMessage());
        }
    }

    @FXML
    private void onSpeichern() {
        if (automat == null) return;
        String dateiname = validateDateiname(dateiNameField.getText().trim());
        String typ = persistenzTypBox.getValue();
        if (dateiname == null) {
            setStatus("Ungültiger Dateiname (keine Pfade erlaubt).");
            return;
        }
        try {
            if ("JOS".equals(typ)) {
                JosPersistenz.save(automat, dateiname);
            } else if ("JBP".equals(typ)) {
                JbpPersistenz.save(automat, dateiname);
            } else {
                setStatus("Unbekannter Persistenztyp: " + typ);
                return;
            }
            setStatus("Zustand gespeichert (" + typ + ": " + dateiname + ").");
        } catch (Exception ex) {
            setStatus("Speichern fehlgeschlagen: " + ex.getMessage());
        }
    }

    @FXML
    private void onLaden() {
        String dateiname = validateDateiname(dateiNameField.getText().trim());
        String typ = persistenzTypBox.getValue();
        if (dateiname == null) {
            setStatus("Ungültiger Dateiname (keine Pfade erlaubt).");
            return;
        }
        try {
            Geschaeftslogik geladen;
            if ("JOS".equals(typ)) {
                geladen = JosPersistenz.load(dateiname);
            } else if ("JBP".equals(typ)) {
                geladen = JbpPersistenz.load(dateiname);
            } else {
                setStatus("Unbekannter Persistenztyp: " + typ);
                return;
            }
            setAutomat(geladen);
            setStatus("Zustand geladen (" + typ + ": " + dateiname + ").");
        } catch (Exception ex) {
            setStatus("Laden fehlgeschlagen: " + ex.getMessage());
        }
    }

    @FXML
    private void onAktualisieren() {
        refreshAll();
    }

    private void refreshAll() {
        if (automat == null) {
            return;
        }


        List<Kuchen> alleKuchen = automat.eingelagerteKuchen(null);
        kapazitaetLabel.setText(alleKuchen.size() + " / " + automat.getMaxCapacity());

        List<String> enthalten = automat.getAllergene(true);
        List<String> fehlend = automat.getAllergene(false);
        allergeneEnthaltenLabel.setText(enthalten.isEmpty() ? "-" : String.join(", ", enthalten));
        allergeneFehlendLabel.setText(fehlend.isEmpty() ? "-" : String.join(", ", fehlend));


        herstellerData.clear();
        Map<Hersteller, Integer> herstellerMap = automat.getHerstellerMitKuchenAnzahl();
        herstellerMap.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getName()))
                .forEach(e -> herstellerData.add(new HerstellerRow(e.getKey().getName(), e.getValue())));


        kuchenData.clear();
        String filter = filterSorteBox.getValue();
        String filterParam = (filter == null || filter.equals("Alle")) ? null : filter;
        for (Kuchen k : automat.eingelagerteKuchen(filterParam)) {
            if (k instanceof Verkaufsobjekt v) {
                String sorte = bestimmeSorte(k);
                String preisStr = v.getPreis().toPlainString().replace('.', ',');
                long haltbarkeitSek = k.getHaltbarkeit().toSeconds();
                String allergeneStr = k.getAllergene().stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));
                kuchenData.add(new KuchenRow(
                        v.getFachnummer(),
                        sorte,
                        k.getHersteller().getName(),
                        preisStr,
                        k.getNaehrwert(),
                        haltbarkeitSek,
                        v.getInspektionsdatum(),
                        allergeneStr.isEmpty() ? "-" : allergeneStr
                ));
            }
        }

        List<String> namen = herstellerData.stream()
                .map(HerstellerRow::getName)
                .collect(Collectors.toList());
        String previous = kuchenHerstellerBox.getValue();
        kuchenHerstellerBox.setItems(FXCollections.observableArrayList(namen));
        if (previous != null && namen.contains(previous)) {
            kuchenHerstellerBox.setValue(previous);
        } else if (!namen.isEmpty()) {
            kuchenHerstellerBox.getSelectionModel().selectFirst();
        }
    }

    private String bestimmeSorte(Kuchen k) {
        if (k instanceof Obsttorte) return "Obsttorte";
        if (k instanceof Obstkuchen) return "Obstkuchen";
        if (k instanceof Kremkuchen) return "Kremkuchen";
        return k.getClass().getSimpleName();
    }

    private Set<Allergen> parseAllergene(String raw) {
        if (raw.isEmpty() || raw.equals(",")) {
            return Collections.emptySet();
        }
        Set<Allergen> result = EnumSet.noneOf(Allergen.class);
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;
            boolean found = false;
            for (Allergen a : Allergen.values()) {
                if (a.name().equalsIgnoreCase(trimmed)) {
                    result.add(a);
                    found = true;
                    break;
                }
            }
            if (!found) {
                throw new IllegalArgumentException("Unbekanntes Allergen: " + trimmed);
            }
        }
        return result;
    }

    private String validateDateiname(String name) {
        if (name.isEmpty() || name.contains("/") || name.contains("\\") || name.contains("..")) {
            return null;
        }
        return name;
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    public void shutdown() {
        if (automat != null) {
            automat.removeObserver(glObserver);
        }
        insertExecutor.shutdownNow();
    }
}