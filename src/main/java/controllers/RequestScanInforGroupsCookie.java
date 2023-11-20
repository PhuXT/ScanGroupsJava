package controllers;

import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import controllers.Cons.untils.until;

import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.apache.http.HttpResponse;
// import org.apache.http.StatusLine;

public class RequestScanInforGroupsCookie implements Runnable {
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

    public RequestScanInforGroupsCookie(String cookie, String listUID, String proxy) {
        this.cookie = cookie;
        this.dataUID = listUID;
        this.proxy = proxy;

    }

    public static void main(String[] args) throws IOException {
        System.out.println("bat dau chay");
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookieScanInfoGroups.txt";
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDScanInforGroups.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        String fileToken = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Tokens.txt";

        System.out.println("bat dau chay 1");

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanInforGroups);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> tokens = FileIO.ConverFileToList(fileToken);
        System.out.println("bat dau chay2");

        int flagCookieToken = 0;
        int flagProxy = 0;

        System.out.println(ContainsVariable.count_UIDCheck);
        ArrayList<String> dataUIDSplit = splitUID(ContainsVariable.count_UIDCheck, fileUID);
        System.out.println(dataUIDSplit.size());
        for (int i = 0; i < dataUIDSplit.size(); i++) {
            if (flagCookieToken == (cookies.size() - 1)) {
                flagCookieToken = 0;
            }
            if (flagProxy == (proxies.size() - 1)) {
                flagProxy = 0;
            }
            Runnable worker = new RequestScanInforGroupsCookie(cookies.get(flagCookieToken),
                    dataUIDSplit.get(i), proxies.get(flagProxy));
            executor.execute(worker);
            flagCookieToken++;
            flagProxy++;
        }

