package controllers;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.WebElement;
import org.json.JSONArray;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayList;
import java.util.HashSet;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.openqa.selenium.By;

public class GraphAPI implements Runnable {

    private WebDriver driver;
    private String cookie;
    private String proxy;
    private String keyWords;
    private String token;
    private String dataUID;
    private String pathFileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt";
    private boolean isPublic = true;
    FileWriter fileWriter;
    public static int numberThreads = 9;
    public static Set<String> setIndexWordsErrors = new HashSet<>();
    private final CountDownLatch latch;

    public boolean getIsPublic() {
        return this.isPublic;
    }

    public void setIsPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public void setPathFileUID(String path) {
        this.pathFileUID = path;
    }

    public String getPathFileUID() {
        return this.pathFileUID;
    }

    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public void setProxy(String proxy) {
        this.cookie = proxy;
    }

    public String getCookie() {
        return this.cookie;
    }

    public String getDataUID() {
        return this.dataUID;
    }

    public void setDataUID(String dataUID) {
        this.dataUID = dataUID;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getKeyWords() {
        return this.keyWords;
    }

    public String getProxy() {
        return this.proxy;
    }

    public GraphAPI(String cookie, String token, String listUID, String proxy, CountDownLatch latch) {
        this.cookie = cookie;
        this.token = token;
        this.dataUID = listUID;
        this.proxy = proxy;
        this.latch = latch;

    }

    // Main
    public static void main(String[] args) throws IOException, InterruptedException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Cookies.txt";
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        String fileToken = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Tokens.txt";

        ExecutorService executor = Executors.newFixedThreadPool(numberThreads);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> tokens = FileIO.ConverFileToList(fileToken);

        int flagCookieToken = 0;
        int flagProxy = 0;

        ArrayList<String> dataUIDSplit = splitUID(1000, fileUID);
        CountDownLatch latch = new CountDownLatch(dataUIDSplit.size());
        for (int i = 0; i < dataUIDSplit.size(); i++) {
            if (flagCookieToken == (cookies.size() - 1)) {
                flagCookieToken = 0;
            }
            if (flagProxy == (proxies.size() - 1)) {
                flagProxy = 0;
            }
            Runnable worker = new GraphAPI(cookies.get(flagCookieToken), tokens.get(flagCookieToken),
                    dataUIDSplit.get(i), proxies.get(flagProxy), latch);
            executor.execute(worker);
            flagCookieToken++;
            flagProxy++;
        }

        latch.await();
        executor.shutdown();

    }

    // RUN M.FACE
    public void run() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");

        // user49306:Ik1ZBHguc2:103.121.90.199:49306
        String[] infosProxy = proxy.split("\\:");
        String host = infosProxy[2];
        String port = infosProxy[3];
        String proxyUsername = infosProxy[0];
        String proxyPassword = infosProxy[1];
        String pathFileExtension = "D:\\Driver\\extension";

        options.addArguments("--proxy-server=" + host + ":" + port);
        options.addArguments("load-extension=" + pathFileExtension);

        System.setProperty("webdriver.chrome.driver", "D:\\Driver\\chromedriver.exe");
        this.driver = new ChromeDriver(options);

