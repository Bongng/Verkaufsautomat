package net;

import cli.*;
import domainLogic.KuchenAbstract;

import java.io.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;

public class UdpClientDealer implements CliListener {
    private DatagramSocket socket;
    private InetAddress addr;
    private int port;
    private long seq = 1;

    public UdpClientDealer(String host, int port) throws IOException {
        this.socket = new DatagramSocket();
        this.socket.setSoTimeout(1000);
        this.addr = InetAddress.getByName(host);
        this.port = port;
    }

    private void send(NetRequest req) {
        req.seq = seq++;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(baos);
            out.writeObject(req);
            out.flush();
            byte[] data = baos.toByteArray();

            DatagramPacket packet = new DatagramPacket(data, data.length, addr, port);
            byte[] buf = new byte[65000];

            for (int versuch = 1; versuch <= 5; versuch++) {
                socket.send(packet);
                try {
                    while (true) {
                        DatagramPacket antwort = new DatagramPacket(buf, buf.length);
                        socket.receive(antwort);
                        ByteArrayInputStream bais = new ByteArrayInputStream(antwort.getData(), antwort.getOffset(), antwort.getLength());
                        ObjectInputStream in = new ObjectInputStream(bais);
                        NetResponse res = (NetResponse) in.readObject();
                        if (res.seq == req.seq) {
                            System.out.println(res.nachricht);
                            return;
                        }
                    }
                } catch (SocketTimeoutException e) {
                    if (versuch == 5) {
                        System.out.println("Keine Antwort vom Server (UDP).");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Fehler bei UDP Verbindung: " + e.getMessage());
        }
    }

    @Override
    public void ifAddHersteller(AddHerstellerEvent e) {
        NetRequest req = new NetRequest("addHersteller");
        req.text = e.getName();
        send(req);
    }

    @Override
    public void ifInsert(InsertEvent e) {
        if (e.getKuchen() instanceof KuchenAbstract ku) {
            NetRequest req = new NetRequest("insert");
            req.kuchen = ku;
            send(req);
        } else {
            System.out.println("Kuchen ist kein KuchenAbstract!");
        }
    }

    @Override
    public void ifDelete(DeleteEvent e) {
        NetRequest req = new NetRequest("delete");
        req.fachnummer = e.getFachnummer();
        send(req);
    }

    @Override
    public void ifDeleteHersteller(DeleteHerstellerEvent e) {
        NetRequest req = new NetRequest("deleteHersteller");
        req.text = e.getName();
        send(req);
    }

    @Override
    public void ifInspect(InspectEvent e) {
        NetRequest req = new NetRequest("inspect");
        req.fachnummer = e.getFachnummer();
        send(req);
    }

    @Override
    public void ifList(ListEvent e) {
        NetRequest req = new NetRequest("listKuchen");
        req.text = e.getSorte();
        send(req);
    }

    @Override
    public void ifListHersteller(ListHerstellerEvent e) {
        NetRequest req = new NetRequest("listHersteller");
        send(req);
    }

    @Override
    public void ifListAllergene(ListAllergeneEvent e) {
        NetRequest req = new NetRequest("listAllergene");
        req.enthalten = e.isEnthalten();
        send(req);
    }

    @Override
    public void ifPersistenz(PersistenzEvent e) {
        NetRequest req = new NetRequest("persistenz");
        req.text = e.getAktion();
        req.text2 = e.getTyp();
        send(req);
    }
}