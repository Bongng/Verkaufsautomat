package net;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NetRequestTest {

    @Test
    void constructorSetsAktion() {
        NetRequest req = new NetRequest("addHersteller");
        assertEquals("addHersteller", req.aktion);
    }
}