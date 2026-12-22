package sim;

import domainLogic.Geschaeftslogik;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StatusMonitorTest {

    @Test
    void runSetztInterruptFlagBeiAbbruch() {
        Geschaeftslogik g = new Geschaeftslogik(5);
        StatusMonitor monitor = new StatusMonitor(g, 100);

        Thread.currentThread().interrupt();
        monitor.run();
        boolean interrupted = Thread.interrupted();

        assertTrue(interrupted);
    }
}