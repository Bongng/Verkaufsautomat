package net;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;

public class UdpServer {
    private int port;
    private RequestHandler handler;
    private Map<String, Long> letzteSeq = new HashMap<>();
    private Map<String, NetResponse> letzteAntwort = new HashMap<>();

    public UdpServer(int port, RequestHandler handler) {
        this.port = port;
        this.handler = handler;
    }

    public void start() throws IOException {
        DatagramSocket socket = new DatagramSocket(port);
        System.out.println("UDP Server gestartet auf Port " + port);
        byte[] buf = new byte[65000];

        while (true) {
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);

            try {
                ByteArrayInputStream bais = new ByteArrayInputStream(packet.getData(), packet.getOffset(), packet.getLength());
                ObjectInputStream in = new ObjectInputStream(bais);
                NetRequest req = (NetRequest) in.readObject();

                InetAddress addr = packet.getAddress();
                int clientPort = packet.getPort();
                String key = addr.getHostAddress() + ":" + clientPort;

                long vorher = letzteSeq.getOrDefault(key, -1L);
                NetResponse res;

                if (req.seq < vorher) {
                    continue;
                } else if (req.seq == vorher) {
                    res = letzteAntwort.get(key);
                } else {
                    res = handler.handle(req);
                    res.seq = req.seq;
                    letzteSeq.put(key, req.seq);
                    letzteAntwort.put(key, res);
                }

                if (res != null) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ObjectOutputStream out = new ObjectOutputStream(baos);
                    out.writeObject(res);
                    out.flush();
                    byte[] data = baos.toByteArray();
                    DatagramPacket antwort = new DatagramPacket(data, data.length, addr, clientPort);
                    socket.send(antwort);
                }
            } catch (Exception e) {
                System.out.println("UDP Fehler: " + e.getMessage());
            }
        }
    }
}