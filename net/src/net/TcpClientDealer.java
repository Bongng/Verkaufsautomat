package net;

import cli.*;
import domainLogic.KuchenAbstract;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class TcpClientDealer implements CliListener {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public TcpClientDealer(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    private void send(NetRequest req) {
        try {
            out.writeObject(req);
            out.flush();
            out.reset();
            NetResponse res = (NetResponse) in.readObject();
            System.out.println(res.nachricht);
        } catch (Exception e) {
            System.out.println("Fehler bei TCP Verbindung: " + e.getMessage());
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