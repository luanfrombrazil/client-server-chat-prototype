package br.com.luanlana;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientHandler implements Runnable {

    public static List<ClientHandler> handlers = new ArrayList<>();

    private Socket socket;
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private String username;

    public ClientHandler(Socket socket) {
        try {
            this.socket = socket;
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.username = bufferedReader.readLine();

            handlers.add(this);
            broadcastMessage("SERVER: " + username + " entrou no chat!");
        } catch (IOException e) {
            e.printStackTrace();
            close(socket, bufferedReader, bufferedWriter);
        }
    }

    @Override
    public void run() {
        String messageFromClient;

        try {
            while (socket.isConnected() && (messageFromClient = bufferedReader.readLine()) != null) {
                broadcastMessage(messageFromClient);
            }
        } catch (IOException e) {
            // Pode ocorrer quando cliente desconectar abruptamente
        } finally {
            close(socket, bufferedReader, bufferedWriter);
        }
    }

    public void broadcastMessage(String message) {
        for (ClientHandler client : handlers) {
            try {
                if (!client.username.equals(this.username)) {
                    client.bufferedWriter.write(message);
                    client.bufferedWriter.newLine();
                    client.bufferedWriter.flush();
                }
            } catch (IOException e) {
                close(client.socket, client.bufferedReader, client.bufferedWriter);
            }
        }
    }

    public void removeHandler() {
        handlers.remove(this);
        broadcastMessage("SERVER: " + username + " saiu.");
    }

    public void close(Socket socket, BufferedReader br, BufferedWriter bw) {
        removeHandler();
        try {
            if (socket != null) socket.close();
            if (br != null) br.close();
            if (bw != null) bw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
