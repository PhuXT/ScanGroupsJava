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

public class ScanInforGroupUseRequest2 implements Runnable {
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

    public ScanInforGroupUseRequest2(String cookie, String token, ArrayList<String> listUID, String proxy) {
        this.cookie = cookie;
        this.token = token;
        this.dataUID = listUID;
        this.proxy = proxy;

    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookieScanInfoGroups.txt";
        String fileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUIDScanInforGroups2.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        String fileToken = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Tokens.txt";

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanInforGroups);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> tokens = FileIO.ConverFileToList(fileToken);
        int flagCookieToken = 0;
        int flagProxy = 0;

        ArrayList<ArrayList<String>> dataUIDSplit = splitUID(ContainsVariable.count_UIDCheck, fileUID);
        for (int i = 0; i < cookies.size(); i++) {
            if (flagCookieToken == (cookies.size() - 1)) {
                flagCookieToken = 0;
            }
            if (flagProxy == (proxies.size() - 1)) {
                flagProxy = 0;
            }

            Runnable worker = new ScanInforGroupUseRequest2(cookies.get(flagCookieToken), tokens.get(flagCookieToken),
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
        ArrayList<String> listInfoGr = new ArrayList<>();
        Map<String, String> mapInforDTSG;
        String jazoest = "";
        String fb_dtsg = "";
        String threadName = Thread.currentThread().getName();
        int flag = random.nextInt(100) + 150;

        System.out.println(threadName + " start scanning " + this.dataUID.size());
        HttpClient httpClient = null;
        try {
            Map<String, String> mapInfosAccount = until.getCookie(this.cookie);
            uidUser = mapInfosAccount.get("UID");
            cookieUser = mapInfosAccount.get("cookie");
            userAgent = mapInfosAccount.get("userAgent");
            httpClient = until.configHTTPClient(httpClient, proxy);

            mapInforDTSG = until.getFBDTSG(httpClient, cookie, userAgent);
            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        int flagSleep = 0;
        String inforGroup;
        for (String uidGroup : this.dataUID) {
            flagSleep++;
            inforGroup = "";
            try {
                until.randomSleep(ContainsVariable.minDelayScanInfor, ContainsVariable.maxDelayScamInfor);
                inforGroup = getInfosGroupsUseGraphAndHoverCooike(httpClient, cookieUser, userAgent, uidGroup, uidUser,
                        fb_dtsg, jazoest, token);
                System.out.println(inforGroup);

            } catch (Exception e) {
                e.printStackTrace();
            }

            if (inforGroup.equals("368") || inforGroup.equals("1") || inforGroup.equals("190")
                    || inforGroup.equals("104")) {
                System.out.println(inforGroup);
                break;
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
                    System.out.println(threadName + "| " + uidUser + " is in sleep mode...");
                    until.randomSleep(50000, 80000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println(threadName + "| " + uidUser + "|" + listInfoGr.size());
                flagSleep = 0;
                listInfoGr.clear();
                flag = random.nextInt(100) + 120;
            }
        }

    }

    public static ArrayList<ArrayList<String>> splitUID(int lineSplit, String path) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(path));
        String line;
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
            if (lineCount == lineSplit) {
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

    // Get Info Groups
    public static String getInforAdminGroupsGraph(HttpClient httpClient, String uidGroup, String uidUser,
            String cookieUser,
            String token,
            String userAgent) {

        String inforGroup = "";
        String urlAdmin = "https://graph.facebook.com/v17.0/GroupsID/admins?access_token=AccessToken";
        String encodedString = "";
        try {
            encodedString = URLEncoder.encode(uidGroup, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.err.println("UTF-8 encoding is not supported.");
        }
        urlAdmin = urlAdmin.replace("GroupsID", encodedString);
        urlAdmin = urlAdmin.replace("AccessToken", token);
        HttpGet httpGet = new HttpGet(urlAdmin);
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
            JSONObject jsonObject = new JSONObject(htmlContent);
            if (jsonObject.has("data")) {
                String adminCount = jsonObject.getJSONArray("data").length() + "";
                return adminCount;
            }
            if (jsonObject.has("error")) {
                int codeError = jsonObject.getJSONObject("error").getInt("code");
                if (codeError == StatusScanInfosCookie.CodeUIDNotExistUrlAdmin) {
                    return "Not Exist";
                } else {
                    until.logger(uidUser + "Loi scan admin graph +\n " + htmlContent);
                    return "";
                }

            }

        } catch (Exception e) {
            System.out.println(uidGroup + "Scan Infor ERROR");
            e.getMessage();
        }
        return "";
    }

    public static String getInfoGroupsHoverGraph(HttpClient httpClient, String cookieUser,
            String userAgent,
            String uidGroup,
            String uidUser, String fb_dtsg, String jazoest) throws Exception {

        String urlGrapp = "https://www.facebook.com/api/graphql/";
        HttpPost httpPost = new HttpPost(urlGrapp);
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
        httpPost.setHeader("Sec-Ch-Ua",
                "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
        httpPost.addHeader("Sec-Ch-Ua-Full-Version-List", "");
        httpPost.setHeader("Sec-Ch-Ua-Mobile", "?0");
        httpPost.setHeader("Sec-Ch-Ua-Model", "");
        httpPost.setHeader("Sec-Ch-Ua-Platform", "\"Windows\"");
        httpPost.setHeader("Sec-Ch-Ua-Platform-Version", "\"\"");
        httpPost.setHeader("Sec-Fetch-Dest", "document");
        httpPost.setHeader("Sec-Fetch-Mode", "cors");
        httpPost.setHeader("Sec-Fetch-Site", "none");
        httpPost.setHeader("Sec-Fetch-User", "?1");
        httpPost.addHeader("user-agent", userAgent);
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

        JSONObject jsonObject = new JSONObject(responeString);
        if (!jsonObject.has("data")) {
            System.out.println("Block cookie");
            return StatusScanInfosCookie.BlockSpeedCookie + "";

        } else {

            JSONObject inforGroupsJson = jsonObject.getJSONObject("data").getJSONObject("node")
                    .getJSONObject("comet_hovercard_renderer").getJSONObject("group");
            String memberCountText = inforGroupsJson.getJSONObject("group_member_profiles")
                    .getString("formatted_count_text") + "";
            memberCountText = memberCountText.split(" ")[0];
            memberCountText = memberCountText.replace(",", "");
            memberCountText = memberCountText.replace(".", "");

            if (memberCountText.contains("K"))
                memberCountText = memberCountText.replace("K", "00");
            if (memberCountText.contains("K"))
                memberCountText = memberCountText.replace("tr", "000000");
            String nameGroups = inforGroupsJson.getString("name") + "";
            // int memberCount = Integer.parseInt(memberCountText);

            return uidGroup + "|name: " + nameGroups + "|members: " + memberCountText;

        }
    }

    public static String getInfosGroupsUseGraphAndHoverCooike(HttpClient httpClient, String cookieUser,
            String userAgent, String uidGroup, String uidUser, String fb_dtsg, String jazoest, String token)
            throws Exception {

        String infosHover = getInfoGroupsHoverGraph(httpClient, cookieUser, userAgent, uidGroup, uidUser,
                fb_dtsg, jazoest);
        if (infosHover.contains("|name:")) {
            String adminCount = getInforAdminGroupsGraph(httpClient, uidGroup, uidUser, cookieUser, token, userAgent);
            if (adminCount != "") {
                infosHover += "|Admins: " + adminCount;
                System.out.println(infosHover);
                return infosHover;
            } else
                return "";
        }
        return "";
    }

}