package net;

import domainLogic.Geschaeftslogik;
import domainLogic.HerstellerImpl;
import domainLogic.ObstkuchenImpl;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RequestHandlerTest {

    @Test
    void handleAddHerstellerReturnsSuccess() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("addHersteller");
        req.text = "Baeckerei";

        NetResponse res = handler.handle(req);
        assertEquals("Hersteller hinzugefügt: Baeckerei", res.nachricht);
    }

    @Test
    void handleInsertWithNullKuchenReturnsError() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("insert");
        req.kuchen = null;

        NetResponse res = handler.handle(req);
        assertEquals("Kuchen darf nicht null sein!", res.nachricht);
    }

    @Test
    void handleInsertWithValidKuchenReturnsSuccess() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        g.addHersteller("Baeckerei");
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("insert");
        req.kuchen = new ObstkuchenImpl(
                "Apfel",
                new HerstellerImpl("Baeckerei"),
                List.of(),
                300,
                Duration.ofHours(10),
                BigDecimal.valueOf(2.50)
        );

        NetResponse res = handler.handle(req);
        assertTrue(res.ok);
    }

    @Test
    void handleListHerstellerWhenEmptyReturnsMessage() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("listHersteller");

        NetResponse res = handler.handle(req);
        assertEquals("Keine Hersteller vorhanden!", res.nachricht);
    }

    @Test
    void handleListHerstellerReturnsFormattedHersteller() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        g.addHersteller("Baeckerei");
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("listHersteller");

        NetResponse res = handler.handle(req);
        assertEquals("Baeckerei: 0", res.nachricht);
    }

    @Test
    void handleListKuchenWhenEmptyReturnsMessage() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("listKuchen");
        req.text = null;

        NetResponse res = handler.handle(req);
        assertEquals("Keine passenden Kuchen im Automat!", res.nachricht);
    }

    @Test
    void handleListAllergeneEnthaltenReturnsPrefix() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("listAllergene");
        req.enthalten = true;

        NetResponse res = handler.handle(req);
        assertTrue(res.nachricht.startsWith("Vorhandene Allergene:"));
    }

    @Test
    void handleDeleteHerstellerReturnsSuccess() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        g.addHersteller("Baeckerei");
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("deleteHersteller");
        req.text = "Baeckerei";

        NetResponse res = handler.handle(req);
        assertEquals("Hersteller gelöscht: Baeckerei", res.nachricht);
    }

    @Test
    void handlePersistenzInvalidCommandReturnsFalse() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("persistenz");
        req.text = "invalid";
        req.text2 = "XML";

        NetResponse res = handler.handle(req);
        assertFalse(res.ok);
    }

    @Test
    void handleUnknownAktionReturnsError() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetRequest req = new NetRequest("gibtsNicht");

        NetResponse res = handler.handle(req);
        assertEquals("Unbekannte Aktion: gibtsNicht", res.nachricht);
    }

    @Test
    void handleNullRequestReturnsErrorResponse() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        RequestHandler handler = new RequestHandler(g);

        NetResponse res = handler.handle(null);
        assertFalse(res.ok);
    }
}