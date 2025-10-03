package controllers;

import java.io.*;
import java.net.*;
import java.util.regex.*;

public class SimpleIPv6Proxy {

    public static void main(String[] args) {
        String ipv6Address = "192.168.1.18"; // Địa chỉ IPv6 của proxy
        int proxyPort = 8080; // Cổng proxy

        try (ServerSocket serverSocket = new ServerSocket(proxyPort, 50, InetAddress.getByName(ipv6Address))) {
            System.out.println("Proxy đang lắng nghe trên: " + ipv6Address + ":" + proxyPort);

            while (true) {
                // Chấp nhận kết nối từ client
                Socket clientSocket = serverSocket.accept();
                System.out.println("Kết nối mới từ: " + clientSocket.getInetAddress());

                // Khởi tạo một thread mới để xử lý kết nối của client
                new Thread(new ProxyHandler(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Class xử lý kết nối từ client và chuyển tiếp dữ liệu
    static class ProxyHandler implements Runnable {
        private Socket clientSocket;

        public ProxyHandler(Socket clientSocket) {
            this.clientSocket = clientSocket;
        }

        @Override
        public void run() {
            try {
                // Mở luồng input/output với client
                InputStream clientInput = clientSocket.getInputStream();
                OutputStream clientOutput = clientSocket.getOutputStream();

                // Đọc yêu cầu HTTP từ client (Chrome)
                BufferedReader reader = new BufferedReader(new InputStreamReader(clientInput));
                String line = reader.readLine();
                if (line != null && line.startsWith("GET")) {
                    // Trích xuất thông tin URL và cổng từ request (ví dụ: "GET
                    // http://example.com:80 HTTP/1.1")
                    Pattern pattern = Pattern.compile("GET (http://[^ ]+)");
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        String url = matcher.group(1); // Lấy URL
                        System.out.println("URL đích: " + url);

                        // Trích xuất địa chỉ IP và cổng từ URL
                        URL parsedUrl = new URL(url);
                        String host = parsedUrl.getHost(); // Địa chỉ host
                        int port = parsedUrl.getPort() == -1 ? 80 : parsedUrl.getPort(); // Cổng, mặc định 80 nếu không
                                                                                         // có cổng

                        // Kết nối đến server đích thông qua địa chỉ và cổng trích xuất
                        Socket serverSocket = new Socket(host, port);
                        System.out.println("Kết nối tới server đích: " + host + ":" + port);

                        // Mở các luồng dữ liệu giữa client và server
                        InputStream serverInput = serverSocket.getInputStream();
                        OutputStream serverOutput = serverSocket.getOutputStream();

                        // Chuyển tiếp dữ liệu giữa client và server
                        Thread clientToServer = new Thread(() -> forwardData(clientInput, serverOutput));
                        Thread serverToClient = new Thread(() -> forwardData(serverInput, clientOutput));

                        clientToServer.start();
                        serverToClient.start();

                        // Chờ cho các luồng hoàn thành
                        clientToServer.join();
                        serverToClient.join();
                    }
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        // Hàm chuyển tiếp dữ liệu giữa 2 luồng
        private void forwardData(InputStream input, OutputStream output) {
            try {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                    output.flush();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
