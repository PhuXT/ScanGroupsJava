package controllers;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.awt.MouseInfo;
import java.awt.Point;

public class CrawUIDFplus {
    public static void main(String[] args) throws InterruptedException {
        ArrayList<String> listKeyWords = FileIO
                .ConverFileToList("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\KeyWordNotFind.txt");

        for (int i = 433; i < listKeyWords.size(); i++) {
            try {
                // Tạo đối tượng Robot
                Robot robot = new Robot();

                if (listKeyWords.get(i) == null) {
                    continue;
                }
                // Đặt tọa độ mới cho chuột (161.0, 133.0)
                double targetX = 161.0;
                double targetY = 133.0;

                Thread.sleep(10000);
                // Di chuyển chuột đến vị trí mới và thực hiện click chuột trái
                moveMouseAndClick(robot, targetX, targetY);
                // Xóa text trong ô tìm kiếm
                robot.keyPress(KeyEvent.VK_CONTROL);
                robot.keyPress(KeyEvent.VK_A);
                robot.keyRelease(KeyEvent.VK_A);
                robot.keyRelease(KeyEvent.VK_CONTROL);
                Thread.sleep(1000);
                robot.keyPress(KeyEvent.VK_BACK_SPACE);
                robot.keyRelease(KeyEvent.VK_BACK_SPACE);

                String textToType = listKeyWords.get(i);
                copyToClipboard(textToType);
                // typeText(robot, textToType);
                robot.keyPress(KeyEvent.VK_CONTROL);
                robot.keyPress(KeyEvent.VK_V);
                robot.keyRelease(KeyEvent.VK_V);
                robot.keyRelease(KeyEvent.VK_CONTROL);
                Thread.sleep(5000);
                // Di chuyen den tim kiem
                // 1229.0 192.0

                moveMouseAndClick(robot, 484.0, 128.0);
                Thread.sleep(70000);

                // Di chuyen den luu file
                moveMouseAndClick(robot, 1229.0, 192.0);
                Thread.sleep(2000);
                typeText(robot, i + "");
                robot.keyPress(KeyEvent.VK_ENTER);
                robot.keyRelease(KeyEvent.VK_ENTER);
                Thread.sleep(2000);
                robot.keyPress(KeyEvent.VK_ENTER);
                robot.keyRelease(KeyEvent.VK_ENTER);

            } catch (AWTException e) {
                e.printStackTrace();
            }
        }
    }

    private static void moveMouseAndClick(Robot robot, double targetX, double targetY) {
        robot.mouseMove((int) targetX, (int) targetY);
        robot.mousePress(InputEvent.BUTTON1_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_MASK);
    }

    private static void typeText(Robot robot, String text) {
        for (char c : text.toCharArray()) {
            int keyCode = KeyEvent.getExtendedKeyCodeForChar(c);
            if (keyCode != KeyEvent.VK_UNDEFINED) {
                // Nhấn và thả nút tương ứng với mã phím
                robot.keyPress(keyCode);
                robot.keyRelease(keyCode);

                // Đợi một khoảng thời gian ngắn giữa các ký tự (50 milliseconds)
                robot.delay(50);
            }
        }
    }

    public static ArrayList<String> ConverFileToList(String Path) {
        Path pathFile = Paths.get(Path);
        ArrayList<String> list = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(pathFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(line);
            }
            return list;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    private static void copyToClipboard(String str) {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        StringSelection stringSelection = new StringSelection(str);
        clipboard.setContents(stringSelection, null);
    }
}
