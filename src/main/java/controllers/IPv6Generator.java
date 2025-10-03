
// Hướng dẫn cấu hình
// Cài đặt https://3proxy.ru/download/stable/
// giải nén trưc tiếp ổ C
// C:\3proxy-0.9.3-x64\bin64\3proxy.exe C:\3proxy-0.9.3-x64\bin64\3proxy.cfg
// Cách chạy trên cmd:   

package controllers;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class IPv6Generator {

    // Hàm để tạo một phần mở rộng ngẫu nhiên cho IPv6
    private static String generateSuffix() {
        Random random = new Random();
        StringBuilder suffix = new StringBuilder();

        // Tạo 8 nhóm 16-bit (4 ký tự hex cho mỗi nhóm)
        for (int i = 0; i < 8; i++) {
            int group = random.nextInt(0x10000); // Giá trị ngẫu nhiên từ 0x0000 đến 0xFFFF
            suffix.append(String.format("%4s", Integer.toHexString(group)).replace(' ', '0'));
            if (i < 7) {
                suffix.append(":"); // Thêm dấu ":" giữa các nhóm
            }
        }

        return suffix.toString();
    }

    // Hàm tạo IPv6 từ prefix và phần mở rộng ngẫu nhiên
    private static String generateIPv6(String prefix) {
        String suffix = generateSuffix();
        return prefix + ":" + suffix;
    }

    // Hàm thực thi lệnh hệ thống để thêm địa chỉ IPv6 vào giao diện mạng
    private static void addIPv6ToInterface(String interfaceName, String ipv6Address) {
        try {
            String command = "netsh interface ipv6 add address \"" + interfaceName + "\" " + ipv6Address;
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor(); // Chờ lệnh hoàn tất
            System.out.println("Địa chỉ IPv6 " + ipv6Address + " đã được thêm vào " + interfaceName);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        String prefix = "2402:800:61c5:f1f8"; // Prefix cố định
        String interfaceName = "Ethernet"; // Tên giao diện mạng (có thể thay đổi tùy vào hệ thống)

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("D:\\MyTool\\Swing\\Proxies.txt"))) {
            // Tạo và ghi các địa chỉ IPv6 vào file, đồng thời thêm vào giao diện mạng
            for (int i = 0; i < 5; i++) { // Tạo 5 địa chỉ IPv6
                String ipv6 = generateIPv6(prefix);
                writer.write(ipv6);
                writer.newLine(); // Xuống dòng sau mỗi địa chỉ

                // Thêm địa chỉ IPv6 vào giao diện mạng
                addIPv6ToInterface(interfaceName, ipv6);
            }
        } catch (IOException e) {
            e.printStackTrace(); // Xử lý ngoại lệ IO
        }

        System.out.println("Các địa chỉ IPv6 đã được ghi vào file test.txt và thêm vào giao diện mạng.");
    }
}
