import domainLogic.Geschaeftslogik;
import net.RequestHandler;
import net.TcpServer;
import net.UdpServer;

public class ServerMain {
    public static final int PORT = 5000;

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Bitte Protokoll (TCP/UDP) und Kapazität angeben!");
            return;
        }

        String protokoll = args[0].trim().toUpperCase();
        int cap;
        try {
            cap = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.out.println("Ungültige Kapazität!");
            return;
        }

        Geschaeftslogik g = new Geschaeftslogik(cap);
        RequestHandler handler = new RequestHandler(g);

        try {
            if (protokoll.equals("TCP")) {
                new TcpServer(PORT, handler).start();
            } else if (protokoll.equals("UDP")) {
                new UdpServer(PORT, handler).start();
            } else {
                System.out.println("Unbekanntes Protokoll: " + protokoll);
            }
        } catch (Exception e) {
            System.out.println("Serverfehler: " + e.getMessage());
        }
    }
}