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
	public static int numberThreads = 7;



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



		for(int i = 0; i < cookies.size(); i++){
			if(flagProxy >= proxies.size()){
					flagProxy = 0;
				}
			Runnable worker = new MultiScan(cookies.get(flagKeyWords), proxies.get(flagProxy), listKeyWords.get(flagKeyWords));
			executor.execute(worker);
			++flagKeyWords ;
			++flagProxy;
		}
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
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--disable-notifications");
		
		// user49306:Ik1ZBHguc2:103.121.90.199:49306

		String [] infosProxy = proxy.split("\\:");
		String host = infosProxy[2];
		String port = infosProxy[3];
		String proxyUsername =infosProxy[0];
        String proxyPassword = infosProxy[1];
		String pathFileExtension = "D:\\Driver\\extension";
		String[] listKeyWords = this.getKeyWords().split("\\|");


		options.addArguments("--proxy-server=" + host + ":" + port);
		options.addArguments("load-extension="+ pathFileExtension );

		System.setProperty("webdriver.chrome.driver", "D:\\Driver\\chromedriver.exe");
		this.driver = new ChromeDriver(options);
		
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

	this.driver.get("https://mbasic.facebook.com/");
	String cookie = this.getCookie();
	String javascriptCode = "javascript:void(function(){ function setCookie(t) { var list = t.split(\"; \"); console.log(list); for (var i = list.length - 1; i >= 0; i--) { var cname = list[i].split(\"=\")[0]; var cvalue = list[i].split(\"=\")[1]; var d = new Date(); d.setTime(d.getTime() + (7*24*60*60*1000)); var expires = \";domain=.facebook.com;expires=\"+ d.toUTCString(); document.cookie = cname + \"=\" + cvalue + \"; \" + expires; } } function hex2a(hex) { var str = \"\"; for (var i = 0; i < hex.length; i += 2) { var v = parseInt(hex.substr(i, 2), 16); if (v) str += String.fromCharCode(v); } return str; } setCookie(\""
			+ cookie + "\"); location.href = \"https://mbasic.facebook.com\"; })();";
	JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
	jsExecutor.executeScript(javascriptCode);

	try {
		Thread.sleep(10000);
	} catch (InterruptedException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}

	if(this.driver.getCurrentUrl() == "https://www.facebook.com/"){
		System.out.println(" Cookie Die..................................");
		this.driver.quit();
	}else {
		try {
			PrintWriter writer = new PrintWriter(new FileWriter("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Data.txt", true));
			for(String key : listKeyWords){
				this.searchActionMFB(key, writer, 10);
				Thread.sleep(10000);
			}
			writer.close();

		} catch (Exception e) {
			System.out.println("Lỗi ghi file .................");
		}
	}

	try {
		Thread.sleep(5000);
	} catch (InterruptedException e) {
		e.printStackTrace();
	}	
	this.driver.quit();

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

	public void searchActionMFB(String keyWord, PrintWriter fileWrite, int page) throws InterruptedException{
		JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
		String keyWordFinding = "https://mbasic.facebook.com/search/groups/?q=tukhoa&source=filter&isTrending=0&paipv=0&eav=AfY4RML1BTst2gPAYZWQpJi_mrtapnjogU9F9CRuWJXycOdKjFclTvjUZzam3znl6S8";
		String linkSearch = keyWordFinding.replace("tukhoa", keyWord);
		this.driver.get(linkSearch);
		Duration timeDuration = Duration.ofMillis(5000);
		WebDriverWait wait = new WebDriverWait(driver, timeDuration);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

		// lay page
		for(int i = 0; i < page; i++){
			List<WebElement> elements = this.driver
				.findElements(By.cssSelector("a[rel='async-post'][href]"));
			for (WebElement element : elements) {
				String link = element.getAttribute("href");
				int start = link.indexOf("group_id=") + 9;
				int end = link.indexOf("&is_inline&show_text");
				fileWrite.println(link.substring(start, end));
			}
			WebElement divSeeMoreGroups = this.driver.findElement(By.id("see_more_pager"));
			WebElement linkSeeMoreGroups = divSeeMoreGroups.findElement(By.tagName("a"));
			linkSeeMoreGroups.click();
        	wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
			Thread.sleep(4000);
		}


	}

	public void searchActionFB(String keyWord, String fileName) throws InterruptedException {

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
