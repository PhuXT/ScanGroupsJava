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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import controllers.Cons.Interface.StatusScanInfosCookie;
import controllers.Cons.untils.until;

import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.apache.http.HttpResponse;
// import org.apache.http.StatusLine;
import org.apache.http.StatusLine;

public class RequestScanInforGroupsCookie implements Runnable {
    private String cookie;
    private String proxy;
    private String token;
    private ArrayList<String> dataUID;
    private String pathFileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups2.txt";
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

    public RequestScanInforGroupsCookie(String cookie, ArrayList<String> listUID, String proxy) {
        this.cookie = cookie;
        this.dataUID = listUID;
        this.proxy = proxy;

    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookieScanInfoGroups2.txt";
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDScanInforGroups2.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        String fileToken = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Tokens.txt";

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanInforGroups);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> tokens = FileIO.ConverFileToList(fileToken);

        int flagCookieToken = 0;
        int flagProxy = 0;

        ArrayList<ArrayList<String>> dataUIDSplit = splitUID(cookies.size(), fileUID);
        for (int i = 0; i < cookies.size(); i++) {
            Runnable worker = new RequestScanInforGroupsCookie(cookies.get(i),
                    dataUIDSplit.get(i), proxies.get(0));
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
        // String nameGroups = "";
        Random random = new Random();
        String threadName = Thread.currentThread().getName();
        int flag = random.nextInt(10) + 10;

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
        int flagCheckCookie = 0;
        String inforGroup = "";
        ArrayList<String> listInfoGr = new ArrayList<>();
        Boolean flagGetInforGroupsMethodGetFB = true;
        Boolean flagGetInforGroupsMethodGetFB2 = false;

        for (String uidGroup : dataUID) {
            try {
                inforGroup = this.scanInforGroupGraphpAPI(httpClient, cookieUser, userAgent, uidGroup, uidUser, fb_dtsg,
                        jazoest);
                if (inforGroup.equals(StatusScanInfosCookie.MessageBlockCookie)) {
                    System.out.println(uidGroup + " Block Cookie");
                    break;

                }
                System.out.println(inforGroup);
                listInfoGr.add(inforGroup);
            } catch (Exception e) {
                e.printStackTrace();
            }

            flagSleep++;
            if (flagSleep >= flag) {
                synchronized (fileWriteLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\InforGroups2.txt", true),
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
                    until.randomSleep(2000, 5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println(uidUser + "|" + listInfoGr.size());
                flagSleep = 0;
                listInfoGr.clear();
                flag = random.nextInt(10) + 12;
            }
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

    // -----
    public String getInforGroupsMethodGetFB(HttpClient httpClient, String uidGroup, String uidUser, String cookieUser,
            String userAgent) throws ClientProtocolException, IOException {
        String inforGroup = uidGroup;
        String memberCount = "";
        String adminCount = "";
        String urlGetInfos = "https://www.facebook.com/groups/GroupsID/admins";
        urlGetInfos = urlGetInfos.replace("GroupsID", uidGroup);
        HttpGet httpGet = new HttpGet(urlGetInfos);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
        httpGet.setHeader(cookieHeader);
        httpGet.addHeader("authority", "www.facebook.com");
        httpGet.addHeader("accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        httpGet.addHeader("accept-language", "en-US,en;q=0.9");
        httpGet.addHeader("cache-control", "max-age=0");
        httpGet.addHeader("sec-ch-prefers-color-scheme", "light");
        httpGet.setHeader("Sec-Ch-Ua", "Chromium;v=116, \"Not)A;Brand\";v=24, \"Google Chrome\";v=116");
        httpGet.addHeader("sec-ch-ua-full-version-list", "");
        httpGet.addHeader("sec-ch-ua-mobile", "?0");
        httpGet.addHeader("sec-ch-ua-model", "\"\"");
        httpGet.addHeader("sec-ch-ua-platform", "\"Windows\"");
        httpGet.addHeader("sec-ch-ua-platform-version", "\"\"");
        httpGet.addHeader("sec-fetch-dest", "document");
        httpGet.addHeader("sec-fetch-mode", "navigate");
        httpGet.addHeader("sec-fetch-site", "none");
        httpGet.addHeader("sec-fetch-user", "?1");
        httpGet.addHeader("upgrade-insecure-requests", "1");
        httpGet.addHeader("user-agent", userAgent);
        httpGet.addHeader("viewport-width", "982");
        httpGet.setHeader("Dpr", "1");
        HttpResponse response = httpClient.execute(httpGet);
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");

        if (statusCode == 200) {
            // Case: Private Groups

            if (htmlContent.contains("facepile_admin_profiles")) {
                String name = htmlContent.substring(htmlContent.indexOf("<title>") + 7,
                        htmlContent.indexOf("</title>"));

                String memberCountText = htmlContent.substring(htmlContent.indexOf("group_total_members_info_text"),
                        htmlContent.indexOf("group_new_members_info_text"));
                memberCount = convertMemberCountStringToInterget(memberCountText) + "";

                String adminCountText = htmlContent.substring(htmlContent.indexOf("facepile_admin_profiles"),
                        htmlContent.indexOf("facepile_moderator_profiles"));
                adminCount = convertMemberCountStringToInterget(adminCountText) + "";

                return uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: " + adminCount;
            }
            // case public groups
            if (htmlContent.contains("group_member_profiles")) {
                String name = htmlContent.substring(htmlContent.indexOf("<title>") + 7,
                        htmlContent.indexOf("</title>"));

                String memberCountText = htmlContent.substring(htmlContent.indexOf("group_member_profiles"),
                        htmlContent.indexOf(",\"privacy_notice\":"));
                memberCount = convertMemberCountStringToInterget(memberCountText) + "";

                String adminCountText = htmlContent.substring(htmlContent.indexOf("\"admin_and_moderator_profiles\":"),
                        htmlContent.indexOf(",\"if_viewer_can_claim_adminship"));
                adminCount = convertMemberCountStringToInterget(adminCountText) + "";
                System.out.println(uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: " + adminCount);
                return uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: " + adminCount;
            }
            // case uid no exist
            if (htmlContent.contains("hiện không xem được nội dung này")) {
                return uidGroup + "|name: Not Exist" + "|members: " + memberCount + "|Admins: " + adminCount;
            }
            if (htmlContent.contains("tạm thời")) {
                return null;
            }

        }
        return null;
    }

    public String getInforGroupsMethodGetFB2(HttpClient httpClient, String uidGroup, String uidUser, String cookieUser,
            String userAgent) throws ClientProtocolException, IOException {
        String inforGroup = uidGroup;
        String memberCount = "";
        String adminCount = "";
        String urlGetInfos = "https://www.facebook.com/groups/GroupsID/members";
        urlGetInfos = urlGetInfos.replace("GroupsID", uidGroup);
        HttpGet httpGet = new HttpGet(urlGetInfos);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
        httpGet.setHeader(cookieHeader);
        httpGet.addHeader("authority", "www.facebook.com");
        httpGet.addHeader("accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        httpGet.addHeader("accept-language", "en-US,en;q=0.9");
        httpGet.addHeader("cache-control", "max-age=0");
        httpGet.addHeader("sec-ch-prefers-color-scheme", "light");
        httpGet.setHeader("Sec-Ch-Ua", "Chromium;v=116, \"Not)A;Brand\";v=24, \"Google Chrome\";v=116");
        httpGet.addHeader("sec-ch-ua-full-version-list", "");
        httpGet.addHeader("sec-ch-ua-mobile", "?0");
        httpGet.addHeader("sec-ch-ua-model", "\"\"");
        httpGet.addHeader("sec-ch-ua-platform", "\"Windows\"");
        httpGet.addHeader("sec-ch-ua-platform-version", "\"\"");
        httpGet.addHeader("sec-fetch-dest", "document");
        httpGet.addHeader("sec-fetch-mode", "navigate");
        httpGet.addHeader("sec-fetch-site", "none");
        httpGet.addHeader("sec-fetch-user", "?1");
        httpGet.addHeader("upgrade-insecure-requests", "1");
        httpGet.addHeader("user-agent", userAgent);
        httpGet.addHeader("viewport-width", "982");
        httpGet.setHeader("Dpr", "1");
        HttpResponse response = httpClient.execute(httpGet);
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");

        if (statusCode == 200) {
            // Case: Private Groups
            String name = htmlContent.substring(htmlContent.indexOf("<title>") + 7, htmlContent.indexOf("</title>"));

            if (htmlContent.contains("facepile_admin_profiles")) {
                String memberCountText = htmlContent.substring(htmlContent.indexOf("group_total_members_info_text"),
                        htmlContent.indexOf("group_new_members_info_text"));
                memberCount = convertMemberCountStringToInterget(memberCountText) + "";

                String adminCountText = htmlContent.substring(htmlContent.indexOf("facepile_admin_profiles"),
                        htmlContent.indexOf("facepile_moderator_profiles"));
                adminCount = convertMemberCountStringToInterget(adminCountText) + "";

                return uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: " + adminCount;
            }
            // case public groups
            if (htmlContent.contains("group_member_profiles")) {
                String memberCountText = htmlContent.substring(htmlContent.indexOf("group_member_profiles"),
                        htmlContent.indexOf(",\"privacy_notice\":"));
                memberCount = convertMemberCountStringToInterget(memberCountText) + "";

                String adminCountText = htmlContent.substring(htmlContent.indexOf("\"admin_and_moderator_profiles\":"),
                        htmlContent.indexOf(",\"if_viewer_can_claim_adminship"));
                adminCount = convertMemberCountStringToInterget(adminCountText) + "";
                System.out.println(uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: " + adminCount);
                return uidGroup + "|name: " + name + "|members: " + memberCount + "|Admins: " + adminCount;
            }
            // case uid no exist
            if (htmlContent.contains("hiện không xem được nội dung này")) {
                return uidGroup + "|name: Not Exist" + "|members: " + memberCount + "|Admins: " + adminCount;
            }
            if (htmlContent.contains("tạm thời")) {
                return null;
            }

        }
        return null;
    }

    public String getInforGroupsMethoPostGraphFB(HttpClient httpClient, String uidGroup, String uidUser,
            String cookieUser,
            String token,
            String userAgent) {

        return "";
    }

    public String getInforGroupsMethodGetMFB(HttpClient httpClient, String uidGroup, String uidUser, String cookieUser,
            String token,
            String userAgent) {

        return "";
    }

    public static int convertMemberCountStringToInterget(String memberCountString) {

        int memberCount = -1;
        memberCountString = memberCountString.replace(".", "");
        memberCountString = memberCountString.replace(",", "");

        String patternString = "\\b\\d+(\\.\\d+)?\\b";
        Pattern pattern = Pattern.compile(patternString);
        Matcher matcher = pattern.matcher(memberCountString);

        while (matcher.find()) {
            String soStr = matcher.group();
            soStr = soStr.replace(",", "");
            soStr = soStr.replace(".", "");

            try {
                memberCount = Integer.parseInt(soStr);
                return memberCount;
            } catch (NumberFormatException e) {
                System.out.println("Không thể chuyển đổi số từ chuỗi thành dạng số.");
                e.printStackTrace();
            }
        }
        return memberCount;

    }

    public String scanInforGroupGraphpAPI(HttpClient httpClient, String cookieUser,
            String userAgent,
            String uidGroup,
            String uidUser, String fb_dtsg, String jazoest) throws Exception {
        Map<String, String> mapInforGr = new HashMap<>();

        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        urlReferRer = urlReferRer.replace("UID", uidGroup);
        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("authority", "www.facebook.com");
        httpPost.setHeader("accept", "*/*");
        httpPost.setHeader("accept-language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.setHeader("cookie", cookieUser);
        httpPost.setHeader("dpr", "1");
        httpPost.setHeader("origin", "https://www.facebook.com");
        httpPost.setHeader("referer", "https://www.facebook.com/groups/163895290866874");
        httpPost.setHeader("sec-ch-prefers-color-scheme", "light");
        httpPost.setHeader("sec-ch-ua",
                "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
        httpPost.setHeader("sec-ch-ua-full-version-list", "");
        httpPost.setHeader("sec-ch-ua-mobile", "?0");
        httpPost.setHeader("sec-ch-ua-model", "\"\"");
        httpPost.setHeader("sec-ch-ua-platform", "\"Windows\"");
        httpPost.setHeader("sec-ch-ua-platform-version", "\"\"");
        httpPost.setHeader("sec-fetch-dest", "empty");
        httpPost.setHeader("sec-fetch-mode", "cors");
        httpPost.setHeader("sec-fetch-site", "same-origin");
        httpPost.setHeader("user-agent", userAgent);
        httpPost.setHeader("viewport-width", "564");
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometMembersRootQuery");
        httpPost.setHeader("x-fb-lsd", "HwptCMXRix5ORUTbS-yaZe");

        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=u&__hs=19655.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1009462037&__s=n349o2:uuwcon:j0iakv&__hsi=7293760141166830987&__dyn=7AzHK4HzE4e5Q1ryaxG4VuC2-m1xDwAxu13wFwhUngS3q5UObwNwnof8boG0x8bo6u3y4o2vyE3Qwb-q7oc81t8gxO2OU7m2210wEwgolzUO0-E4a3a4oaEnxO0Bo7O2l2Utwwwi831wiE567Udo5qfK0zEkxe2GewyDwkUtxGm2SUbElxm3y3aexfxmu3W3y261eBx_y88E3qxWm2CVEbUGdG1Fwh888cA0z8c84q58jwTwNxe6Uak1xwJwxyo566k1FwgU4q3G3W&__csr=gaYIh2kkysQYOYAO5lkvkVsiNA8OlnmBcD5q8ZEQAOQhsyvD9W8-R8yrOB8j49fLGFlEyrAG8hHGmBBAAByF5SeylJpbH-8SBBVF8-mlaJdpeAbXCG8Zqx_DKqGGjmeG8ByazuVbV98CUjKbBxipzFoV3qWyFaF0WxO6LxW8BGeGqcqx65poPwDxCazo9EgyeElxq4U4R0xgrx28wAyU9V8K6E_yF8rgtzqxyuq68gx6223y2ifxu3K2CEdpEtwlU9EGfxSmm4EbEaoGm6Ub84PwAwBBwkU-1Axy1eCw8G1dwbS2-1jw63waK0y89UF5g6i0SU7S2a6Uao3uw0Dow0TBw2NVE0_K0XU02JCw5t89yp43y0f6geo7-0rq0aXw6tiyK1WwoE1KoS1Hw2zo2hw8C05Edw2FE1vQ0X80jcwoEy05RZwoU1E80bNo2xofU0xK04doiwTw9i04EA0DTigVx6FFE98&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&lsd=HwptCMXRix5ORUTbS-yaZe&__aaid=0&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometMembersRootQuery&variables={\"groupID\":\"GROUPIDD\",\"recruitingGroupFilterNonCompliant\":false,\"scale\":1}&server_timestamps=true&doc_id=6127015484066102";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity = new StringEntity(requestBody);
        httpPost.setEntity(entity);

        HttpResponse response = httpClient.execute(httpPost);
        String responeString = EntityUtils.toString(response.getEntity());

        JSONObject jsonObject = new JSONObject(responeString);

        if (jsonObject.has("errors")) {
            int apiErrorCode = jsonObject.getJSONArray("errors").getJSONObject(0).getInt("api_error_code");
            if (apiErrorCode == StatusScanInfosCookie.BlockSpeedCookie) {
                return StatusScanInfosCookie.MessageBlockCookie;
            }
        }
        if (jsonObject.has("data")) {
            JSONObject inforGroupsJson = jsonObject.getJSONObject("data").getJSONObject("group");
            int memberCount = inforGroupsJson.getJSONObject("group_member_profiles").getInt("count");
            int adminCount = inforGroupsJson.getJSONObject("admin_and_moderator_profiles").getInt("count");
            String nameGroups = "Undefined Name";
            return uidGroup + "|name: " + nameGroups + "|members: " + memberCount + "|Admins: " + adminCount;
        }
        return "Loi 956 hoac gi roi";
    }

    public static String scanInforGroupGraphpAPIAndBasic(HttpClient httpClient, String cookieUser,
            String userAgent,
            String uidGroup,
            String uidUser, String fb_dtsg, String jazoest) throws Exception {

        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
        httpPost.setHeader(cookieHeader);

        httpPost.addHeader("authority", "www.facebook.com");
        httpPost.addHeader("accept", "*/*");
        httpPost.addHeader("accept-language", "en-US,en;q=0.9");
        httpPost.addHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.addHeader("dpr", "0.630074");
        httpPost.addHeader("origin", "https://www.facebook.com");
        httpPost.addHeader("referer", "https://www.facebook.com/groups/joins/?nav_source=tab");
        httpPost.addHeader("sec-ch-prefers-color-scheme", "light");
        httpPost.addHeader("sec-ch-ua", "\"Not_A Brand\";v=\"8\", \"Chromium\";v=\"120\", \"Google Chrome\";v=\"120\"");
        httpPost.addHeader("sec-ch-ua-full-version-list", "");
        httpPost.addHeader("sec-ch-ua-mobile", "?0");
        httpPost.addHeader("sec-ch-ua-model", "\"\"");
        httpPost.addHeader("sec-ch-ua-platform", "\"Windows\"");
        httpPost.addHeader("sec-ch-ua-platform-version", "\"\"");
        httpPost.addHeader("sec-fetch-dest", "empty");
        httpPost.addHeader("sec-fetch-mode", "cors");
        httpPost.addHeader("sec-fetch-site", "same-origin");
        httpPost.addHeader("user-agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/86.0.6430.56 Safari/537.36");
        httpPost.addHeader("viewport-width", "1101");
        httpPost.addHeader("x-asbd-id", "129477");
        httpPost.addHeader("x-fb-friendly-name", "CometHovercardQueryRendererQuery");
        httpPost.addHeader("x-fb-lsd", "JiEL6tygeUVz9gKcWOMbis");

        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=30&dpr=1&__ccg=EXCELLENT&__rev=1010683225&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=CometHovercardQueryRendererQuery&variables={\"actionBarRenderLocation\":\"WWW_COMET_HOVERCARD\",\"context\":\"DEFAULT\",\"entityID\":\"GROUPIDD\",\"includeTdaInfo\":false,\"scale\":1}&server_timestamps=true&doc_id=7049351885104133";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity = new StringEntity(requestBody);
        httpPost.setEntity(entity);

        HttpResponse response = httpClient.execute(httpPost);
        String responeString = EntityUtils.toString(response.getEntity());

        JSONObject jsonObject;
        if (responeString.contains("error")) {
            if (responeString.contains(StatusScanInfosCookie.BlockSpeedCookie + "")) {
                System.out.println("Block cookie");
                return StatusScanInfosCookie.BlockSpeedCookie + "";
            }
            System.out.println("Loi truy van");
            until.logger(responeString);

            throw new Exception("Loi nay");

        } else {
            jsonObject = new JSONObject(responeString);

            JSONObject inforGroupsJson = jsonObject.getJSONObject("data").getJSONObject("node")
                    .getJSONObject("comet_hovercard_renderer").getJSONObject("group");
            String memberCountText = inforGroupsJson.getJSONObject("group_member_profiles")
                    .getJSONObject("formatted_count_text") + "";
            int memberCount = convertMemberCountStringToInterget(memberCountText);
            if (memberCountText.contains(".") || memberCountText.contains(",")) {
                memberCount = memberCount * 1000;
            }
            String nameGroups = inforGroupsJson.getJSONObject("name") + "";

            int adminCount = 0;

            return uidGroup + "|name: " + nameGroups + "|members: " + memberCountText + "|Admins: " + adminCount;

        }
    }
}