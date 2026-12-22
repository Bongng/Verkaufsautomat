package net;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NetResponseTest {

    @Test
    void constructorSetsOkTrue() {
        NetResponse res = new NetResponse(true, "Alles gut");
        assertTrue(res.ok);
    }

    @Test
    void constructorSetsNachricht() {
        NetResponse res = new NetResponse(false, "Fehler");
        assertEquals("Fehler", res.nachricht);
    }
}