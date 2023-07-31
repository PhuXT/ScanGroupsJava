package controllers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import controllers.Login;
import controllers.RandomSleep;

public class ScanInforGroups implements Runnable {

	public static int numberThreads = 1;
	private String cookie;
	private String UID;
	private String proxy;
	private final CountDownLatch latch;

	private WebDriver driver;

	public void setProxy(String proxy) {
		this.cookie = proxy;
	}

	public String getProxy() {
		return this.proxy;
	}

	public void setCookie(String cookie) {
		this.cookie = cookie;
	}

	public String getCookie() {
		return this.cookie;
	}

	public void setUID(String UID) {
		this.UID = UID;
	}

	public String getUID() {
		return this.UID;
	}

	public ScanInforGroups(String cookie, String proxy, String UID, CountDownLatch latch) {
		this.cookie = cookie;
		this.proxy = proxy;
		this.UID = UID;
		this.latch = latch;
	}

	@Override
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
			System.out.println("ERROR: COOKIE DIE .................");
			try {
				Thread.sleep(3000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			this.driver.quit();
		} else {
			// https://mbasic.facebook.com/groups/2458467164187241?view=members

			PrintWriter writer = null;
			try {
				writer = new PrintWriter(
						new FileWriter("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt", true));
				String[] dataUID = this.UID.split("\\|");
				for (int i = 0; i < dataUID.length; i++) {
					Thread.sleep(this.generateRandomMiliseconSleep() * 1000);
					String lineValue = this.getInforGroups(dataUID[i]);
					writer.println(lineValue);
				}
				writer.close();
			} catch (IOException e) {
				e.printStackTrace();
			} catch (InterruptedException e) {
				e.printStackTrace();
			} finally {
				if (writer != null) {
					writer.close();
				}
			}

		}
		this.driver.quit();
	}

	public String getInforGroups(String UID) throws InterruptedException {
		String url = "https://mbasic.facebook.com/groups/2458467164187241?view=members";
		System.out.println(url);
		String urlReplace = url.replace("2458467164187241", UID);
		System.out.println(urlReplace);
		RandomSleep.randomSleep();
		this.driver.get(urlReplace);
		Duration timeDuration = Duration.ofMillis(5000);
		WebDriverWait wait = new WebDriverWait(driver, timeDuration);
		wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

		java.util.List<WebElement> h3Elements = driver.findElements(By.tagName("h3"));
		String countAdmin = "Undefined";
		String countMembers = "Undefined";
		String moreInfors = "";
		for (WebElement h3Element : h3Elements) {
			String h3Content = h3Element.getText();

			if (h3Content.contains("Quản trị viên và người kiểm duyệt")) {
				// Quản trị viên và người kiểm duyệt (6)
				String soAdmin = h3Content.substring(h3Content.indexOf('(') + 1, h3Content.indexOf(')'));
				countAdmin = "Admins: " + soAdmin;
			} else if (h3Content.contains("Thành viên khác")) {
				// Quản trị viên và người kiểm duyệt (6)
				String soThanhVien = h3Content.substring(h3Content.indexOf('(') + 1, h3Content.indexOf(')'));
				countMembers = "Members: " + soThanhVien;
			}
		}
		if (countMembers != "Undefined" && countAdmin == "Undefined") {
			countAdmin = "Admins: 0";
		}
		return UID + "|" + countMembers + "|" + countAdmin;
	}

	public static void main(String[] args) throws IOException, InterruptedException {
		String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Cookies.txt";
		String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt";
		String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";

		ExecutorService executor = Executors.newFixedThreadPool(numberThreads);
		ArrayList<String> DataUID = FileIO.ConverFileToList(fileUID);
		ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
		ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);

		CountDownLatch latch = new CountDownLatch(DataUID.size());
		ArrayList<String> uidSplit = splitUID(5,
				"C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt");
		int flagCookie = 0;
		int flagProxy = 0;
		for (int i = 0; i < uidSplit.size(); i++) {
			Runnable worker = new ScanInforGroups(cookies.get(flagCookie), proxies.get(flagProxy), uidSplit.get(i),
					latch);
			System.out.println(uidSplit.get(i));
			if (flagCookie == cookies.size() - 1) {
				flagCookie = 0;
			}
			if (flagProxy == proxies.size() - 1) {
				flagProxy = 0;
			}
			flagCookie++;
			flagProxy++;
			executor.execute(worker);
		}
		latch.await();
		executor.shutdown();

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

	public int generateRandomMiliseconSleep() {
		int min = 3;
		int max = 10;

		Random random = new Random();
		int randomNumber = random.nextInt(max - min + 1) + min;
		return randomNumber;
	}
}
