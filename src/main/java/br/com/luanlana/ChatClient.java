package br.com.luanlana;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    private Socket socket;
    private BufferedWriter bufferedWriter;
    private BufferedReader bufferedReader;
    private String username;

    public ChatClient(Socket socket, String username) {
        try {
            this.socket = socket;
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.username = username;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendMessage() {
        try {
            bufferedWriter.write(username);
            bufferedWriter.newLine();
            bufferedWriter.flush();

            Scanner scanner = new Scanner(System.in);

            while (!socket.isClosed()) {
                try {
                    String messageToSend = scanner.nextLine();
                    bufferedWriter.write(username + ": " + messageToSend);
                    bufferedWriter.newLine();
                    bufferedWriter.flush();
                } catch (IOException e) {
                    System.out.println("Conexão perdida. Encerrando cliente.");
                    close(socket, bufferedReader, bufferedWriter);
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao enviar mensagem inicial: " + e.getMessage());
            close(socket, bufferedReader, bufferedWriter);
        }
    }

    public void listen() {
        new Thread(() -> {
            String groupMessage;

            try {
                while ((groupMessage = bufferedReader.readLine()) != null) {
                    System.out.println(groupMessage);
                }
            } catch (IOException e) {
                System.out.println("Conexão encerrada pelo servidor.");
            } finally {
                close(socket, bufferedReader, bufferedWriter);
            }
        }).start();
    }

    public void close(Socket socket, BufferedReader br, BufferedWriter bw) {
        try {
            if (socket != null) {
                socket.close();
            }

            if (br != null) {
                br.close();
            }
            if (bw != null) {
                bw.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Digite seu nome para o chat: ");
        String username = scanner.nextLine();
        Socket socket = new Socket("localhost", 1324);
        ChatClient client = new ChatClient(socket, username);
        client.listen();
        client.sendMessage();
    }
}
