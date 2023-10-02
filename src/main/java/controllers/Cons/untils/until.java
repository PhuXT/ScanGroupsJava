package controllers.Cons.untils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.LaxRedirectStrategy;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import controllers.ContainsVariable;

public class until {
    public static Map<String, String> getCookie(String inforsAccount) throws IOException {
        Map<String, String> mapInforsAccount = new HashMap<>();
        String[] arrInfosAccount = inforsAccount.split("\\|");
        String uidUserArr[] = inforsAccount.split(";");
        String UID = "";

        for (String uid : uidUserArr) {
            if (uid.contains("c_user")) {
                UID = uid.split("=")[1];
                mapInforsAccount.put("UID", UID);
            }
        }
        if (inforsAccount.split("\\|").length >= 2) {
            mapInforsAccount.put("cookie", arrInfosAccount[0]);
            mapInforsAccount.put("userAgent", arrInfosAccount[1]);

        } else {
            mapInforsAccount.put("cookie", inforsAccount);
            mapInforsAccount.put("userAgent", getRandomUserAgent());
        }
        return mapInforsAccount;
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

    public static HttpClient configHTTPClient(HttpClient httpClient, String proxy) {
        if (ContainsVariable.useProxyScanUID) {
            String[] infosProxy = proxy.split("\\:");
            String host = infosProxy[2];
            int port = Integer.parseInt(infosProxy[3]);
            String proxyUsername = infosProxy[0];
            String proxyPassword = infosProxy[1];
            HttpHost proxyConfig = new HttpHost(host, port);
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                    new AuthScope(host, port),
                    new UsernamePasswordCredentials(proxyUsername, proxyPassword));
            RequestConfig requestConfig = RequestConfig.custom()
                    .setRedirectsEnabled(false) // Chặn tự động redirect
                    .build();
            httpClient = HttpClients.custom()
                    .setDefaultCredentialsProvider(credentialsProvider)
                    .setDefaultRequestConfig(RequestConfig.custom()
                            .setSocketTimeout(4000)
                            .setConnectTimeout(4000)
                            .build())
                    .setProxy(proxyConfig)
                    .setDefaultRequestConfig(requestConfig)
                    // .setRedirectStrategy(new LaxRedirectStrategy())
                    .build();

        } else {
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(20000)
                    .setSocketTimeout(20000)
                    .setRedirectsEnabled(false).build(); // Chặn tự động redirect
            httpClient = HttpClients.custom()
                    .setDefaultRequestConfig(requestConfig)
                    // test
                    // .setRedirectStrategy(new LaxRedirectStrategy())
                    .build();

        }
        return httpClient;
    }

    public static Map<String, String> getFBDTSG(HttpClient httpClient, String cookie, String userAgent)
            throws Exception {
        Map<String, String> mapInforDTSG = new HashMap<>();

        String urlGetFBDTSG = "https://mbasic.facebook.com";
        HttpGet httpGet = new HttpGet(urlGetFBDTSG);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("authority", "https://mbasic.facebook.com");
        httpGet.setHeader("accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        httpGet.setHeader("accept-language", "en-US,en;q=0.9");
        httpGet.setHeader("cache-control", "max-age=0");
        httpGet.setHeader("dpr", "1");
        httpGet.setHeader("sec-ch-prefers-color-scheme", "light");
        httpGet.setHeader("sec-ch-ua",
                "\"Chromium\";v=\"116\", \"Not)A;Brand\";v=\"24\", \"Google Chrome\";v=\"116\"");
        httpGet.setHeader("sec-ch-ua-full-version-list",
                "\"Chromium\";v=\"116.0.5845.141\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.141\"");
        httpGet.setHeader("sec-ch-ua-mobile", "?0");
        httpGet.setHeader("sec-ch-ua-model", "\"\"");
        httpGet.setHeader("sec-ch-ua-platform", "\"Windows\"");
        httpGet.setHeader("sec-ch-ua-platform-version", "\"10.0.0\"");
        httpGet.setHeader("sec-fetch-dest", "document");
        httpGet.setHeader("sec-fetch-mode", "navigate");
        httpGet.setHeader("sec-fetch-site", "none");
        httpGet.setHeader("sec-fetch-user", "?1");
        httpGet.setHeader("upgrade-insecure-requests", "1");
        httpGet.setHeader("user-agent", userAgent);
        httpGet.setHeader("viewport-width", "564");

        randomSleep(4000, 15000);
        HttpResponse response = ((HttpClient) httpClient).execute(httpGet);
        String fb_dtsg = null;
        String jazoest = null;
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();

        // tesst
        Header[] headers = response.getAllHeaders();
        String urlRiderect = "";
        for (Header header : headers) {
            String name = header.getName().toString().trim();
            if (name.equals("Request URL")) {
                System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
            if (name.equals("Location")) {
                System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
        }

        if (urlRiderect != "") {
            if (urlRiderect.contains("956"))
                throw new Exception("Checkpoint 956");
            if (urlRiderect.contains("282"))
                throw new Exception("Checkpoint 282");

        }

        String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
        Document doc = Jsoup.parse(htmlContent);
        Element inputElement = doc.select("input[name=fb_dtsg]").first();
        fb_dtsg = inputElement.attr("value");
        inputElement = doc.select("input[name=jazoest]").first();
        jazoest = inputElement.attr("value");
        mapInforDTSG.put("jazoest", jazoest);
        mapInforDTSG.put("fb_dtsg", fb_dtsg);

        return mapInforDTSG;
    }

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay;
        Thread.sleep(delay);
    }

}
