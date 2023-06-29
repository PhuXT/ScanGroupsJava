package controllers;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Alert;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.HasDevTools;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.WebElement;
import java.io.BufferedReader;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import org.openqa.selenium.Proxy;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;

import controllers.RandomSleep;
import controllers.Request;
import controllers.FileIO;
import org.openqa.selenium.devtools.DevTools;

public class MultiScan implements Runnable {

	private WebDriver driver;
	private String cookie;
	private String proxy;
	private String keyWords;
	FileWriter fileWriter;
	public static int countWindownActive = 0;
	public static int numberThreads = 2;
	public static int test  = 0;



	public void setCookie(String cookie) {
		this.cookie = cookie;
	}

	public void setProxy(String proxy) {
		this.cookie = proxy;
	}

	public String getCookie() {
		return this.cookie;
	}

	public String getKeyWords() {
		return this.keyWords;
	}

	public String getProxy() {
		return this.proxy;
	}

	public MultiScan(String cookie, String proxy, String keyWords) throws IOException {
		this.cookie = cookie;
		this.proxy = proxy;
		this.keyWords = keyWords;
		// fileWriter = new FileWriter("DataUID.txt", true);
	}

	// Chạy bằng facebook.com
	public static void main(String[] args) throws IOException {
		String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Cookies.txt";
		String fileKeyWords = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\KeyWords.txt";
		String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";

		ExecutorService executor = Executors.newFixedThreadPool(numberThreads);
		ArrayList<String> listKeyWords = FileIO.ConverFileToList(fileKeyWords);
		ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
		ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
				
		int flagKeyWords = 0;
		int flagProxy = 0;
		int indexFlag = 1;



		for(int i = 0; i < cookies.size(); i++){
			if(flagProxy >= proxies.size()){
					flagProxy = 0;
				}
			Runnable worker = new MultiScan(cookies.get(flagKeyWords), proxies.get(flagProxy), listKeyWords.get(flagKeyWords));
			executor.execute(worker);
			++flagKeyWords ;
			++flagProxy;
		}
		// -------------------
		// while(true){
		// 	System.out.println("____________________");
		// 	System.out.println(indexFlag);
		// 	System.out.println(cookies.size());
		// 	if(indexFlag == cookies.size()) break;
		// 	if(countWindownActive < numberThreads){
		// 		Runnable worker = new MultiScan(cookies.get(indexFlag), proxies.get(flagProxy), listKeyWords.get(indexFlag));
		// 		executor.execute(worker);

		// 		++ indexFlag;
		// 	}
		// }

	}


	// public void run() {

	// 	ChromeOptions options = new ChromeOptions();
	// 	options.addArguments("--disable-notifications");
		
	// 	String [] infosProxy = proxy.split("\\:");
	// 	System.out.println(infosProxy);
	// 	String host = infosProxy[2];
	// 	String port = infosProxy[3];
	// 	String proxyUsername =infosProxy[0];
    //     String proxyPassword = infosProxy[1];
	// 	Proxy proxy = new Proxy();
    //     proxy.setHttpProxy(host + ":" + port);
	// 	proxy.setSocksUsername(proxyUsername);
    //     proxy.setSocksPassword(proxyPassword);
	// 	options.setProxy(proxy);

	// 	this.driver = new ChromeDriver(options);

	// 	this.driver.get("https://www.facebook.com/");

	// 	String cookie = this.getCookie();
	// 	String javascriptCode = "javascript:void(function(){ function setCookie(t) { var list = t.split(\"; \"); console.log(list); for (var i = list.length - 1; i >= 0; i--) { var cname = list[i].split(\"=\")[0]; var cvalue = list[i].split(\"=\")[1]; var d = new Date(); d.setTime(d.getTime() + (7*24*60*60*1000)); var expires = \";domain=.facebook.com;expires=\"+ d.toUTCString(); document.cookie = cname + \"=\" + cvalue + \"; \" + expires; } } function hex2a(hex) { var str = \"\"; for (var i = 0; i < hex.length; i += 2) { var v = parseInt(hex.substr(i, 2), 16); if (v) str += String.fromCharCode(v); } return str; } setCookie(\""
	// 			+ cookie + "\"); location.href = \"https://facebook.com\"; })();";
	// 	JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
	// 	jsExecutor.executeScript(javascriptCode);

	// 	String[] listKeyWords = this.getKeyWords().split("\\|");
	// 	for (String keyWord : listKeyWords) {
	// 		try {

	// 			this.searchAction(keyWord, "chua co gia tri");
	// 		} catch (InterruptedException e) {
	// 			e.printStackTrace();
	// 		}
	// 	}
	// 	this.driver.close();
	// }



