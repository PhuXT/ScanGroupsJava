package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.apache.http.HttpResponse;
// import org.apache.http.StatusLine;
import org.apache.http.StatusLine;

public class getTokenFromCookie implements Runnable {
    private String cookie;

    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public String getCookie() {
        return this.cookie;
    }

    public getTokenFromCookie(String cookie) {
        this.cookie = cookie;

    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookieScanInfoGroups.txt";

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestJoinAndClaimGroups);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);

        for (int i = 0; i < cookies.size(); i++) {

            Runnable worker = new getTokenFromCookie(cookies.get(i));

            executor.execute(worker);

        }
    }

    @Override
    public void run() {
        String uidUser = this.cookie.split(";")[1].split("=")[1];
        System.out.println(uidUser + "running......");
        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();

        PrintWriter writer = null;
        RequestConfig requestConfig = RequestConfig.custom()
                .setRedirectsEnabled(false) // Chặn tự động redirect
                .build();
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credentialsProvider)
                .setDefaultRequestConfig(requestConfig)
                .build()) {

            // https://adsmanager.facebook.com/adsmanager/manage/campaigns
            // https://adsmanager.facebook.com/adsmanager/manage/campaigns?act=1432697580388757&nav_source=no_referrer

            String linkGetUrlToken = "https://adsmanager.facebook.com/adsmanager/manage/campaigns";

            String cookie = this.getCookie().split("\\|")[0];
            String userAgent = "";
            if (ContainsVariable.useRandomUserAgentGetToken) {
                userAgent = getRandomUserAgent();
            } else {
                userAgent = this.getCookie().split("\\|")[1];
            }

            HttpGet httpGet = new HttpGet(linkGetUrlToken);
            Header cookieHeader = new BasicHeader("Cookie", cookie);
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
            httpGet.addHeader("User-Agent", userAgent);

            randomSleep(ContainsVariable.minDelayScanInfor, ContainsVariable.maxDelayScamInfor);
            HttpResponse response = httpClient.execute(httpGet);

            StatusLine statusLine = response.getStatusLine();
            int statusCode = statusLine.getStatusCode();

            if (statusCode != 200) {
                throw new Exception("Check Point");
            }

            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            int startIndex = htmlContent.indexOf("window.location.replace") + 25;
            int endIndex = htmlContent.indexOf(";</script>", startIndex) - 2;
            String link = htmlContent.substring(startIndex, endIndex);
            link = link.replace("\\", "");

            // Get Token
            httpGet = new HttpGet(link);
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
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/95.0.4638.69 Safari/537.36 RuxitSynthetic/1.0 v5623360035886349865 t108896256523930349 ath1fb31b7a altpriv cvcv=2 smf=0");

            randomSleep(ContainsVariable.minDelayScanInfor, ContainsVariable.maxDelayScamInfor);
            response = httpClient.execute(httpGet);

            statusLine = response.getStatusLine();
            statusCode = statusLine.getStatusCode();

            if (statusCode != 200) {
                throw new Exception("Check Point");
            }

            htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            startIndex = htmlContent.indexOf("accessToken") + 13;
            endIndex = htmlContent.indexOf(";window.__accessTokenExpirySecondsRemaining") - 1;
            String token = htmlContent.substring(startIndex, endIndex);
            System.out.println(cookie + "|" + userAgent + "||" + token);

        } catch (Exception e) {
        }

    }

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay;
        Thread.sleep(delay);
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
