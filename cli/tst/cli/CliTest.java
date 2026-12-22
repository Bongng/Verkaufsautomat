package cli;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class CliTest {

    private InputStream originalIn;

    @BeforeEach
    void backupIn() {
        originalIn = System.in;
    }

    @AfterEach
    void restoreIn() {
        System.setIn(originalIn);
    }

    @Test
    void insertHerstellerUeberCliRuftListenerMitNamenAuf() {
        System.setIn(new ByteArrayInputStream(":c\nCoppenrath\n:x\n".getBytes(StandardCharsets.UTF_8)));
        Cli cli = new Cli();
        CliListener listener = mock(CliListener.class);
        cli.addListener(listener);

        cli.start();

        verify(listener).ifAddHersteller(argThat(e -> "Coppenrath".equals(e.getName())));
    }

    @Test
    void readHerstellerUeberCliRuftListenerAuf() {
        System.setIn(new ByteArrayInputStream(":r\nhersteller\n:x\n".getBytes(StandardCharsets.UTF_8)));
        Cli cli = new Cli();
        CliListener listener = mock(CliListener.class);
        cli.addListener(listener);

        cli.start();

        verify(listener).ifListHersteller(any(ListHerstellerEvent.class));
    }

    @Test
    void addListenerMitNullWirdIgnoriert() {
        System.setIn(new ByteArrayInputStream(":r\nhersteller\n:x\n".getBytes(StandardCharsets.UTF_8)));
        Cli cli = new Cli();
        CliListener listener = mock(CliListener.class);
        cli.addListener(null);
        cli.addListener(listener);

        cli.start();

        verify(listener).ifListHersteller(any(ListHerstellerEvent.class));
    }

    @Test
    void leereZeileWirdUebersprungen() {
        System.setIn(new ByteArrayInputStream("\n   \n:c\nDrOetker\n:x\n".getBytes(StandardCharsets.UTF_8)));
        Cli cli = new Cli();
        CliListener listener = mock(CliListener.class);
        cli.addListener(listener);

        cli.start();

        verify(listener).ifAddHersteller(any(AddHerstellerEvent.class));
    }

    @Test
    void beendenOhneModusRuftKeinenListenerAuf() {
        System.setIn(new ByteArrayInputStream(":x\n".getBytes(StandardCharsets.UTF_8)));
        Cli cli = new Cli();
        CliListener listener = mock(CliListener.class);
        cli.addListener(listener);

        cli.start();

        verify(listener, never()).ifAddHersteller(any());
    }
}