package controllers;

import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.apache.http.HttpResponse;
// import org.apache.http.StatusLine;

public class ScanInforGroupUseRequest implements Runnable {
    private String cookie;
    private String proxy;
    private String token;
    private String dataUID;
    private String pathFileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt";
    FileWriter fileWriter;
    public static Set<String> setIndexWordsErrors = new HashSet<>();
    private static final Object fileWriteLock = new Object();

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

    public String getDataUID() {
        return this.dataUID;
    }

    public void setDataUID(String dataUID) {
        this.dataUID = dataUID;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getProxy() {
        return this.proxy;
    }

    public ScanInforGroupUseRequest(String cookie, String token, String listUID, String proxy) {
        this.cookie = cookie;
        this.token = token;
        this.dataUID = listUID;
        this.proxy = proxy;

    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookieScanInfoGroups.txt";
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDScanInforGroups.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        String fileToken = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Tokens.txt";

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanInforGroups);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> tokens = FileIO.ConverFileToList(fileToken);
        int flagCookieToken = 0;
        int flagProxy = 0;

        ArrayList<String> dataUIDSplit = splitUID(ContainsVariable.count_UIDCheck, fileUID);
        for (int i = 0; i < dataUIDSplit.size(); i++) {
            if (flagCookieToken == (cookies.size() - 1)) {
                flagCookieToken = 0;
            }
            if (flagProxy == (proxies.size() - 1)) {
                flagProxy = 0;
            }
            Runnable worker = new ScanInforGroupUseRequest(cookies.get(flagCookieToken), tokens.get(flagCookieToken),
                    dataUIDSplit.get(i), proxies.get(flagProxy));
            executor.execute(worker);
            flagCookieToken++;
            flagProxy++;
        }

    }

