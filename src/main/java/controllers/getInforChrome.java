package controllers;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class getInforChrome {
    public static void main(String[] args) {
        String profilePath = "D:\\Documents\\FPlus\\ChromeProfiles\\100051126831886";

        System.setProperty("webdriver.chrome.driver",
                "D:\\Driver\\ChromeNew\\chromedriver-win64\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();

        options.addArguments("user-data-dir=" + profilePath);

        WebDriver driver = new ChromeDriver(options);

        driver.get("http://facebook.com");

    }
}