package cli;

import domainLogic.HerstellerImpl;
import domainLogic.KremkuchenImpl;
import domainLogic.KuchenAbstract;
import domainLogic.ObstkuchenImpl;
import domainLogic.ObsttorteImpl;
import kuchen.Allergen;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

public class Cli {
    private enum Modus { NONE, INSERT, READ, UPDATE, DELETE, PERSISTENZ }

    private final Scanner scanner;
    private boolean running;
    private Modus modus = Modus.NONE;
    private final List<CliListener> listeners = new ArrayList<>();

    public Cli() {
        scanner = new Scanner(System.in);
        running = true;
    }

    public void addListener(CliListener l) {
        if (l != null) {
            this.listeners.add(l);
        }
    }

    public void start() {
        while (running && scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isBlank()) {
                continue;
            }

            if (line.startsWith(":")) {
                wechselModus(line);
                continue;
            }

            switch (modus) {
                case INSERT -> handleInsert(line);
                case READ -> handleRead(line);
                case UPDATE -> handleUpdate(line);
                case DELETE -> handleDelete(line);
                case PERSISTENZ -> handlePersistenz(line);
                case NONE -> System.out.println("Kein Modus gewählt (:c, :r, :u, :d, :p, :x)");
            }
        }
    }

    private void wechselModus(String cmd) {
        switch (cmd) {
            case ":c" -> modus = Modus.INSERT;
            case ":r" -> modus = Modus.READ;
            case ":u" -> modus = Modus.UPDATE;
            case ":d" -> modus = Modus.DELETE;
            case ":p" -> modus = Modus.PERSISTENZ;
            case ":x" -> running = false;
            default -> System.out.println("Unbekannter Modus: " + cmd);
        }
    }

    private void handleInsert(String line) {
        String[] parts = line.split("\\s+");

        if (parts.length == 1) {
            AddHerstellerEvent event = new AddHerstellerEvent(this, parts[0]);
            for (CliListener l : listeners) {
                l.ifAddHersteller(event);
            }
            return;
        }

        if (parts.length < 6) {
            System.out.println("Zu wenige Parameter für Kuchen!");
            return;
        }

        try {
            String sorte = parts[0];
            HerstellerImpl hersteller = new HerstellerImpl(parts[1]);
            BigDecimal preis = new BigDecimal(parts[2].replace(",", "."));
            int naehrwert = Integer.parseInt(parts[3]);
            Duration haltbarkeit = Duration.ofHours(Long.parseLong(parts[4]));
            Collection<Allergen> allergene = parseAllergene(parts[5]);

            KuchenAbstract k;
            if (sorte.equals("Kremkuchen")) {
                String kremsorte = parts.length >= 7 ? parts[6] : "Standard";
                k = new KremkuchenImpl(kremsorte, hersteller, allergene, naehrwert, haltbarkeit, preis);
            } else if (sorte.equals("Obstkuchen")) {
                String obstsorte = parts.length >= 7 ? parts[6] : "Apfel";
                k = new ObstkuchenImpl(obstsorte, hersteller, allergene, naehrwert, haltbarkeit, preis);
            } else if (sorte.equals("Obsttorte")) {
                String obstsorte = parts.length >= 7 ? parts[6] : "Apfel";
                String kremsorte = parts.length >= 8 ? parts[7] : "Sahne";
                k = new ObsttorteImpl(kremsorte, obstsorte, hersteller, allergene, naehrwert, haltbarkeit, preis);
            } else {
                System.out.println("Unbekannte Kuchensorte: " + sorte);
                return;
            }

            InsertEvent event = new InsertEvent(this, k);
            for (CliListener l : listeners) {
                l.ifInsert(event);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ungültige Eingabe: " + e.getMessage());
        }
    }

    private Collection<Allergen> parseAllergene(String input) {
        Collection<Allergen> result = new ArrayList<>();
        if (input.equals(",")) {
            return result;
        }
        String[] tokens = input.split(",");
        for (String t : tokens) {
            if (!t.isBlank()) {
                result.add(Allergen.valueOf(t.trim()));
            }
        }
        return result;
    }

    private void handleRead(String line) {
        String[] parts = line.split("\\s+");
        if (parts[0].equals("hersteller")) {
            ListHerstellerEvent event = new ListHerstellerEvent(this);
            for (CliListener l : listeners) {
                l.ifListHersteller(event);
            }
        } else if (parts[0].equals("kuchen")) {
            String filter = parts.length >= 2 ? parts[1] : null;
            ListEvent event = new ListEvent(this, filter);
            for (CliListener l : listeners) {
                l.ifList(event);
            }
        } else if (parts[0].equals("allergene")) {
            if (parts.length < 2 || (!parts[1].equals("i") && !parts[1].equals("e"))) {
                System.out.println("Verwendung: allergene i|e");
                return;
            }
            boolean enthalten = parts[1].equals("i");
            ListAllergeneEvent event = new ListAllergeneEvent(this, enthalten);
            for (CliListener l : listeners) {
                l.ifListAllergene(event);
            }
        } else {
            System.out.println("Unbekannter Anzeigebefehl: " + parts[0]);
        }
    }

    private void handleUpdate(String line) {
        try {
            int fachnummer = Integer.parseInt(line);
            InspectEvent event = new InspectEvent(this, fachnummer);
            for (CliListener l : listeners) {
                l.ifInspect(event);
            }
        } catch (NumberFormatException e) {
            System.out.println("Fachnummer muss eine Zahl sein!");
        }
    }

    private void handleDelete(String line) {
        try {
            int fachnummer = Integer.parseInt(line);
            DeleteEvent event = new DeleteEvent(this, fachnummer);
            for (CliListener l : listeners) {
                l.ifDelete(event);
            }
        } catch (NumberFormatException e) {
            DeleteHerstellerEvent event = new DeleteHerstellerEvent(this, line);
            for (CliListener l : listeners) {
                l.ifDeleteHersteller(event);
            }
        }
    }

    private void handlePersistenz(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            System.out.println("Verwendung: save|load JOS|JBP");
            return;
        }
        String aktion = parts[0];
        String typ = parts[1];
        if ((!aktion.equals("save") && !aktion.equals("load")) || (!typ.equals("JOS") && !typ.equals("JBP"))) {
            System.out.println("Verwendung: save|load JOS|JBP");
            return;
        }
        PersistenzEvent event = new PersistenzEvent(this, aktion, typ);
        for (CliListener l : listeners) {
            l.ifPersistenz(event);
        }
    }
}