        executor.shutdown();
        while (!executor.isTerminated()) {
        }
        System.out.println("Scan Done");

    }

    @Override
    public void run() {
        System.out.println("vào d");
        String cookieUser = null;
        String userAgent = "";
        String uidUser = "";
        // String nameGroups = "";
        String[] dataUID = this.dataUID.split("\\|");
        Random random = new Random();
        String threadName = Thread.currentThread().getName();
        int flag = random.nextInt(100) + 120;

        System.out.println(threadName + "running.....");
        try {
            Map<String, String> mapInfosAccount = until.getCookie(this.cookie);
            uidUser = mapInfosAccount.get("UID");
            cookieUser = mapInfosAccount.get("cookie");
            userAgent = mapInfosAccount.get("userAgent");
        } catch (IOException e) {
            e.printStackTrace();
        }
        HttpClient httpClient = null;
        httpClient = until.configHTTPClient(httpClient, proxy);

        Map<String, String> mapInforDTSG;
        String jazoest = "";
        String fb_dtsg = "";
        try {
            until.randomSleep(100, 10000);
            mapInforDTSG = until.getFBDTSG(httpClient, cookieUser, userAgent);
            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");
        } catch (Exception e) {
            System.out.println(uidUser + "| " + e.getMessage());
            return;

        }

        int flagSleep = 0;
        String inforGroup = "";
        ArrayList<String> listInfoGr = new ArrayList<>();
        for (String uidGroup : dataUID) {
            inforGroup = "";
            flagSleep++;
            try {
                until.randomSleep(ContainsVariable.minDelayScanInfor,
                        ContainsVariable.maxDelayScamInfor);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            Map<String, String> mapInforGroup = new HashMap<>();
            try {
                mapInforGroup = until.scanInforGroup(httpClient, cookieUser, userAgent, uidGroup,
                        uidUser, fb_dtsg, jazoest);
                String memberCount = mapInforGroup.get("MEMBER_COUNT");
                String adminCount = mapInforGroup.get("ADMIN_COUNT");
                String hasBecomeAdmin = mapInforGroup.get("BECOME_ADMIN");
                System.out.println(memberCount + "|" + adminCount + "|" + hasBecomeAdmin);
                if (memberCount != "" || adminCount != "" | memberCount != null | adminCount != null) {
                    inforGroup = uidGroup + "|members: " + memberCount + "|admins: " + adminCount + "|hasAdmin: "
                            + hasBecomeAdmin;
                }

            } catch (Exception e) {
                System.out.println(uidUser + e.getMessage());
                e.printStackTrace();
            }
            if (inforGroup != "") {
                listInfoGr.add(inforGroup);
            }
            // int flag = random.nextInt(100) + 120;
            if (flagSleep >= flag) {
                synchronized (fileWriteLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups.txt", true),
                                    StandardCharsets.UTF_8))) {
                        for (String infosGr : listInfoGr) {
                            writer.println(infosGr);
                            writer.flush();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                try {
                    System.out.println(uidUser + "is in sleep mode...");
                    until.randomSleep(20000, 50000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println(uidUser + "|" + listInfoGr.size());
                flagSleep = 0;
                listInfoGr.clear();
                flag = random.nextInt(100) + 120;
            }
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

    public static ArrayList<String> splitUID2(int lineSplit, String path) throws IOException {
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

    public static String getInforGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookieUser,
            String token,
            String userAgent) {

        String inforGroup = uidGroup;
        String memberCount = "";
        String adminCount = "undefined";
        String urlName = "https://graph.facebook.com/v17.0/GroupsID?fields=member_count&access_token=AccessToken";
        String urlAdmin = "https://graph.facebook.com/v17.0/GroupsID/admins?access_token=AccessToken";
        urlName = urlName.replace("GroupsID", uidGroup);
        urlName = urlName.replace("AccessToken", token);
        urlAdmin = urlAdmin.replace("GroupsID", uidGroup);
        urlAdmin = urlAdmin.replace("AccessToken", token);
        HttpGet httpGet = new HttpGet(urlName);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("Referer", "https://facebook.com/");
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

        try {
            HttpResponse response = httpClient.execute(httpGet);
            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            System.out.println(htmlContent);
            Document document = Jsoup.parse(htmlContent);
            Element body = document.body();
            String jsonText = body.text();
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(jsonText);
            if (jsonNode.has("error")) {
                JsonNode errorNode = jsonNode.get("error");
                String errorMessage = errorNode.get("message").asText();

                if (errorMessage.contains("going too fast") || errorMessage.contains("nhanh")) {
                    throw new Exception(uidUser + " going too fast");
                }
                if (errorMessage.contains("Invalid request")) {
                    throw new Exception(uidUser + " Invalid request");
                }
                if (errorMessage.contains("does not exist")) {
                    memberCount = "Not Exist";
                } else {
                    // Xử lí chưa hết lỗi ở đây
                    System.out.println(uidUser + ":  " + errorMessage);
                    return "";
                }

            } else {
                System.out.println(htmlContent);

                int memberCountInt = jsonNode.get("member_count").asInt();
                memberCount = memberCountInt + "";
                if (memberCountInt >= ContainsVariable.memberCountInGroups) {
                    HttpGet httpGet2 = new HttpGet(urlAdmin);
                    cookieHeader = new BasicHeader("Cookie", cookieUser);
                    httpGet2.setHeader(cookieHeader);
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
                    if (jsonNode.has("error")) {
                        JsonNode errorNode = jsonNode.get("error");
                        String errorMessage = errorNode.get("message").asText();
                        System.out.println("Check admins loi " + errorMessage);
                        adminCount = "checkpoint";
                    } else {
                        JSONArray dataArray = jsonObject.getJSONArray("data");
                        int adminsCount = dataArray.length();
                        adminCount = adminsCount + "";
                    }
                }

            }
        } catch (InterruptedException e) {
            e.getMessage();
        } catch (ClientProtocolException e) {
            e.getMessage();

        } catch (IOException e) {
            e.getMessage();

        } catch (Exception e) {
            e.getMessage();

        }
        if (memberCount != "") {
            inforGroup += "|members: " + memberCount + "|admins: " + adminCount;
            return inforGroup;
        }
        return "";
    }

}