package controllers;

import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.apache.http.StatusLine;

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

public class ScanInforGroupUseRequest implements Runnable {
    private String cookie;
    private String proxy;
    private String token;
    private ArrayList<String> dataUID;
    private String pathFileUID = "./InforGroups.txt";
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

    public ArrayList<String> getDataUID() {
        return this.dataUID;
    }

    public void setDataUID(ArrayList<String> dataUID) {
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

    public ScanInforGroupUseRequest(String cookie, String token, ArrayList<String> listUID, String proxy) {
        this.cookie = cookie;
        this.token = token;
        this.dataUID = listUID;
        this.proxy = proxy;

    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "./CookieScanInfoGroups.txt";
        String fileUID = "./DataUIDScanInforGroups.txt";
        String fileProxies = "./Proxies.txt";
        String fileToken = "./Tokens.txt";

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanInforGroups);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> tokens = FileIO.ConverFileToList(fileToken);
        int flagCookieToken = 0;
        int flagProxy = 0;

        ArrayList<ArrayList<String>> dataUIDSplit = splitUID(cookies.size(), fileUID);
        System.out.println(dataUIDSplit.size());
        for (int i = 0; i < cookies.size(); i++) {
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

        executor.shutdown();
        while (!executor.isTerminated()) {
        }
        System.out.println("Scan Done");

    }

    @Override
    public void run() {
        String cookieUser = null;
        String userAgent = "";
        String uidUser = "";
        Random random = new Random();
        String threadName = Thread.currentThread().getName();
        int flag = random.nextInt(100) + 150;

        System.out.println(threadName + " start scanning " + this.dataUID.size());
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

        int flagSleep = 0;
        String inforGroup;
        ArrayList<String> listInfoGr = new ArrayList<>();
        for (String uidGroup : this.dataUID) {
            flagSleep++;
            inforGroup = "";
            try {
                until.randomSleep(ContainsVariable.minDelayScanInfor, ContainsVariable.maxDelayScamInfor);
                inforGroup = getInforGroupVer02(httpClient, uidGroup, uidUser, cookieUser, this.token, userAgent);

            } catch (Exception e) {
                e.printStackTrace();
            }

            if (inforGroup.equals("368") || inforGroup.equals("1") || inforGroup.equals("190")
                    || inforGroup.equals("104") || inforGroup.equals("100")) {
                if (inforGroup.equals("100")) {
                    System.out.println(uidUser + " token khong du quyen");
                }
                System.out.println(inforGroup);
                break;
            }
            if (inforGroup.contains("Loi chua xu li")) {
                continue;
            }

            if (inforGroup != "") {
                // System.out.println(inforGroup);
                synchronized (fileWriteLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "./InforGroups.txt", true),
                                    StandardCharsets.UTF_8))) {

                        writer.println(inforGroup);
                        writer.flush();

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                listInfoGr.add(inforGroup);
            }
            // int flag = random.nextInt(100) + 120;
            // if (flagSleep >= flag) {
            // synchronized (fileWriteLock) {
            // try (PrintWriter writer = new PrintWriter(
            // new OutputStreamWriter(
            // new FileOutputStream(
            // "./InforGroups.txt", true),
            // StandardCharsets.UTF_8))) {
            // for (String infosGr : listInfoGr) {
            // writer.println(infosGr);
            // writer.flush();
            // }
            // } catch (IOException e) {
            // e.printStackTrace();
            // }
            // }

            // try {
            // System.out.println(threadName + "| " + uidUser + " is in sleep mode...");
            // until.randomSleep(10000, 40000);
            // } catch (InterruptedException e) {
            // e.printStackTrace();
            // }
            // System.out.println(threadName + "| " + uidUser + "|" + listInfoGr.size());
            // flagSleep = 0;
            // listInfoGr.clear();
            // flag = random.nextInt(100) + 120;
            // }
        }

    }

    public static ArrayList<ArrayList<String>> splitUID(int countCookies, String path) throws IOException {

        BufferedReader reader = new BufferedReader(new FileReader(path));
        int lineOfFile = (int) reader.lines().count();
        System.out.println(lineOfFile);
        countCookies = (int) Math.ceil(lineOfFile / countCookies);
        System.out.println(countCookies);
        String line;
        reader.close();
        reader = new BufferedReader(new FileReader(path));

        ArrayList<String> listCurrentPartUID = new ArrayList<>();
        ArrayList<ArrayList<String>> partsUID = new ArrayList<>();
        int lineCount = 0;
        while (true) {
            line = reader.readLine();
            if (line == null) {
                partsUID.add(new ArrayList<>(listCurrentPartUID));
                break;
            }
            listCurrentPartUID.add(line);
            lineCount++;
            if (lineCount == countCookies) {
                partsUID.add(new ArrayList<>(listCurrentPartUID));

                listCurrentPartUID = new ArrayList<>();

                lineCount = 0;
            }

        }
        reader.close();
        return partsUID;
    }

    public static String getRandomUserAgent() throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(
                "./src\\main\\java\\controllers\\Cons\\UserAgent.txt"));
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

    // Get Info Groups
    public static String getInforGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookieUser,
            String token,
            String userAgent) {

        String inforGroup = "";
        String urlName = "https://graph.facebook.com/v17.0/GroupsID?fields=member_count&access_token=AccessToken";
        String urlAdmin = "https://graph.facebook.com/v17.0/GroupsID/admins?access_token=AccessToken";
        String encodedString = "";
        try {
            encodedString = URLEncoder.encode(uidGroup, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.err.println("UTF-8 encoding is not supported.");
        }
        urlName = urlName.replace("GroupsID", encodedString);
        urlName = urlName.replace("AccessToken", token);
        urlAdmin = urlAdmin.replace("GroupsID", encodedString);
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

        httpGet.setHeader("Sec-Ch-Ua", "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
        httpGet.addHeader("Sec-Ch-Ua-Full-Version-List", "");

        httpGet.setHeader("Sec-Ch-Ua-Mobile", "?0");
        httpGet.setHeader("Sec-Ch-Ua-Model", "");
        httpGet.setHeader("Sec-Ch-Ua-Platform", "\"Windows\"");
        httpGet.setHeader("Sec-Ch-Ua-Platform-Version", "\"\"");
        httpGet.setHeader("Sec-Fetch-Dest", "document");
        httpGet.setHeader("Sec-Fetch-Mode", "navigate");
        httpGet.setHeader("Sec-Fetch-Site", "none");
        httpGet.setHeader("Sec-Fetch-User", "?1");
        httpGet.setHeader("Upgrade-Insecure-Requests", "1");
        httpGet.addHeader("User-Agent", userAgent);

        try {
            HttpResponse response = httpClient.execute(httpGet);
            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            Document document = Jsoup.parse(htmlContent);
            Element body = document.body();
            String jsonText = body.text();
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(jsonText);
            if (jsonNode.has("error")) {
                JsonNode errorNode = jsonNode.get("error");
                String errorMessage = errorNode.get("message").asText();
                String errorCode = errorNode.get("code").asText();

                if (errorMessage.contains("going too fast") || errorMessage.contains("nhanh")
                        || errorCode.equals("368")) {
                    return errorCode;
                }
                if (errorMessage.contains("Invalid request") || errorCode.equals("1")) {
                    System.out.println(uidUser + "invald");
                    return errorCode;

                }
                if (errorCode.equals("104")) {
                    return errorCode;

                }
                if (errorMessage.contains("till you log in") || errorCode.equals("190")) {
                    return errorCode;

                }
                if (errorMessage.contains("does not exist")) {
                    inforGroup = uidGroup + "|members: Not Exist";
                    return inforGroup;
                } else {
                    // Xử lí chưa hết lỗi ở đây
                    return uidGroup + errorMessage + "Loi chua xu li" + errorCode;
                }

            } else {
                int memberCount = jsonNode.get("member_count").asInt();
                if (memberCount >= ContainsVariable.memberCountInGroups) {
                    httpGet = new HttpGet(urlAdmin);
                    cookieHeader = new BasicHeader("Cookie", cookieUser);
                    httpGet.setHeader(cookieHeader);
                    httpGet.setHeader("Referer", "https://facebook.com/");
                    httpGet.setHeader("Accept",
                            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
                    httpGet.setHeader("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
                    httpGet.setHeader("Dpr", "1");
                    httpGet.setHeader("Sec-Ch-Prefers-Color-", "light");

                    httpGet.setHeader("Sec-Ch-Ua",
                            "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
                    httpGet.addHeader("Sec-Ch-Ua-Full-Version-List", "");
                    httpGet.setHeader("Sec-Ch-Ua-Mobile", "?0");
                    httpGet.setHeader("Sec-Ch-Ua-Model", "");
                    httpGet.setHeader("Sec-Ch-Ua-Platform", "\"Windows\"");
                    httpGet.setHeader("Sec-Ch-Ua-Platform-Version", "\"\"");
                    httpGet.setHeader("Sec-Fetch-Dest", "document");
                    httpGet.setHeader("Sec-Fetch-Mode", "navigate");
                    httpGet.setHeader("Sec-Fetch-Site", "none");
                    httpGet.setHeader("Sec-Fetch-User", "?1");
                    httpGet.setHeader("Upgrade-Insecure-Requests", "1");
                    httpGet.addHeader("User-Agent", userAgent);

                    randomSleep(ContainsVariable.minDelayScanInfor, ContainsVariable.maxDelayScamInfor);
                    response = httpClient.execute(httpGet);

                    htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
                    document = Jsoup.parse(htmlContent);
                    body = document.body();
                    jsonText = body.text();
                    JSONObject jsonObject = new JSONObject(jsonText);

                    objectMapper = new ObjectMapper();
                    jsonNode = objectMapper.readTree(jsonText);
                    if (jsonNode.has("error")) {
                        JsonNode errorNode = jsonNode.get("error");
                        String errorMessage = errorNode.get("message").asText();
                        String errorCode = errorNode.get("code").asText();

                        if (errorCode.equals("368")) {
                            return errorCode;
                        }
                        if (errorMessage.contains("Invalid request") || errorCode.equals("1")) {
                            return errorCode;

                        }
                        if (errorMessage.contains("does not exist")) {
                            return uidGroup + "|members: " + memberCount + "|Admins: " + errorMessage + " " + errorCode;

                        } else {
                            return uidGroup + "|members: " + memberCount + "|Admins: " + errorMessage + " " + errorCode;
                        }
                    } else {
                        JSONArray dataArray = jsonObject.getJSONArray("data");
                        int adminsCount = dataArray.length();
                        return uidGroup + "|members: " + memberCount + "|Admins: " + adminsCount;
                    }
                } else {
                    return uidGroup + "|members: " + memberCount + "|Admins: undefined";

                }

            }
        } catch (Exception e) {
            System.out.println(uidGroup + "Scan Infor ERROR");
            e.getMessage();
        }
        return "";
    }

    public static String getInforGroupVer02(HttpClient httpClient, String uidGroup, String uidUser, String cookieUser,
            String token,
            String userAgent) {

        String inforGroup = "";
        String urlName = "https://graph.facebook.com/v17.0/GroupsID?fields=name,member_count,admins&access_token=AccessToken";
        String urlAdmin = "https://graph.facebook.com/v17.0/GroupsID/admins?access_token=AccessToken";
        String encodedString = "";
        try {
            encodedString = URLEncoder.encode(uidGroup, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.err.println("UTF-8 encoding is not supported.");
        }
        urlName = urlName.replace("GroupsID", uidGroup);
        urlName = urlName.replace("AccessToken", token);
        urlAdmin = urlAdmin.replace("GroupsID", uidGroup.trim());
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

        httpGet.setHeader("Sec-Ch-Ua", "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
        httpGet.addHeader("Sec-Ch-Ua-Full-Version-List", "");

        httpGet.setHeader("Sec-Ch-Ua-Mobile", "?0");
        httpGet.setHeader("Sec-Ch-Ua-Model", "");
        httpGet.setHeader("Sec-Ch-Ua-Platform", "\"Windows\"");
        httpGet.setHeader("Sec-Ch-Ua-Platform-Version", "\"\"");
        httpGet.setHeader("Sec-Fetch-Dest", "document");
        httpGet.setHeader("Sec-Fetch-Mode", "navigate");
        httpGet.setHeader("Sec-Fetch-Site", "none");
        httpGet.setHeader("Sec-Fetch-User", "?1");
        httpGet.setHeader("Upgrade-Insecure-Requests", "1");
        httpGet.addHeader("User-Agent", userAgent);

        try {
            HttpResponse response = httpClient.execute(httpGet);
            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            Document document = Jsoup.parse(htmlContent);
            Element body = document.body();
            String jsonText = body.text();
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(jsonText);
            if (jsonNode.has("error")) {
                JsonNode errorNode = jsonNode.get("error");
                String errorMessage = errorNode.get("message").asText();
                String errorCode = errorNode.get("code").asText();

                if (errorMessage.contains("going too fast") || errorMessage.contains("nhanh")
                        || errorCode.equals("368")) {
                    return errorCode;
                }
                if (errorMessage.contains("Invalid request") || errorCode.equals("1")) {
                    System.out.println(uidUser + "invald");
                    return errorCode;

                }
                if (errorCode.equals("104")) {
                    return errorCode;

                }
                if (errorMessage.contains("till you log in") || errorCode.equals("190")) {
                    return errorCode;

                }
                // if (errorMessage.contains("accessing nonexisting") ||
                // errorCode.equals("100")) {
                // return errorCode;

                // }
                if (errorMessage.contains("does not exist")) {
                    inforGroup = uidGroup + "|members: Not Exist";
                    return inforGroup;
                } else {
                    // Xử lí chưa hết lỗi ở đây
                    System.out.println("_______________");
                    System.out.println(htmlContent
                            + " |||" + urlName);
                    System.out.println("_______________");

                    return uidGroup + errorMessage + "Loi chua xu li" + errorCode;
                }

            }
            //
            JSONObject objectInforGroups = new JSONObject(htmlContent);
            int memberCount = (int) objectInforGroups.get("member_count");
            String name = objectInforGroups.getString("name");
            name = name.replace("|", " ");
            name = name.replace("\\|", " ");

            int adminCount;
            try {
                JSONArray listAdmin = objectInforGroups.getJSONObject("admins").getJSONArray("data");
                adminCount = listAdmin.length();
                // 1776290515946234|members: 3039|Admins: undefined

                return uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: " + adminCount;

            } catch (Exception e) {
                adminCount = 0;
                return uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: "
                        + adminCount;
                // return "";
            }

        } catch (Exception e) {
            System.out.println(uidGroup + "Scan Infor ERROR");
            e.getMessage();
        }
        return "";
    }

}