    @Override
    public void run() {
        String userAgent = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0.4430.93 Safari/537.36 RuxitSynthetic/1.0 v3949790320247114265 t1171836933865741988 ath2653ab72 altpriv cvcv=2 smf=0";

        if (ContainsVariable.useRandomUserAgentScanInfor) {

            try {
                userAgent = getRandomUserAgent();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            userAgent = this.cookie.split("\\|")[1];
        }

        ArrayList<String> dataToWrite = new ArrayList<>();
        String uidUser = this.cookie.split(";")[1].split("=")[1];
        System.out.println(uidUser + "running......");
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
        // PrintWriter writer = null;
        // BufferedWriter writer = null;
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
            // writer = new PrintWriter(
            // new FileWriter(this.getPathFileUID(), true));

            // writer = new BufferedWriter(new FileWriter(this.getPathFileUID(), true));
            String[] dataUID = this.getDataUID().split("\\|");

            for (String uid : dataUID) {
                String line = uid;
                String memberCount = "undefined";
                String admins = "undefined";

                String urlName = "https://graph.facebook.com/v17.0/GroupsID?fields=member_count&access_token=AccessToken";
                String urlAdmin = "https://graph.facebook.com/v17.0/GroupsID/admins?access_token=AccessToken";
                urlName = urlName.replace("GroupsID", uid);
                urlName = urlName.replace("AccessToken", token);
                urlAdmin = urlAdmin.replace("GroupsID", uid);
                urlAdmin = urlAdmin.replace("AccessToken", token);
                HttpGet httpGet = new HttpGet(urlName);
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
                httpGet.addHeader("User-Agent", userAgent);

                randomSleep(ContainsVariable.minDelayScanInfor, ContainsVariable.maxDelayScamInfor);
                HttpResponse response = httpClient.execute(httpGet);

                String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
                Document document = Jsoup.parse(htmlContent);
                Element body = document.body();
                String jsonText = body.text();
                // Sử dụng ObjectMapper để phân tích chuỗi JSON
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(jsonText);
                // Lấy giá trị member_count từ JSON
                if (jsonNode.has("error")) {
                    // JsonNode errorNodeCode = jsonNode.get("error");
                    // String errorCode = errorNodeCode.get("codcode").asText();
                    JsonNode errorNode = jsonNode.get("error");
                    String errorMessage = errorNode.get("message").asText();
                    // System.out.println(errorCode);
                    // if (errorCode == "368") {
                    // System.out.println("so fast");
                    // throw new Exception(errorMessage);
                    // }

                    if (errorMessage.contains("does not exist")) {
                        memberCount = "Not Exist";
                    }
                    System.out.println(uidUser + ":  " + errorMessage);
                    // continue;
                    // throw new Exception(uidUser + ": " + errorMessage);

                } else {

                    int memberCountInt = jsonNode.get("member_count").asInt();
                    memberCount = memberCountInt + "";
                    if (memberCountInt >= ContainsVariable.memberCountInGroups) {
                        HttpGet httpGet2 = new HttpGet(urlAdmin);
                        Header cookieHeader2 = new BasicHeader("Cookie", this.getCookie());
                        httpGet2.setHeader(cookieHeader2);
                        httpGet2.setHeader("Referer", "https://mbasic.facebook.com/");
                        httpGet2.setHeader("Accept",
                                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
                        httpGet2.setHeader("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
                        httpGet2.setHeader("Dpr", "1");
                        httpGet2.setHeader("Sec-Ch-Prefers-Color-", "light");

                        httpGet2.setHeader("Sec-Ch-Ua",
                                "Chromium;v=116, \"Not)A;Brand\";v=24, \"Google Chrome\";v=116");
                        httpGet2.addHeader("Sec-Ch-Ua-Full-Version-List",
                                "\"Chromium\";v=\"116.0.5845.111\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.111\"");

                        httpGet2.setHeader("Sec-Ch-Ua-Mobile", "?0");
                        httpGet2.setHeader("Sec-Ch-Ua-Model", "");
                        httpGet2.setHeader("Sec-Ch-Ua-Platform", "Windows");
                        httpGet2.setHeader("Sec-Ch-Ua-Platform-Version", "10.0.0");
                        httpGet2.setHeader("Sec-Fetch-Dest", "document");
                        httpGet2.setHeader("Sec-Fetch-Mode", "navigate");
                        httpGet2.setHeader("Sec-Fetch-Site", "none");
                        httpGet2.setHeader("Sec-Fetch-User", "?1");
                        httpGet2.setHeader("Upgrade-Insecure-Requests", "1");
                        httpGet.addHeader("User-Agent", userAgent);

                        randomSleep(ContainsVariable.minDelayScanInfor, ContainsVariable.maxDelayScamInfor);
                        HttpResponse response2 = httpClient.execute(httpGet2);

                        String htmlContent2 = EntityUtils.toString(response2.getEntity(), "UTF-8");
                        Document document2 = Jsoup.parse(htmlContent2);
                        Element body2 = document2.body();
                        String jsonText2 = body2.text();
                        JSONObject jsonObject = new JSONObject(jsonText2);

                        objectMapper = new ObjectMapper();
                        jsonNode = objectMapper.readTree(jsonText2);
                        // Lấy giá trị member_count từ JSON
                        if (jsonNode.has("error")) {
                            JsonNode errorNode = jsonNode.get("error");
                            String errorMessage = errorNode.get("message").asText();
                            if (errorMessage.contains("does not exist")) {
                                memberCount = "Not Exist";
                            }
                            // throw new Exception(errorMessage);
                            System.out.println("Check admins loi " + errorMessage);
                            admins = "undefinded";

                            // continue;
                        } else {

                            JSONArray dataArray = jsonObject.getJSONArray("data");

                            int adminsCount = dataArray.length();
                            admins = adminsCount + "";
                        }
                    }

                }
                line += "|" + "members: " + memberCount + "|" + "admins: " + admins;
                System.out.println(line);

                dataToWrite.add(line);

            }

            // writer = new BufferedWriter(new FileWriter(this.getPathFileUID(), true));

            // writer.close();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(this.getPathFileUID(), true))) {

                for (String line : dataToWrite) {
                    writer.write(line);
                    writer.newLine();
                }
            }

        } catch (Exception e) {
            e.getMessage();
        } finally {

        }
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

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay;
        Thread.sleep(delay);
    }

    public static void writeToFile(String filePath, String content) {
        synchronized (fileWriteLock) {
            try (FileWriter fileWriter = new FileWriter(filePath, true)) {
                fileWriter.write(content);
                fileWriter.write(System.lineSeparator()); // Xuống dòng để ghi dữ liệu mới trên dòng mới
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
