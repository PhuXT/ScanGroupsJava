package controllers;

import java.io.*;
import java.net.*;

public class SimpleProxyServer {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        String ipv6Address = "192.168.1.18"; // Địa chỉ IPv6 của proxy
        int proxyPort = 8080; // Cổng proxy

        try (ServerSocket serverSocket = new ServerSocket(proxyPort, 50, InetAddress.getByName(ipv6Address))) {
            System.out.println("Proxy đang lắng nghe trên: " + ipv6Address + ":" + proxyPort);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (
                InputStream clientInput = clientSocket.getInputStream();
                OutputStream clientOutput = clientSocket.getOutputStream();
                BufferedReader clientReader = new BufferedReader(new InputStreamReader(clientInput));
                PrintWriter clientWriter = new PrintWriter(clientOutput, true)) {
            // Đọc request từ client
            String requestLine = clientReader.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                sendErrorResponse(clientWriter);
                return;
            }

            System.out.println("Request from client: " + requestLine);

            // Phân tích request
            String[] parts = requestLine.split(" ");
            if (parts.length < 2) {
                sendErrorResponse(clientWriter);
                return;
            }
            String method = parts[0];
            String url = parts[1];

            // Xác định host và port
            URL targetUrl = new URL(url);
            String host = targetUrl.getHost();
            int port = targetUrl.getPort() == -1 ? 80 : targetUrl.getPort();

            // Kết nối tới server đích
            try (Socket serverSocket = new Socket(host, port)) {
                InputStream serverInput = serverSocket.getInputStream();
                OutputStream serverOutput = serverSocket.getOutputStream();

                // Gửi request tới server đích
                PrintWriter serverWriter = new PrintWriter(serverOutput, true);
                serverWriter.println(requestLine);
                String header;
                while (!(header = clientReader.readLine()).isEmpty()) {
                    serverWriter.println(header);
                }
                serverWriter.println();

                // Nhận phản hồi từ server và gửi lại client
                BufferedReader serverReader = new BufferedReader(new InputStreamReader(serverInput));
                String serverResponseLine;
                while ((serverResponseLine = serverReader.readLine()) != null) {
                    clientWriter.println(serverResponseLine);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void sendErrorResponse(PrintWriter clientWriter) {
        clientWriter.println("HTTP/1.1 400 Bad Request");
        clientWriter.println();
    }
}
