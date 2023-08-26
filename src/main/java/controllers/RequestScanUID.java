package controllers;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.cookie.BasicClientCookie;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.apache.http.HttpResponse;

public class RequestScanUID implements Runnable {
    private String cookie;
    private String proxy;
    private String keyWords;
    private String pathFileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt";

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

    public RequestScanUID(String cookie, String proxy, String keyWords) throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.keyWords = keyWords;
    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Cookies.txt";
        String fileKeyWords = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\KeyWords.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        ArrayList<String> listKeyWords = FileIO.ConverFileToList(fileKeyWords);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        int flagProxy = 0;

        for (int i = 0; i < listKeyWords.size(); i++) {
            if (flagProxy >= proxies.size()) {
                flagProxy = 0;
            }
            Runnable worker = new RequestScanUID(cookies.get(i), proxies.get(flagProxy),
                    listKeyWords.get(i));
            executor.execute(worker);
            ++flagProxy;
        }

        System.out.println("-----------------Done-----------------------");

    }

    @Override
    public void run() {
        String[] infosProxy = proxy.split("\\:");
        String host = infosProxy[2];
        int port = Integer.parseInt(infosProxy[3]);
        String proxyUsername = infosProxy[0];
        String proxyPassword = infosProxy[1];
        String[] listKeyWords = this.getKeyWords().split("\\|");
        HttpHost proxy = new HttpHost(host, port);
        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(
                new AuthScope(host, port),
                new UsernamePasswordCredentials(proxyUsername, proxyPassword));
        PrintWriter writer = null;
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credentialsProvider)
                .setProxy(proxy)
                .build()) {
            writer = new PrintWriter(
                    new FileWriter(this.getPathFileUID(), true));
            for (String key : listKeyWords) {
                System.out.println(key);
                for (int page = 0; page <= ContainsVariable.numberPageGetUID; page++) {
                    String url = getUrl(key, page, true);
                    HttpGet httpGet = new HttpGet(url);
                    System.out.println(url);
                    Header cookieHeader = new BasicHeader("Cookie", this.getCookie());
                    httpGet.setHeader(cookieHeader);
                    httpGet.setHeader("Accept-Language", "en-US,en;q=0.9");
                    httpGet.setHeader("Referer", "https://mbasic.facebook.com/");
                    httpGet.setHeader("Accept",
                            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
                    RandomSleep.randomSleep();
                    HttpResponse response = httpClient.execute(httpGet);
                    String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
                    Document document = Jsoup.parse(htmlContent);
                    Elements anchorTagsWithKeyword = document.select("a[href*=group_id]");
                    for (Element anchorTag : anchorTagsWithKeyword) {
                        String tagUrl = anchorTag.toString();
                        String uid = tagUrl.substring(tagUrl.indexOf("group_id=") + 9,
                                tagUrl.indexOf("&amp;is_inline"));
                        System.out.println(uid);
                        writer.println(uid);
                    }
                }
                writer.close();
            }

        } catch (Exception e) {
            System.out.println("Em chua biet fix :(");
            e.printStackTrace();
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public static String getUrl(String keyWord, int page, boolean isPublic) {
        String url = "https://mbasic.facebook.com/search/groups/?q=keyword&source=filter&isTrending=0&paipv=0&eav=AfYkVCDv8QBsiv2IiRjr4LUAZu-7A06bKlZvimh8n2I8RC3MMa9GYWLYxw4BqtXCLmk&pn=keyPage&usid=cc1c19b478da9980da6323302073ab15&tsid&refid=46";
        String filterPublicGroups = "&filters=eyJwdWJsaWNfZ3JvdXBzOjAiOiJ7XCJuYW1lXCI6XCJwdWJsaWNfZ3JvdXBzXCIsXCJhcmdzXCI6XCJcIn0ifQ%3D%3D";
        if (isPublic) {
            url += filterPublicGroups;
        }
        url = url.replace("keyword", keyWord);
        url = url.replace("keyPage", page + "");
        url = url.replace(" ", "%20");
        return url;
    }

}