        this.driver.get("chrome-extension://dlbkpnjmdaodmbmepcjbccdolpgepnal/options.html");
        try {
            Thread.sleep(5000);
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
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        this.driver.get("https://mbasic.facebook.com/");

        // Đóng cửa sổ thừa
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        ArrayList<String> windows = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(windows.get(1)).close();
        this.driver.switchTo().window(windows.get(0));

        this.driver.get("https://mbasic.facebook.com/");
        String cookie = this.getCookie();
        String javascriptCode = "javascript:void(function(){ function setCookie(t) { var list = t.split(\"; \"); console.log(list); for (var i = list.length - 1; i >= 0; i--) { var cname = list[i].split(\"=\")[0]; var cvalue = list[i].split(\"=\")[1]; var d = new Date(); d.setTime(d.getTime() + (7*24*60*60*1000)); var expires = \";domain=.facebook.com;expires=\"+ d.toUTCString(); document.cookie = cname + \"=\" + cvalue + \"; \" + expires; } } function hex2a(hex) { var str = \"\"; for (var i = 0; i < hex.length; i += 2) { var v = parseInt(hex.substr(i, 2), 16); if (v) str += String.fromCharCode(v); } return str; } setCookie(\""
                + cookie
                + "\"); location.href = \"https://mbasic.facebook.com\"; })();";
        JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
        jsExecutor.executeScript(javascriptCode);
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Check Cookie
        boolean isFormLogin;
        try {
            WebElement element = this.driver
                    .findElement(By.id("m_login_email"));
            isFormLogin = true;
        } catch (NoSuchElementException e) {
            isFormLogin = false;
        }
        if (this.driver.getCurrentUrl() == "https://www.facebook.com/" || isFormLogin
                || this.driver.getCurrentUrl().contains("checkpoint")) {
            System.out.println(this.keyWords);
            setIndexWordsErrors.add(this.keyWords);
            System.out.println("ERROR: COOKIE DIE .................");
            setIndexWordsErrors.add(this.keyWords);
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            this.driver.quit();
        } else {

            // Cookie live
            PrintWriter writer = null;
            try {
                String[] dataUID = this.getDataUID().split("\\|");
                writer = new PrintWriter(
                        new FileWriter(this.getPathFileUID(), true));
                for (String uid : dataUID) {
                    String line = "";
                    try {
                        line = searchInfosGroups(uid, this.token);
                    } catch (Exception e) {
                        System.out.println("die Cookie");
                    }
                    System.out.println(line);
                    writer.println(line);
                }
                writer.close();

                // Thread.sleep(3000);
                this.driver.quit();

            } catch (Exception e) {
                System.out.println("die cookie hoặc ghi file");
                e.printStackTrace();
            } finally {
                if (writer != null) {
                    writer.close();
                    this.driver.quit();
                }
            }
        }
        latch.countDown();

    }

    public int generateRandomMiliseconSleep() {
        int min = 3;
        int max = 10;

        Random random = new Random();
        int randomNumber = random.nextInt(max - min + 1) + min;
        return randomNumber;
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

    public String searchInfosGroups(String uid, String token) throws Exception {
        String urlName = "https://graph.facebook.com/v17.0/GroupsID?fields=member_count&access_token=AccessToken";
        String urlAdmin = "https://graph.facebook.com/v17.0/GroupsID/admins?access_token=AccessToken";
        String members = "undefined";
        String admins = "undefined";
        String lineData = uid + "|";
        urlName = urlName.replace("GroupsID", uid);
        urlName = urlName.replace("AccessToken", token);
        urlAdmin = urlAdmin.replace("GroupsID", uid);
        urlAdmin = urlAdmin.replace("AccessToken", token);

        // --------------------------
        // try {
        // RandomSleep.randomSleep();
        // this.driver.get(urlName);
        // WebElement preElement = driver.findElement(By.tagName("pre"));
        // String jsonText = preElement.getText();
        // if (jsonText.contains("error") || jsonText.contains("You cannot access the
        // app till you")) {
        // throw new Exception("Khóa Token or Die Cookie");
        // }
        // JSONObject jsonData = new JSONObject(jsonText);
        // int member_count_int = jsonData.getInt("member_count");
        // members = member_count_int + "";
        // System.out.println(members);

        // } catch (Exception e) {
        // System.out.println(uid + "loi khong xac dinh ");
        // }
        // ----------------------------

        // url Admin
        this.driver.get(urlAdmin);
        WebElement preElement2 = driver.findElement(By.tagName("pre"));
        String jsonText2 = preElement2.getText();

        if (jsonText2.contains("blocked") || jsonText2.contains("You cannot access the app till you")) {
            throw new Exception("Block or check ponist------------");
        }
        JSONObject jsonData2 = new JSONObject(jsonText2);

        JSONArray dataArray = jsonData2.getJSONArray("data");
        System.out.println(dataArray.length());
        admins = dataArray.length() + "";

        lineData += "Members: " + members + "|" + "Admins: " + admins;
        return lineData;
    }
}
