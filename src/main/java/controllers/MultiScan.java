package controllers;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.WebElement;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayList;
import java.util.HashSet;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.openqa.selenium.By;

public class MultiScan implements Runnable {

	private WebDriver driver;
	private String cookie;
	private String proxy;
	private String keyWords;
	private String pathFileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Data.txt";
	private boolean isPublic = true;
	FileWriter fileWriter;
	public static int numberThreads = 8;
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

	public String getKeyWords() {
		return this.keyWords;
	}

	public String getProxy() {
		return this.proxy;
	}

	public MultiScan(String cookie, String proxy, String keyWords, CountDownLatch latch) throws IOException {
		this.cookie = cookie;
		this.proxy = proxy;
		this.keyWords = keyWords;
		this.latch = latch;
	}

	// Main
	public static void main(String[] args) throws IOException, InterruptedException {
		String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Cookies.txt";
		String fileKeyWords = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\KeyWords.txt";
		String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";

		ExecutorService executor = Executors.newFixedThreadPool(numberThreads);
		ArrayList<String> listKeyWords = FileIO.ConverFileToList(fileKeyWords);
		ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
		ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);

		CountDownLatch latch = new CountDownLatch(listKeyWords.size());

		int flagKeyWords = 0;
		int flagProxy = 0;
		int flagCookie = 0;

		for (int i = 0; i < listKeyWords.size(); i++) {
			if (flagProxy >= proxies.size()) {
				flagProxy = 0;
			}
			Runnable worker = new MultiScan(cookies.get(i), proxies.get(flagProxy),
					listKeyWords.get(i), latch);
			executor.execute(worker);
			++flagProxy;
		}
		latch.await();
		executor.shutdown();
		System.out.println("KeyWords");
		System.out.println("Done.......................................................");

		// int flagKeyWords = 0;
		// int flagProxy = 0;
		// int flagCookie = 0;

		// for (int i = 0; i < cookies.size(); i++) {
		// if (flagProxy >= proxies.size()) {
		// flagProxy = 0;
		// }
		// Runnable worker = new MultiScan(cookies.get(i), proxies.get(flagProxy),
		// listKeyWords.get(i));
		// executor.execute(worker);
		// ++flagProxy;
		// ++flagKeyWords;
		// if (flagKeyWords == listKeyWords.size() - 1)
		// break;
		// }

		// Iterator<String> iterator = setIndexWordsErrors.iterator();
		// while (iterator.hasNext()) {
		// String keyWord = iterator.next();
		// ++flagKeyWords;
		// Runnable worker = new MultiScan(cookies.get(flagKeyWords), proxies.get(0),
		// keyWord);
		// executor.execute(worker);
		// }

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
		String[] listKeyWords = this.getKeyWords().split("\\|");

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
				writer = new PrintWriter(
						new FileWriter(this.getPathFileUID(), true));
				for (String key : listKeyWords) {
					this.searchActionMFB(key, writer, 12, this.getIsPublic());
					// Random random = new Random();
					// int randomNumber = random.nextInt(10001) + 5000;
					// Thread.sleep(randomNumber);
				}
				writer.close();

