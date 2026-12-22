package net;

import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import domainLogic.KuchenAbstract;
import io.JbpPersistenz;
import io.JosPersistenz;
import kuchen.Kuchen;
import verwaltung.Hersteller;

import java.util.List;
import java.util.Map;

public class RequestHandler {
    private Geschaeftslogik g;

    public RequestHandler(Geschaeftslogik g) {
        this.g = g;
    }

    public synchronized NetResponse handle(NetRequest req) {
        try {
            if (req.aktion.equals("addHersteller")) {
                g.addHersteller(req.text);
                return new NetResponse(true, "Hersteller hinzugefügt: " + req.text);
            } else if (req.aktion.equals("insert")) {
                if (req.kuchen == null) {
                    return new NetResponse(false, "Kuchen darf nicht null sein!");
                }
                g.addKuchen(req.kuchen);
                return new NetResponse(true, "Kuchen wurde im Fach " + req.kuchen.getFachnummer() + " hinzugefügt");
            } else if (req.aktion.equals("delete")) {
                g.deleteKuchen(req.fachnummer);
                return new NetResponse(true, "Kuchen im Fach " + req.fachnummer + " wurde gelöscht");
            } else if (req.aktion.equals("deleteHersteller")) {
                g.deleteHerstellerRestriktiv(new HerstellerImpl(req.text));
                return new NetResponse(true, "Hersteller gelöscht: " + req.text);
            } else if (req.aktion.equals("inspect")) {
                g.setInspektionsdatum(req.fachnummer);
                return new NetResponse(true, "Inspektionsdatum wurde vergeben an dem Kuchen im Fach: " + req.fachnummer);
            } else if (req.aktion.equals("listKuchen")) {
                List<Kuchen> kuchen = g.eingelagerteKuchen(req.text);
                if (kuchen == null || kuchen.isEmpty()) {
                    return new NetResponse(true, "Keine passenden Kuchen im Automat!");
                }
                String out = "";
                for (Kuchen k : kuchen) {
                    if (k instanceof KuchenAbstract ku) {
                        if (!out.isEmpty()) {
                            out += "\n";
                        }
                        out += "Fach: " + ku.getFachnummer()
                                + "; Sorte: " + ku.getClass().getSimpleName()
                                + "; Inspektionsdatum: " + ku.getInspektionsdatum()
                                + "; Haltbarkeit (s): " + ku.getHaltbarkeit().toSeconds();
                    }
                }
                return new NetResponse(true, out);
            } else if (req.aktion.equals("listHersteller")) {
                Map<Hersteller, Integer> map = g.getHerstellerMitKuchenAnzahl();
                if (map == null || map.isEmpty()) {
                    return new NetResponse(true, "Keine Hersteller vorhanden!");
                }
                String out = "";
                for (Map.Entry<Hersteller, Integer> entry : map.entrySet()) {
                    if (!out.isEmpty()) {
                        out += "\n";
                    }
                    out += entry.getKey().getName() + ": " + entry.getValue();
                }
                return new NetResponse(true, out);
            } else if (req.aktion.equals("listAllergene")) {
                List<String> allergene = g.getAllergene(req.enthalten);
                return new NetResponse(true, (req.enthalten ? "Vorhandene" : "Fehlende") + " Allergene: " + allergene);
            } else if (req.aktion.equals("persistenz")) {
                if (req.text.equals("save")) {
                    if (req.text2.equals("JOS")) {
                        JosPersistenz.save(g);
                        return new NetResponse(true, "Zustand mit JOS gespeichert.");
                    } else if (req.text2.equals("JBP")) {
                        JbpPersistenz.save(g);
                        return new NetResponse(true, "Zustand mit JBP gespeichert.");
                    }
                } else if (req.text.equals("load")) {
                    if (req.text2.equals("JOS")) {
                        g = JosPersistenz.load();
                        return new NetResponse(true, "Zustand mit JOS geladen.");
                    } else if (req.text2.equals("JBP")) {
                        g = JbpPersistenz.load();
                        return new NetResponse(true, "Zustand mit JBP geladen.");
                    }
                }
                return new NetResponse(false, "Ungültiger Persistenzbefehl!");
            } else {
                return new NetResponse(false, "Unbekannte Aktion: " + req.aktion);
            }
        } catch (Exception e) {
            return new NetResponse(false, e.getMessage());
        }
    }
}