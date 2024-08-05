package controllers;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class OpenChromeProfile {

    public static void main(String[] args) {
        String fileUID = "./DataUnique.txt";
        ArrayList<String> listUID = FileIO.ConverFileToList(fileUID);
        ExecutorService executor = Executors.newFixedThreadPool(50);

        for (int i = 0; i <= listUID.size() - 1; i++) {

            Runnable worker = new ChromeThread(listUID.get(i));
            executor.execute(worker);
        }

    }

}

class ChromeThread implements Runnable {
    public String UID;

    public void setUID(String UID) {
        this.UID = UID;
    }

    public String getUID() {
        return this.UID;
    }

    public ChromeThread(String UID) {
        this.UID = UID;
    }

    @Override
    public void run() {

        String url = "C:\\Users\\love\\Documents\\FPlus\\ChromeProfiles\\" + this.UID;

        System.setProperty("webdriver.chrome.driver",
                "D:\\ChromeDriver\\chromedriver-win642\\chromedriver-win64\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();

        options.addArguments("user-data-dir=" + url);

        WebDriver driver = new ChromeDriver(options);

        driver.get("https://mbasic.facebook.com/");
        try {
            Thread.sleep(5000);
            driver.findElement(By.xpath("/html/body/div/div/div/div/table/tbody/tr/td/div/div[7]")).click();
            Thread.sleep(5000);
            driver.findElement(By.xpath("/html/body/div/div/div/div/table/tbody/tr/td/div/div[3]")).click();
            Thread.sleep(5000);
            driver.findElement(By.xpath("/html/body/div/div/div/div/table/tbody/tr/td/form/div/div[3]"))
                    .click();
            Thread.sleep(5000);
            driver.findElement(By.xpath("/html/body/div/div/div/div/table/tbody/tr/td/form/div/div[4]"))
                    .click();

            // Click gửi mã
            Thread.sleep(5000);
            driver.findElement(
                    By.xpath("/html/body/div/div/div/div/table/tbody/tr/td/div/div[2]/form/div[2]/input"))
                    .click();
            for (int i = 0; i <= 10; i++) {
                Thread.sleep(1000);
                driver.findElement(
                        By.xpath("/html/body/div/div/div/div/table/tbody/tr/td/div/div[2]/form/div[2]/input"))
                        .click();
            }

            driver.close();

        } catch (InterruptedException e) {
            e.printStackTrace();
        }

    }

}