				// Thread.sleep(3000);
				this.driver.quit();

			} catch (Exception e) {
				System.out.println("ERROR: File Writer Error....................");
			} finally {
				if (writer != null) {
					writer.close();
				}
			}
		}
		latch.countDown();

	}

	// searchActionMFB
	public void searchActionMFB(String keyWord, PrintWriter fileWrite, int page,
			boolean isPublic) throws InterruptedException {

		String keyWordFinding = "https://mbasic.facebook.com/search/groups/?q=tukhoa&source=filter&isTrending=0&paipv=0&eav=AfY4RML1BTst2gPAYZWQpJi_mrtapnjogU9F9CRuWJXycOdKjFclTvjUZzam3znl6S8";
		String linkSearch = keyWordFinding.replace("tukhoa", keyWord);
		String filterPublicGroups = "&filters=eyJwdWJsaWNfZ3JvdXBzOjAiOiJ7XCJuYW1lXCI6XCJwdWJsaWNfZ3JvdXBzXCIsXCJhcmdzXCI6XCJcIn0ifQ%3D%3D";
		if (isPublic)
			linkSearch += filterPublicGroups;

		this.driver.get(linkSearch);
		Duration timeDuration = Duration.ofMillis(5000);
		WebDriverWait wait = new WebDriverWait(driver, timeDuration);
		wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

		// lay page
		for (int i = 0; i < page; i++) {
			List<WebElement> elements = this.driver
					.findElements(By.cssSelector("a[rel='async-post'][href]"));
			for (WebElement element : elements) {
				String link = element.getAttribute("href");
				int start = link.indexOf("group_id=") + 9;
				int end = link.indexOf("&is_inline&show_text");
				fileWrite.println(link.substring(start, end));
			}
			try {
				WebElement divSeeMoreGroups = this.driver.findElement(By.id("see_more_pager"));
				WebElement linkSeeMoreGroups = divSeeMoreGroups.findElement(By.tagName("a"));
				linkSeeMoreGroups.click();
				wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
				Thread.sleep(this.generateRandomMiliseconSleep() * 1000);
			} catch (Exception e) {
				System.out.println("Chưa fix được lỗi tìm trang không đủ và không tìm thấy groups");
			}
		}
	}

	// searchActionFB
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
			int start = link.indexOf("groups") + 7;
			int end = link.length() - 1;
			String uid = link.substring(start, end);
			boolean isUID = uid.matches("-?\\d+(\\.\\d+)?");
			if (isUID) {
				System.out.println(uid);
			} else {

				// làm sau
			}

		}

	}

	public int generateRandomMiliseconSleep() {
		int min = 3;
		int max = 10;

		Random random = new Random();
		int randomNumber = random.nextInt(max - min + 1) + min;
		return randomNumber;
	}

	// ---------------------------Phát triển sau sử dụng FB.com
	// public void run() {

	// ChromeOptions options = new ChromeOptions();
	// options.addArguments("--disable-notifications");

	// String [] infosProxy = proxy.split("\\:");
	// System.out.println(infosProxy);
	// String host = infosProxy[2];
	// String port = infosProxy[3];
	// String proxyUsername =infosProxy[0];
	// String proxyPassword = infosProxy[1];
	// Proxy proxy = new Proxy();
	// proxy.setHttpProxy(host + ":" + port);
	// proxy.setSocksUsername(proxyUsername);
	// proxy.setSocksPassword(proxyPassword);
	// options.setProxy(proxy);

	// this.driver = new ChromeDriver(options);

	// this.driver.get("https://www.facebook.com/");

	// String cookie = this.getCookie();
	// String javascriptCode = "javascript:void(function(){ function setCookie(t) {
	// var list = t.split(\"; \"); console.log(list); for (var i = list.length - 1;
	// i >= 0; i--) { var cname = list[i].split(\"=\")[0]; var cvalue =
	// list[i].split(\"=\")[1]; var d = new Date(); d.setTime(d.getTime() +
	// (7*24*60*60*1000)); var expires = \";domain=.facebook.com;expires=\"+
	// d.toUTCString(); document.cookie = cname + \"=\" + cvalue + \"; \" + expires;
	// } } function hex2a(hex) { var str = \"\"; for (var i = 0; i < hex.length; i
	// += 2) { var v = parseInt(hex.substr(i, 2), 16); if (v) str +=
	// String.fromCharCode(v); } return str; } setCookie(\""
	// + cookie + "\"); location.href = \"https://facebook.com\"; })();";
	// JavascriptExecutor jsExecutor = (JavascriptExecutor) this.driver;
	// jsExecutor.executeScript(javascriptCode);

	// String[] listKeyWords = this.getKeyWords().split("\\|");
	// for (String keyWord : listKeyWords) {
	// try {

	// this.searchAction(keyWord, "chua co gia tri");
	// } catch (InterruptedException e) {
	// e.printStackTrace();
	// }
	// }
	// this.driver.close();
	// }
}
