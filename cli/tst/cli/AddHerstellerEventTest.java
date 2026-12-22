package cli;

import cli.AddHerstellerEvent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AddHerstellerEventTest {

    @Test
    void getNameGibtUebergebenenNamenZurueck() {
        AddHerstellerEvent event = new AddHerstellerEvent(this, "Bahlsen");
        assertEquals("Bahlsen", event.getName());
    }
}