package net;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class TcpServer {
    private int port;
    private RequestHandler handler;

    public TcpServer(int port, RequestHandler handler) {
        this.port = port;
        this.handler = handler;
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("TCP Server gestartet auf Port " + port);

        while (true) {
            Socket socket = serverSocket.accept();
            System.out.println("Client verbunden: " + socket.getRemoteSocketAddress());

            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    handleClient(socket);
                }
            });
            t.start();
        }
    }

    private void handleClient(Socket socket) {
        try {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                NetRequest req = (NetRequest) in.readObject();
                NetResponse res = handler.handle(req);
                out.writeObject(res);
                out.flush();
                out.reset();
            }
        } catch (EOFException e) {
            System.out.println("Client hat Verbindung getrennt.");
        } catch (Exception e) {
            System.out.println("Fehler beim Client: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}