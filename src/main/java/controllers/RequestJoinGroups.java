package controllers;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.StatusLine;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.EntityBuilder;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.asynchttpclient.Response;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;

import com.google.common.net.MediaType;

import net.bytebuddy.implementation.bytecode.Throw;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class RequestJoinGroups implements Runnable {
    private String cookie;
    private String proxy;
    private String listUIDNoAdmins;
    private ArrayList<String> UIDGroupsERRO;
    FileWriter fileWriter;
    public static int numberPageGetUID = ContainsVariable.numberPageGetUID;
    public static Set<String> setIndexWordsErrors = new HashSet<>();

    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public void setProxy(String proxy) {
        this.cookie = proxy;
    }

    public String getCookie() {
        return this.cookie;
    }

    public String getListUIDNoAdmins() {
        return this.listUIDNoAdmins;
    }

    public String getProxy() {
        return this.proxy;
    }

    public RequestJoinGroups(String cookie, String proxy, String listUIDNoAdmins, ArrayList<String> UIDGroupsERRO)
            throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listUIDNoAdmins = listUIDNoAdmins;
        this.UIDGroupsERRO = UIDGroupsERRO;
    }

    // Run ----------------------------
    @Override
    public void run() {
        String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36";
        try {
            userAgent = getRandomUserAgent();
        } catch (IOException e) {
            e.printStackTrace();
        }
        String[] infosProxy = proxy.split("\\:");
        String host = infosProxy[2];
        int port = Integer.parseInt(infosProxy[3]);
        String proxyUsername = infosProxy[0];
        String proxyPassword = infosProxy[1];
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
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setSocketTimeout(10000)
                        .setConnectTimeout(10000)
                        .build())
                .setProxy(proxy)
                .setDefaultRequestConfig(requestConfig)
                // .setRedirectStrategy(new LaxRedirectStrategy())
                .build()) {

            // Get FB_dtsg --------------------------
            String urlGetFBDTSG = "https://m.facebook.com/composer/ocelot/async_loader/?publisher=feed";
            HttpGet httpGet = new HttpGet(urlGetFBDTSG);
            Header cookieHeader = new BasicHeader("Cookie", this.getCookie());
            httpGet.setHeader(cookieHeader);
            httpGet.setHeader("authority", "m.facebook.com");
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

            randomSleep(7000, 20000);
            HttpResponse response = httpClient.execute(httpGet);

            StatusLine statusLine = response.getStatusLine();
            int statusCode = statusLine.getStatusCode();
            String uidUser = this.cookie.split(";")[1].split("=")[1];
            String fb_dtsg = null;
            String jazoest = null;
            String spinR = null;
            String spinT = null;

            if (statusCode == 301) {
                UIDGroupsERRO.add(this.listUIDNoAdmins);
                throw new Exception(uidUser + "Khong lay duoc fb_dtsg");
            }
            if (statusCode == 302) {
                UIDGroupsERRO.add(this.listUIDNoAdmins);
                throw new Exception(uidUser + "Check Point");
            }
            if (statusCode == 200) {
                String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
                int startIndexDTSG = htmlContent.indexOf("\\\"dtsg\\\":\\\"NA") + 11;
                int endIndexDTSG = htmlContent.indexOf("\\\",\\\"uploadDomain\\",
                        htmlContent.indexOf("\\\"dtsg\\\":\\\"NA"));
                fb_dtsg = htmlContent.substring(startIndexDTSG, endIndexDTSG);

                int startIndexJazoest = htmlContent.indexOf("\"jazoest\\\" value=\\\"") + 19;
                int endIndexJazoest = htmlContent.indexOf("\\\" autocomplete=\\\"off\\\"",
                        htmlContent.indexOf("\"jazoest\\\" value=\\\""));
                jazoest = htmlContent.substring(startIndexJazoest, endIndexJazoest);

                // Lay Spin R T
                int startIndex = htmlContent.indexOf("__spin_r\\\":") + 11;
                int endIndex = htmlContent.indexOf(",\\\"__spin_b\\\"", startIndex - 11);
                spinR = htmlContent.substring(startIndex, endIndex);

                startIndex = htmlContent.indexOf("\"__spin_t\\\":") + 12;
                endIndex = htmlContent.indexOf(",\\\"vip\\\":\\", startIndex - 12);
                spinT = htmlContent.substring(startIndex, endIndex);

                System.out.println(uidUser + "| fb_dtsg: " + fb_dtsg + "| jazoest: " + jazoest + "| spinR:" + spinR
                        + "| spinT:" + spinT);

            } else {
                throw new Exception(uidUser + " loi chua xac dinh " + statusCode);
            }

            // End Get FB_dtsg ----------------------

            if (fb_dtsg != null) {
                String[] listUID = this.getListUIDNoAdmins().split("\\|");
                String filePath = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\GroupsCheckedAdmins.txt";
                for (int i = 0; i < listUID.length; i++) {
                    writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(filePath, true), "UTF-8"));
                    String statusJoinGroups = uidUser + "|Not Join: " + listUID[i];
                    String urlJoinGroup = "https://mbasic.facebook.com/a/group/join/?group_id=UID";
                    urlJoinGroup = urlJoinGroup.replace("UID", listUID[i]);
                    HttpPost httpPost = new HttpPost(urlJoinGroup);
                    cookieHeader = new BasicHeader("Cookie", this.getCookie());
                    httpPost.setHeader(cookieHeader);
                    httpPost.setHeader("authority", "https://mbasic.facebook.com/");
                    httpPost.setHeader("accept",
                            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
                    httpPost.setHeader("accept-language", "en-US,en;q=0.9");
                    httpPost.setHeader("cache-control", "max-age=0");
                    httpPost.setHeader("dpr", "1");
                    httpPost.setHeader("sec-ch-prefers-color-scheme", "light");
                    httpPost.setHeader("sec-ch-ua",
                            "\"Chromium\";v=\"116\", \"Not)A;Brand\";v=\"24\", \"Google Chrome\";v=\"116\"");
                    httpPost.setHeader("sec-ch-ua-full-version-list",
                            "\"Chromium\";v=\"116.0.5845.141\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.141\"");
                    httpPost.setHeader("sec-ch-ua-mobile", "?0");
                    httpPost.setHeader("sec-ch-ua-model", "\"\"");
                    httpPost.setHeader("sec-ch-ua-platform", "\"Windows\"");
                    httpPost.setHeader("sec-ch-ua-platform-version", "\"10.0.0\"");
                    httpPost.setHeader("sec-fetch-dest", "document");
                    httpPost.setHeader("sec-fetch-mode", "navigate");
                    httpPost.setHeader("sec-fetch-site", "none");
                    httpPost.setHeader("sec-fetch-user", "?1");
                    httpPost.setHeader("upgrade-insecure-requests", "1");
                    httpPost.setHeader("user-agent", userAgent);
                    httpPost.setHeader("viewport-width", "564");
                    httpPost.setHeader("origin", "https://mbasic.facebook.com");
                    httpPost.setHeader("referer", urlJoinGroup);
                    httpPost.setHeader("content-type", "application/x-www-form-urlencoded");

                    // Body request
                    List<NameValuePair> params = new ArrayList<>();
                    params.add(new BasicNameValuePair("fb_dtsg", fb_dtsg));
                    params.add(new BasicNameValuePair("jazoest", jazoest));
                    HttpEntity entity = new UrlEncodedFormEntity(params);
                    httpPost.setEntity(entity);
                    randomSleep(ContainsVariable.minDelay, ContainsVariable.maxDelay);
                    response = httpClient.execute(httpPost);
                    statusLine = response.getStatusLine();
                    statusCode = statusLine.getStatusCode();
                    Header locationHeader = response.getFirstHeader("Location");
                    String urlRidirect = locationHeader.getValue();
                    if (urlRidirect.contains("checkpoint")) {
                        for (int index = i; i < listUID.length; i++) {
                            UIDGroupsERRO.add(listUID[index]);
                        }
                        throw new Exception(uidUser + " CheckPoint");
                    }

                    // Join thanh cong Kiem tra admin
                    if (urlRidirect.contains("groups")) {
                        statusJoinGroups = "";
                        statusJoinGroups = uidUser + "|Joined: " + listUID[i];
                        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
                        String urlReferRer = "https://www.facebook.com/groups/UID/members";
                        urlReferRer = urlReferRer.replace("UID", listUID[i]);
                        httpPost = new HttpPost(urlClaimGroups);
                        cookieHeader = new BasicHeader("Cookie", this.getCookie());
                        httpPost.setHeader(cookieHeader);
                        httpPost.setHeader("authority", "www.facebook.com");
                        httpPost.setHeader("accept", "*/*");
                        httpPost.setHeader("accept-language", "en-US,en;q=0.9");
                        httpPost.setHeader("cache-control", "max-age=0");
                        httpPost.setHeader("dpr", "1");
                        httpPost.setHeader("sec-ch-prefers-color-scheme", "light");
                        httpPost.setHeader("sec-ch-ua",
                                "\"Chromium\";v=\"116\", \"Not)A;Brand\";v=\"24\", \"Google Chrome\";v=\"116\"");
                        httpPost.setHeader("sec-ch-ua-full-version-list",
                                "\"Chromium\";v=\"116.0.5845.141\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.141\"");
                        httpPost.setHeader("sec-ch-ua-mobile", "?0");
                        httpPost.setHeader("sec-ch-ua-model", "\"\"");
                        httpPost.setHeader("sec-ch-ua-platform", "\"Windows\"");
                        httpPost.setHeader("sec-ch-ua-platform-version", "\"10.0.0\"");
                        httpPost.setHeader("sec-fetch-dest", "empty");
                        httpPost.setHeader("sec-fetch-mode", "cors");
                        httpPost.setHeader("sec-fetch-site", "same-origin");
                        httpPost.setHeader("sec-fetch-user", "?1");
                        httpPost.setHeader("user-agent", userAgent);
                        httpPost.setHeader("viewport-width", "564");
                        httpPost.setHeader("origin", "https://www.facebook.com");
                        httpPost.setHeader("referer", urlReferRer);
                        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
                        httpPost.setHeader("x-asbd-id", "129477");
                        httpPost.setHeader("x-fb-friendly-name", "GroupsCometMembersInviteAdminMutation");

                        // Body Request
                        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=2q&__hs=19606.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1008464652&__s=z7nz74:ysvi4d:5bbpvf&__hsi=7275659619784797715&__dyn=7AzHK4HzEmgDx-5Q1ryaxG4QjFwLBwopU98nwgUao4ubyQdwSAxacyUco5S3O2Saxa1NwJwpUe8hw8u5UB0fi0LVEtwMw5Qx278bbwto88422y11xmfz822wtU4a3a4oaEnxO0Bo4O2-2l2Utwwg4u0Mo4G1hx-3m1mzXw8W58jwGzEjzFU5e7oqBwJK2W5olwUwOzEjUlDw-wUwxwhFVovUy2a0SEuBwFKq2-azqwqo4i223908O3216xi4UdUcojxK2B0LwNwJwxyo566k1FwgU4q3G&__csr=gBk2l5l5lbOil5N5Et8Y9TvPT2Rl24AHNeBQ_d9-xneyQgG_sWlETisCGO-JayWvKRBpa_VmRqCAihrUx15ujRCCi8l9pGLiF4Fya8QAWlnjJ_K4GGjAfDqlVbZ24WhdDhtpJrG8KQajnx6QEHmu4i0wgx2HQBpuGGFaXWFbzawJKqGGUtCAJpqLJ28Wia-udGiZ4gPAy8OWghxyEKtfKcjypQil4h8OQhoG8LU9u4oS5FA9z4-miroWteibF344WBG6AHUO9gborK8ABxKbpUWUkyF9UyfAFe9DyEqBzUpyoG-ahUW6EK7kexHh9te44p4K5EF164kuUrxGfy-EycyUO6EpGAiaxS6U8V8ixzyEnLAyryoaWVUkxu2C2K260aBw30k04wo5i0tC0fiIw1C8WaCw7Mw8q06e9YB1OE1JE1ro1eU07wxe0ejw1lfde0c0w2oOkaxKvwFyu4kbxCKeyF2x2EgMF45ga8989E-5E1Io2Jw4QgK3i2OE1kNZ2h0ll9P0qE14U1OpIWx25U6-48J05iwbi17wgUao6i5ojQ8w5kwtawcJ077xi1rw2H8y8g8kfzoGq087ohw2580Aa0IGa8w4Rwdq8waSrg0GauUlxC9o2gP02U2w8q0dNxBybQ8Vx85K0my0sa05bx0c82lguwur8cwSwCKbyuHxwyK2G2C9wmU1xE4S320ugGDgC0baGEV0k8621oyE1FolwJwavg36w7iFG49Q3e1Z80BA0BU5a4A0nadxPFe&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&lsd=1BS2VdEv8OeOm2CWvwUuOr&__spin_r=SPINR&__spin_b=trunk&__spin_t=SPINT&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometMembersInviteAdminMutation&variables={\"groupID\":\"GROUPIDD\",\"memberID\":\"UIDUSER\",\"input\":{\"admin_type\":\"admin\",\"group_id\":\"GROUPIDD\",\"source\":\"member_list\",\"user_id\":\"UIDUSER\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"3\"},\"scale\":1,\"isContextualProfile\":false}&server_timestamps=true&doc_id=6468861103232606";
                        requestBody = requestBody.replace("UIDUSER", uidUser);
                        requestBody = requestBody.replace("FBJAZOEST", jazoest);
                        requestBody = requestBody.replace("SPINR", spinR);
                        requestBody = requestBody.replace("SPINT", spinT);
                        requestBody = requestBody.replace("GROUPIDD", listUID[i]);
                        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

                        HttpEntity entity2 = new StringEntity(requestBody);
                        httpPost.setEntity(entity2);
                        randomSleep(10000, 20000);

                        response = httpClient.execute(httpPost);
                        String responseBody = EntityUtils.toString(response.getEntity());
                        if (responseBody.contains("A server error field_exception occured.")) {
                            statusJoinGroups += "| Become Admin: False";
                        } else if (responseBody.contains("Please review your account")) {
                            for (int index = i; i < listUID.length; i++) {
                                UIDGroupsERRO.add(listUID[index]);
                            }
                            throw new Exception(uidUser + " Check point");
                        } else if (responseBody.contains("group_add_admin")) {
                            statusJoinGroups += "| Become Admin: True";
                        } else {
                            statusJoinGroups += "| Becom Admin: Khong Xac Dinh";
                        }
                    }
                    System.out.println(statusJoinGroups);
                    writer.println(statusJoinGroups);
                    writer.close();

                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        } finally {
            if (writer != null) {
                writer.close();
            }
        }

    }

    // Main --------------------------
    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookiesClaimAdmin.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDNoAdmins.txt";
        ArrayList<String> listUIDSplit = splitUID(ContainsVariable.numberOfGroupsNeededToJoin, fileUID);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        // ExecutorService executor =
        // Executors.newFixedThreadPool(ContainsVariable.numberThreads);

        // Lưu các uid chưa check được do check point ra 1 arralu list
        ArrayList<String> uidGroupsCheckedError = new ArrayList<>();
        Thread[] threads = new Thread[ContainsVariable.threadRequestJoinAndClaimGroups];

        int flagProxy = 0;
        for (int i = 0; i <= listUIDSplit.size() - 1; i++) {
            if (flagProxy >= proxies.size()) {
                flagProxy = 0;
            }
            Thread thread = new Thread(new RequestJoinGroups(cookies.get(i),
                    proxies.get(flagProxy),
                    listUIDSplit.get(i), uidGroupsCheckedError));
            thread.start();
            threads[i] = thread;
            ++flagProxy;
        }

        // Đợi cho tất cả các luồng kết thúc
        for (Thread thread : threads) {
            if (thread == null) {
                continue;
            }
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("Result ArrayList: " + uidGroupsCheckedError);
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
        int index = new Random().nextInt(listUserAgent.size() - 1);
        if (index <= 0) {
            index = 0;
        }
        return listUserAgent.get(index);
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

}
