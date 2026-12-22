package cli;

import cli.ListHerstellerEvent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertSame;

class ListHerstellerEventTest {

    @Test
    void konstruktorSetztSource() {
        Object source = new Object();
        ListHerstellerEvent event = new ListHerstellerEvent(source);
        assertSame(source, event.getSource());
    }
}