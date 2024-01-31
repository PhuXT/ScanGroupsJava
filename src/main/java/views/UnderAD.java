package views;

import javax.swing.*;

import org.apache.http.client.HttpClient;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.Map;

import controllers.Cons.untils.until;

public class UnderAD extends JFrame {

    private JLabel labelCookie;
    private JLabel labelUIDUser;
    private JLabel labelUIDGroup;
    private JTextField textFieldCookie;
    private JTextField textFieldUIDUser;
    private JTextField textFieldUIDGroup;
    private JButton submitButton;
    private JTextArea statusLabel;

    public UnderAD() {
        // Thiết lập tiêu đề cho cửa sổ
        setTitle("Real-Time Update Swing");

        // Tạo các thành phần của giao diện
        labelCookie = new JLabel("Cookie:");
        labelUIDUser = new JLabel("UIDUser:");
        labelUIDGroup = new JLabel("UIDGroup:");
        textFieldCookie = new JTextField(10);
        textFieldUIDUser = new JTextField(10);
        textFieldUIDGroup = new JTextField(10);
        submitButton = new JButton("Submit");
        // statusLabel = new JLabel("Status: ");
        // statusLabel.setPreferredSize(new Dimension(300, 20));
        statusLabel = new JTextArea();

        // Thiết lập layout của cửa sổ là GridLayout với 6 hàng và 2 cột
        setLayout(new GridLayout(6, 2));

        // Thêm các thành phần vào cửa sổ
        add(labelCookie);
        add(textFieldCookie);
        add(labelUIDUser);
        add(textFieldUIDUser);
        add(labelUIDGroup);
        add(textFieldUIDGroup);
        add(new JLabel()); // Dòng trống
        add(new JLabel());
        add(submitButton);
        add(new JLabel());
        add(statusLabel);

        // Đặt sự kiện cho nút Submit
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Bắt đầu một luồng mới để thực hiện công việc trong SwingWorker
                SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        // Thực hiện các phương thức hoạt động và cập nhật giao diện
                        String cookieUser = textFieldCookie.getText();
                        String userAgent = "";
                        String threadName = Thread.currentThread().getName();
                        String uidUser = "";
                        String statusCheckAdmin;
                        String statusJoinGroup;
                        HttpClient httpClient = null;
                        httpClient = until.configHTTPClient(httpClient, "");
                        Map<String, String> mapInforDTSG;
                        String jazoest;
                        String fb_dtsg;
                        try {
                            Map<String, String> mapInfosAccount = until.getCookie(cookieUser);
                            uidUser = mapInfosAccount.get("UID");
                            cookieUser = mapInfosAccount.get("cookie");
                            userAgent = mapInfosAccount.get("userAgent");
                            mapInforDTSG = until.getFBDTSG(httpClient, cookieUser, userAgent);
                            jazoest = mapInforDTSG.get("jazoest");
                            fb_dtsg = mapInforDTSG.get("fb_dtsg");

                        } catch (IOException e) {
                            publish(e.getMessage());
                            e.printStackTrace();
                        }

                        publish("Operation 1 completed");
                        performOperation2();
                        publish("Operation 2 completeddđ");
                        performOperation3();
                        publish("Operation 3 completed");
                        return null;
                    }

                    @Override
                    protected void process(java.util.List<String> chunks) {
                        // Cập nhật giao diện trong quá trình thực hiện công việc
                        for (String status : chunks) {
                            statusLabel.setText("Status: " + status);
                        }
                    }

                    @Override
                    protected void done() {
                        // Công việc đã hoàn thành, có thể thêm các xử lý sau khi kết thúc
                        statusLabel.setText("Status: Completed");
                    }
                };

                worker.execute(); // Bắt đầu thực hiện công việc trong luồng mới
            }
        });

        // Thiết lập các thuộc tính của cửa sổ
        setSize(800, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Hiển thị cửa sổ ở giữa màn hình
        setResizable(false); // Không cho phép thay đổi kích thước cửa sổ
    }

    private void performOperation1() {
        // Giả lập phương thức hoạt động 1
        try {
            Thread.sleep(1000);
            System.out.println("Operation 1 completed");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void performOperation2() {
        // Giả lập phương thức hoạt động 2
        try {
            Thread.sleep(1000);
            System.out.println("Operation 2 completed");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void performOperation3() {
        // Giả lập phương thức hoạt động 3
        try {
            Thread.sleep(1000);
            System.out.println("Operation 3 completed");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new UnderAD().setVisible(true);
            }
        });
    }
}
