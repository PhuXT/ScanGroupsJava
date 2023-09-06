package controllers;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v112.emulation.Emulation;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class JoinAndClaimGroupsChrome implements Runnable {
    private WebDriver driver;
    private String cookie;
    private String proxy;
    private String listUIDNoAdmins;
    FileWriter fileWriter;
    public static int numberThreads = ContainsVariable.numberThreads;
    public static int numberPageGetUID = ContainsVariable.numberPageGetUID;
    public static Set<String> setIndexWordsErrors = new HashSet<>();

    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public void setProxy(String proxy) {
        this.cookie = proxy;
    }

    public String getCookie() {
        return this.cookie;
    }

    public String getListUIDNoAdmins() {
        return this.listUIDNoAdmins;
    }

    public String getProxy() {
        return this.proxy;
    }

    public JoinAndClaimGroupsChrome(String cookie, String proxy, String listUIDNoAdmins) throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listUIDNoAdmins = listUIDNoAdmins;
    }

    // ----------------------------Run
    @Override
    public void run() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-images");
        options.addArguments("--mute-audio");
        options.addArguments("--blink-settings=imagesEnabled=false");
        options.addArguments("--window-size=300,400");

        String userAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 11_2_2 like Mac OS X) AppleWebKit/604.4.7 (KHTML, like Gecko) Mobile/15C202 [FBAN/FBIOS;FBAV/169.0.0.50.95;FBBV/104829965;FBDV/iPhone8,1;FBMD/iPhone;FBSN/iOS;FBSV/11.2.2;FBSS/2;FBCR/vodafoneP;FBID/phone;FBLC/pt_PT;FBOP/5;FBRV/106387325]";
        try {
            userAgent = getRandomUserAgent();
        } catch (IOException e) {
            e.printStackTrace();
        }
        options.addArguments("--user-agent=" + userAgent);

        // user49306:Ik1ZBHguc2:103.121.90.199:49306
        String[] infosProxy = proxy.split("\\:");
        String host = infosProxy[2];
        String port = infosProxy[3];
        String proxyUsername = infosProxy[0];
        String proxyPassword = infosProxy[1];
        String pathFileExtension = "D:\\Driver\\extension";
        String[] listUID = this.getListUIDNoAdmins().split("\\|");

        options.addArguments("--proxy-server=" + host + ":" + port);
        options.addArguments("load-extension=" + pathFileExtension);

        System.setProperty("webdriver.chrome.driver",
                ContainsVariable.chromeriverURL);
        //
        this.driver = new ChromeDriver(options);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        this.driver.get("chrome-extension://dlbkpnjmdaodmbmepcjbccdolpgepnal/options.html");
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        WebElement idElement = this.driver.findElement(By.id("login"));
        idElement.sendKeys(proxyUsername);
        WebElement passWordElement = this.driver.findElement(By.id("password"));
        passWordElement.sendKeys(proxyPassword);
        WebElement saveBtn = this.driver.findElement(By.id("save"));
        saveBtn.click();
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Đóng cửa sổ thừa
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ArrayList<String> windows = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(windows.get(1)).close();
        this.driver.switchTo().window(windows.get(0));
        this.driver.get("https://www.facebook.com/");
        String cookie = this.getCookie();
        String javascriptCode = "javascript:void(function(){ function setCookie(t) { var list = t.split(\"; \"); console.log(list); for (var i = list.length - 1; i >= 0; i--) { var cname = list[i].split(\"=\")[0]; var cvalue = list[i].split(\"=\")[1]; var d = new Date(); d.setTime(d.getTime() + (7*24*60*60*1000)); var expires = \";domain=.facebook.com;expires=\"+ d.toUTCString(); document.cookie = cname + \"=\" + cvalue + \"; \" + expires; } } function hex2a(hex) { var str = \"\"; for (var i = 0; i < hex.length; i += 2) { var v = parseInt(hex.substr(i, 2), 16); if (v) str += String.fromCharCode(v); } return str; } setCookie(\""
                + cookie
                + "\"); location.href = \"https://www.facebook.com\"; })();";
        JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
        jsExecutor.executeScript(javascriptCode);
        jsExecutor.executeScript("document.body.style.zoom='50%'");

        Duration timeDelay = Duration.ofMillis(5000);
        WebDriverWait wait = new WebDriverWait(this.driver, timeDelay);
        wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete';"));
        // Check Cookie
        String urlCurrent = this.driver.getCurrentUrl();
        String uidUser = this.cookie.split(";")[1].split("=")[1];
        if (urlCurrent.contains("checkpoint")) {
            if (urlCurrent.contains("956")) {
                System.out.println(uidUser + ": check point 956");
                this.driver.close();

            } else if (urlCurrent.contains("282")) {
                System.out.println(uidUser + ": check point 282");
                this.driver.close();
            } else {
                System.out.println(uidUser + ": check point");
                this.driver.close();
            }
        } else {

            for (int i = 0; i <= listUID.length; i++) {
                String url = "https://www.facebook.com/groups/UID/admins";
                url = url.replace("UID", listUID[i]);

                this.driver.get(url);
                timeDelay = Duration.ofMillis(20000);
                wait = new WebDriverWait(this.driver, timeDelay);
                String xPAthGroupsBuyAndSell = "/html/body/div[1]/div/div[1]/div/div[3]/div/div/div/div[1]/div[1]/div/div[3]/div/div/div[1]/div[2]/div/div/div/div/div[2]/div/div[1]/div";
                String xPathBasicGroups = "/html/body/div[1]/div/div[1]/div/div[3]/div/div/div/div[1]/div[1]/div/div[2]/div/div/div[1]/div[2]/div/div/div/div/div[2]/div/div[1]/div";
                String xpathCheckUIDLoi = "/html/body/div[1]/div/div[1]/div/div[3]/div/div/div/div[1]/div[1]/div/div/div[1]/div[3]/a";
                String xPathBecomAdmin = "/html/body/div[1]/div/div[1]/div/div[3]/div/div/div/div[1]/div[1]/div/div[3]/div/div/div[4]/div/div/div/div/div/div/div/div[2]/div/div/div[2]/div/div/div";
                String xPAthComfirmAdmins = "/html/body/div[1]/div/div[1]/div/div[4]/div/div/div[1]/div/div[2]/div/div/div/div[3]/div/div/div[2]/div[2]/div";
                String xPathMoiThamGiaGroups = "/html/body/div[1]/div/div[1]/div/div[3]/div/div/div/div[1]/div[1]/div/div[3]/div/div/div[1]/div[2]/div/div/div/div/div[2]/div/div[1]/div";

                Boolean flagJoinGroupsSuccess = false;
                Boolean flagBecomAdminsSuccess = false;
                Boolean flagCheckDaThamGiaGroupsChua = false;

                try {
                    By xpathSelector = By.xpath(xPathMoiThamGiaGroups);
                    randomSleep();
                    WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(xpathSelector));
                    flagCheckDaThamGiaGroupsChua = true;
                } catch (Exception e) {
                    System.out.println("Loi kiem tra da tham gia groups");
                }

                if(flagCheckDaThamGiaGroupsChua){
                    
                }

                try {
                    By xpathSelector = By.xpath(xPAthGroupsBuyAndSell);
                    randomSleep();
                    WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(xpathSelector));
                    element.click();
                    // Check lai trang thai cookie
                    urlCurrent = this.driver.getCurrentUrl();
                    if (urlCurrent.contains("checkpoint")) {
                        System.out.println(uidUser + ": check point");
                        this.driver.close();
                        break;
                    }
                    flagJoinGroupsSuccess = true;
                    try {
                        By xpathSelector2 = By.xpath(xPathBecomAdmin);
                        WebElement element2 = wait.until(ExpectedConditions.presenceOfElementLocated(xpathSelector2));
                        Thread.sleep(5000);
                        element2.click();
                        Thread.sleep(5000);
                        xpathSelector2 = By.xpath(xPAthComfirmAdmins);
                        element2 = wait.until(ExpectedConditions.presenceOfElementLocated(xpathSelector2));
                        Thread.sleep(5000);
                        element2.click();

                        flagBecomAdminsSuccess = true;

                    } catch (Exception e) {
                    }

                } catch (Exception e) {
                    System.out.println("Finding element Join....");
                }

                // Truong hop nut join o vi tri khac
                if (!flagJoinGroupsSuccess) {
                    try {
                        WebElement element = driver.findElement(By.xpath(xPathBasicGroups));
                        element.click();
                        urlCurrent = this.driver.getCurrentUrl();
                        if (urlCurrent.contains("checkpoint")) {
                            System.out.println(uidUser + ": check point");
                            this.driver.close();
                            break;
                        }

                        flagJoinGroupsSuccess = true;
                        try {
                            By xpathSelector = By.xpath(xPathBecomAdmin);
                            System.out.println("Vao Day 2");

                            element = wait.until(ExpectedConditions.presenceOfElementLocated(xpathSelector));
                            element.click();
                            Thread.sleep(5000);
                            flagBecomAdminsSuccess = true;
                        } catch (Exception e) {
                            // TODO: handle exception
                        }

                    } catch (Exception e) {
                        System.out.println("Khong tim thay element join.");
                    }
                }

                String status = "";
                if (flagJoinGroupsSuccess) {
                    if (flagBecomAdminsSuccess) {
                        status = uidUser + " joined " + listUID[i] + "and became admin";
                    } else {
                        status = uidUser + " joined " + listUID[i];
                    }
                }
                System.out.println(status);
            }
        }

    }

    public static ArrayList<String> splitUID(int lineSplit, String path) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(path));
        String line;
        String currentPartUID = "";
        ArrayList<String> partsUID = new ArrayList<>();
        int lineCount = 0;
        while (true) {
            line = reader.readLine();
            if (line == null) {
                partsUID.add(currentPartUID);
                break;
            }
            currentPartUID += line + "|";
            lineCount++;
            if (lineCount == lineSplit) {
                partsUID.add(currentPartUID);
                currentPartUID = "";
                lineCount = 0;
            }

        }
        reader.close();
        return partsUID;
    }

    public static void randomSleep() throws InterruptedException {
        Random rand = new Random();
        int minDelay = ContainsVariable.minDelay; // Thời gian chờ tối thiểu (ms)
        int maxDelay = ContainsVariable.maxDelay; // Thời gian chờ tối đa (ms)

        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay; // Tạo thời gian chờ ngẫu nhiên trong khoảng
                                                                      // [minDelay, maxDelay]
        Thread.sleep(delay);
    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Cookies.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDNoAdmins.txt";
        ArrayList<String> listUIDSplit = splitUID(ContainsVariable.numberOfGroupsNeededToJoin, fileUID);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);

        ExecutorService executor = Executors.newFixedThreadPool(numberThreads);

        int flagProxy = 0;

        for (int i = 0; i < listUIDSplit.size(); i++) {
            if (flagProxy >= proxies.size()) {
                flagProxy = 0;
            }
            Runnable worker = new JoinAndClaimGroupsChrome(cookies.get(i), proxies.get(flagProxy),
                    listUIDSplit.get(i));
            executor.execute(worker);
            ++flagProxy;
        }
    }

    public static String getRandomUserAgent() throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(
                "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\src\\main\\java\\controllers\\Cons\\UserAgent.txt"));
        ArrayList<String> listUserAgent = new ArrayList<>();
        String line = reader.readLine();
        while (line != null) {
            listUserAgent.add(line);
            line = reader.readLine();
            if (line == null) {
                reader.close();
            }
        }
        int index = new Random().nextInt(listUserAgent.size()) - 1;
        return listUserAgent.get(index);
    }

}