	// M.FACE
	public void run() {
		++countWindownActive; 
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--disable-notifications");
		
		// user49306:Ik1ZBHguc2:103.121.90.199:49306

		String [] infosProxy = proxy.split("\\:");
		String host = infosProxy[2];
		String port = infosProxy[3];
		String proxyUsername =infosProxy[0];
        String proxyPassword = infosProxy[1];
		String pathFileExtension = "D:\\Driver\\extension";

		options.addArguments("--proxy-server=" + host + ":" + port);
		options.addArguments("load-extension="+ pathFileExtension );

		System.setProperty("webdriver.chrome.driver", "D:\\Driver\\chromedriver.exe");
		this.driver = new ChromeDriver(options);
		
		// Set Size cho cua so
		// Dimension size = new Dimension(400, 500);
		// this.driver.manage().window().setSize(size);


		this.driver.get("chrome-extension://dlbkpnjmdaodmbmepcjbccdolpgepnal/options.html");

		try {
			RandomSleep.sleep(3000);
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
			RandomSleep.sleep(4000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		this.driver.get("https://mbasic.facebook.com/");
		// Đóng cửa sổ thừa
		try {
			Thread.sleep(4000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		int count = 0;
		Set<String> windows = driver.getWindowHandles();
		for (String window : windows) {
			count ++;
			String url = driver.getCurrentUrl();
			System.out.println(url);
    		if (count == 2) {
        	this.driver.switchTo().window(window);
        	this.driver.close();
        	break;
    }
	// this.driver.get("https://mbasic.facebook.com/");
		this.driver.get("https://google.com/");


	try {
		Thread.sleep(10000);
	} catch (InterruptedException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}

	++test;
	try {
        PrintWriter writer2 = new PrintWriter(new FileWriter("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Data.txt", true));
        writer2.println("Thread : "  + test);
        writer2.close();
        } catch (IOException e) {
                e.printStackTrace();
        }
	try {
		Thread.sleep(5000);
	} catch (InterruptedException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}	
	this.driver.quit();
	--countWindownActive;

}


		











		
		



		// String cookie = this.getCookie();
		// String javascriptCode = "javascript:void(function(){ function setCookie(t) { var list = t.split(\"; \"); console.log(list); for (var i = list.length - 1; i >= 0; i--) { var cname = list[i].split(\"=\")[0]; var cvalue = list[i].split(\"=\")[1]; var d = new Date(); d.setTime(d.getTime() + (7*24*60*60*1000)); var expires = \";domain=.facebook.com;expires=\"+ d.toUTCString(); document.cookie = cname + \"=\" + cvalue + \"; \" + expires; } } function hex2a(hex) { var str = \"\"; for (var i = 0; i < hex.length; i += 2) { var v = parseInt(hex.substr(i, 2), 16); if (v) str += String.fromCharCode(v); } return str; } setCookie(\""
		// 		+ cookie + "\"); location.href = \"https://facebook.com\"; })();";
		// JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
		// jsExecutor.executeScript(javascriptCode);

		// String[] listKeyWords = this.getKeyWords().split("\\|");
		// for (String keyWord : listKeyWords) {
		// 	try {

		// 		this.searchAction(keyWord, "chua co gia tri");
		// 	} catch (InterruptedException e) {
		// 		e.printStackTrace();
		// 	}
		// }
		// this.driver.close();
	}

	public void searchAction(String keyWord, String fileName) throws InterruptedException {

		JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
		
		
		String keyWordFinding = "https://www.facebook.com/search/groups/?q=variable";
		String linkSearch = keyWordFinding.replace("variable", keyWord);

		this.driver.get(linkSearch);
		RandomSleep.randomSleep();

		Long scrollHeight = (Long) jsExecutor.executeScript("return document.body.scrollHeight");
		long startTime = System.currentTimeMillis();
		long elapsedTime = 0;
		long timeout = 3 * 60 * 1000; // 5 phút

		while (elapsedTime < timeout) {

			jsExecutor.executeScript("window.scrollTo(0, document.body.scrollHeight)");
			RandomSleep.randomSleep();
			Long newHeight = (Long) jsExecutor.executeScript("return document.body.scrollHeight");
			if (scrollHeight == newHeight) {
				break;
			}

			elapsedTime = System.currentTimeMillis() - startTime;
		}
		RandomSleep.randomSleep();
		List<WebElement> elements = driver
				.findElements(By.cssSelector("a[role='presentation'][aria-hidden='true'][href]"));
		for (WebElement element : elements) {
			String link = element.getAttribute("href");
       	int start = link.indexOf("groups") +7;
   		int end = link.length() -1;
   		String uid = link.substring(start, end);
   		boolean isUID = uid.matches("-?\\d+(\\.\\d+)?");
   		if(isUID) {
			System.out.println(uid);
   		}else{
			
			// làm sau
		}
   		

		}

	}
}
