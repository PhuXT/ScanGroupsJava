package controllers;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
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
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.LaxRedirectStrategy;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;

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

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.numberThreads);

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
        RequestConfig requestConfig = RequestConfig.custom()
                .setRedirectsEnabled(false) // Chặn tự động redirect
                .build();
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credentialsProvider)
                .setProxy(proxy)
                .setDefaultRequestConfig(requestConfig)
                // .setRedirectStrategy(new LaxRedirectStrategy())
                .build()) {
            writer = new PrintWriter(
                    new FileWriter(this.getPathFileUID(), true));
            String url = "";
            for (String key : listKeyWords) {
                for (int page = 0; page <= ContainsVariable.numberPageGetUID; page++) {
                    // Search
                    if (page == 0) {
                        url = getUrl(key, true);
                    }
                    HttpGet httpGet = new HttpGet(url);
                    Header cookieHeader = new BasicHeader("Cookie", this.getCookie());
                    httpGet.setHeader(cookieHeader);
                    httpGet.setHeader("Referer", "https://mbasic.facebook.com/");
                    httpGet.setHeader("Accept",
                            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
                    httpGet.setHeader("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
                    httpGet.setHeader("Dpr", "1");
                    httpGet.setHeader("Sec-Ch-Prefers-Color-", "light");

                    httpGet.setHeader("Sec-Ch-Ua", "Chromium;v=116, \"Not)A;Brand\";v=24, \"Google Chrome\";v=116");
                    httpGet.addHeader("Sec-Ch-Ua-Full-Version-List",
                            "\"Chromium\";v=\"116.0.5845.111\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.111\"");

                    httpGet.setHeader("Sec-Ch-Ua-Mobile", "?0");
                    httpGet.setHeader("Sec-Ch-Ua-Model", "");
                    httpGet.setHeader("Sec-Ch-Ua-Platform", "Windows");
                    httpGet.setHeader("Sec-Ch-Ua-Platform-Version", "10.0.0");
                    httpGet.setHeader("Sec-Fetch-Dest", "document");
                    httpGet.setHeader("Sec-Fetch-Mode", "navigate");
                    httpGet.setHeader("Sec-Fetch-Site", "none");
                    httpGet.setHeader("Sec-Fetch-User", "?1");
                    httpGet.setHeader("Upgrade-Insecure-Requests", "1");
                    httpGet.addHeader("User-Agent",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36");
                    httpGet.setHeader("Viewport-Width", "811");

                    RandomSleep.randomSleep();
                    HttpResponse response = httpClient.execute(httpGet);
                    // org.apache.http.Header[] headers = response.getAllHeaders();
                    // for (org.apache.http.Header header : headers) {
                    // System.out.println(header.getName() + ": " + header.getValue());
                    // }
                    StatusLine statusLine = response.getStatusLine();
                    int statusCode = statusLine.getStatusCode();
                    System.out.println(statusCode);

                    if (statusCode != 200) {
                        writer.close();
                        throw new Exception("Check Point");
                    }

                    String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");

                    Document document = Jsoup.parse(htmlContent);
                    Elements anchorTagsWithKeyword = document.select("a[href*=group_id]");
                    for (Element anchorTag : anchorTagsWithKeyword) {
                        String tagUrl = anchorTag.toString();
                        String uid = tagUrl.substring(tagUrl.indexOf("group_id=") + 9,
                                tagUrl.indexOf("&amp;is_inline"));
                        writer.println(uid);
                    }
                    Element divSeeMorePaper = document.getElementById("see_more_pager");
                    if (divSeeMorePaper != null) {
                        Elements links = divSeeMorePaper.select("a");
                        for (Element link : links) {
                            url = link.attr("href");
                        }
                    } else {
                        break;
                    }
                }
            }
            writer.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public static String getUrl(String keyWord, boolean isPublic) {
        String keyWordEnCoded = "";
        try {
            keyWordEnCoded = URLEncoder.encode(keyWord, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String url = "https://mbasic.facebook.com/search/groups/?q=keyword&source=filter&isTrending=0&paipv=0";
        String filterPublicGroups = "&filters=eyJwdWJsaWNfZ3JvdXBzOjAiOiJ7XCJuYW1lXCI6XCJwdWJsaWNfZ3JvdXBzXCIsXCJhcmdzXCI6XCJcIn0ifQ%3D%3D";
        if (isPublic) {
            url += filterPublicGroups;
        }
        url = url.replace("keyword", keyWordEnCoded);
        return url;
    }

    public static HttpGet getConfigGetCheckLiveCookie(String cookie) {
        HttpGet httpGet = new HttpGet("https://mbasic.facebook.com");
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("Accept-Language", "en-US,en;q=0.9");
        httpGet.setHeader("Referer", "https://google.com");
        httpGet.setHeader("Accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        return httpGet;
    }

    public static String checkStatusCookie(Document document) {
        // 282 //956 //cookie sai //ket tim //live
        return "";
    }

}
