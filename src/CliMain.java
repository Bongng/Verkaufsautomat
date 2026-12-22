import cli.AllergenBeobachter;
import cli.Cli;
import cli.CliDealer;
import cli.KapazitaetsBeobachter;
import domainLogic.Geschaeftslogik;
import net.TcpClientDealer;
import net.UdpClientDealer;

public class CliMain {
    public static void main(String[] args) {
        int cap = 10;
        Cli cli = new Cli();

        if (args.length > 0) {
            String arg = args[0].trim().toUpperCase();
            if (arg.equals("TCP") || arg.equals("UDP")) {
                try {
                    if (arg.equals("TCP")) {
                        cli.addListener(new TcpClientDealer("localhost", ServerMain.PORT));
                    } else {
                        cli.addListener(new UdpClientDealer("localhost", ServerMain.PORT));
                    }
                    cli.start();
                } catch (Exception e) {
                    System.out.println("Verbindungsfehler: " + e.getMessage());
                }
                return;
            }

            try {
                cap = Integer.parseInt(arg);
                if (cap < 0) {
                    System.out.println("Kapazität darf nicht negativ sein.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Ungültiges Argument: " + args[0]);
                return;
            }
        }

        Geschaeftslogik g = new Geschaeftslogik(cap);
        CliDealer dealer = new CliDealer(g);

        dealer.addObserver(new KapazitaetsBeobachter(g));
        dealer.addObserver(new AllergenBeobachter(g));

        cli.addListener(dealer);
        cli.start();
    }
}