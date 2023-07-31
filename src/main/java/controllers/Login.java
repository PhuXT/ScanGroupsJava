package controllers;

import java.util.ArrayList;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class Login {
    public String loginFacebook(ChromeDriver chromeDriver, String proxy, String cookie) {
        setProxy(chromeDriver, proxy);
        chromeDriver.get("https://mbasic.facebook.com/");

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        ArrayList<String> windows = new ArrayList<>(chromeDriver.getWindowHandles());
        chromeDriver.switchTo().window(windows.get(1)).close();
        ;
        chromeDriver.switchTo().window(windows.get(0));

        chromeDriver.get("https://mbasic.facebook.com/");
        String javascriptCode = "javascript:void(function(){ function setCookie(t) { var list = t.split(\"; \"); console.log(list); for (var i = list.length - 1; i >= 0; i--) { var cname = list[i].split(\"=\")[0]; var cvalue = list[i].split(\"=\")[1]; var d = new Date(); d.setTime(d.getTime() + (7*24*60*60*1000)); var expires = \";domain=.facebook.com;expires=\"+ d.toUTCString(); document.cookie = cname + \"=\" + cvalue + \"; \" + expires; } } function hex2a(hex) { var str = \"\"; for (var i = 0; i < hex.length; i += 2) { var v = parseInt(hex.substr(i, 2), 16); if (v) str += String.fromCharCode(v); } return str; } setCookie(\""
                + cookie
                + "\"); location.href = \"https://mbasic.facebook.com\"; })();";
        JavascriptExecutor jsExecutor = (JavascriptExecutor) chromeDriver;
        jsExecutor.executeScript(javascriptCode);

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Check Cookie die or live
        boolean isFormLogin;
        try {
            WebElement element = chromeDriver
                    .findElement(By.id("m_login_email"));
            isFormLogin = true;
        } catch (NoSuchElementException e) {
            isFormLogin = false;
        }
        if (isFormLogin || chromeDriver.getCurrentUrl().contains("checkpoint")) {
            System.out.println("ERROR: COOKIE DIE !!!!!! ");
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            chromeDriver.quit();
            return "Cookie Die";
        }
        return "Cookie live";

    };

    public void setProxy(ChromeDriver chromeDriver, String proxy) {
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

        chromeDriver = new ChromeDriver(options);

        chromeDriver.get("chrome-extension://dlbkpnjmdaodmbmepcjbccdolpgepnal/options.html");

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        WebElement userProxy = chromeDriver.findElement(By.id("login"));
        WebElement passwordProxy = chromeDriver.findElement(By.id("password"));
        WebElement saveBtn = chromeDriver.findElement(By.id("save"));
        userProxy.sendKeys(proxyUsername);
        passwordProxy.sendKeys(proxyPassword);
        saveBtn.click();

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
