package br.com.luanlana;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import br.com.luanlana.ClientHandler;

public class ChatServer {

    private ServerSocket serverSocket;

    public ChatServer(ServerSocket socket) {
        this.serverSocket = socket;
    }

    public void startServer() {
        try {
            while (!serverSocket.isClosed()) {
                Socket socketclient = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socketclient);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        } catch (IOException e) {
            System.out.println("Erro no servidor: " + e.getMessage());
        }
    }

    public void closeServerSocket() {
        try {
            if (this.serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {
        ServerSocket mainSocket = new ServerSocket(1324);
        ChatServer server = new ChatServer(mainSocket);
        System.out.println("Servidor iniciado");
        server.startServer();
    }
}
