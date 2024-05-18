package controllers;

import java.util.ArrayList;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class OpenChromeProfile {

    public static void main(String[] args) {
        // Mảng chứa đường dẫn đến các thư mục hồ sơ
        String[] uid = {
                "100041455669179",
        };

        ArrayList<String> profilePaths = new ArrayList<>();

        for (String i : uid) {
            String url = "E:\\Documents\\FPlus\\ChromeProfiles\\" + i;
            profilePaths.add(url);

        }
        // String[] profilePaths = {
        // "D:\\Documents\\FPlus\\ChromeProfiles\\100011226399293",
        // "D:\\Documents\\FPlus\\ChromeProfiles\\100036003751651",
        // // Thêm các đường dẫn khác nếu cần
        // };

        // Thiết lập đường dẫn đến driver Chrome
        System.setProperty("webdriver.chrome.driver",
                "E:\\Driver\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");

        // Lặp qua mảng đường dẫn và mở Chrome với từng hồ sơ
        for (String profilePath : profilePaths) {
            // Tạo ChromeOptions để cấu hình trình duyệt
            ChromeOptions options = new ChromeOptions();

            // Thiết lập đường dẫn đến thư mục hồ sơ
            options.addArguments("user-data-dir=" + profilePath);

            // Khởi tạo WebDriver với ChromeOptions
            WebDriver driver = new ChromeDriver(options);

            // Mở một trang web để kiểm tra
            // driver.get("https://www.example.com");

            // Đợi một thời gian và sau đó đóng trình duyệt
            // try {
            // Thread.sleep(5000);
            // } catch (InterruptedException e) {
            // e.printStackTrace();
            // }

            // driver.quit();
        }
    }
}