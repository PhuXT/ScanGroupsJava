// Lên lịch bài dạng text có thời gian sẵn mỗi ngày
// Auto_Len_Lich

package controllers;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
// import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Date;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
// import org.apache.http.util.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import controllers.Cons.untils.until;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;

public class Auto_Len_Lich implements Runnable {
    private String cookie;
    private String proxy;
    private String listUIDNoAdmins;
    private ArrayList<String> listFullInforPage;
    private ArrayList<String> UIDPost;

    FileWriter fileWriter;
    public static int numberPageGetUID = ContainsVariable.numberPageGetUID;
    public static Set<String> setIndexWordsErrors = new HashSet<>();
    private static final Object fileWriteLock = new Object();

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

    public ArrayList<String> getUIDPost() {
        return this.UIDPost;
    }

    public String getProxy() {
        return this.proxy;
    }

    public Auto_Len_Lich(String cookie, String proxy, String listUIDNoAdmins,
            ArrayList<String> listFullInforPage,
            ArrayList<String> UIDPost)
            throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listUIDNoAdmins = listUIDNoAdmins;
        this.listFullInforPage = listFullInforPage;
        this.UIDPost = UIDPost;

    }

    // Run ----------------------------
    @Override
    public void run() {

        String cookieUser = "";
        String userAgent = "";
        String threadName = Thread.currentThread().getName();
        String uidUser = "";
        String statusUnarchiveGroup = "false";
        try {
            Map<String, String> mapInfosAccount = until.getCookie(this.cookie);
            uidUser = mapInfosAccount.get("UID");
            cookieUser = mapInfosAccount.get("cookie");
            userAgent = mapInfosAccount.get("userAgent");
        } catch (IOException e) {
            e.printStackTrace();
        }
        String uidPage = "";
        if (this.cookie.split("\\|").length == 3) {
            uidPage = this.cookie.split("\\|")[2];
            System.out.println("co page");
            cookieUser = "i_user=" + uidPage + "; " + cookieUser;
            uidUser = uidPage;
            System.out.println(cookieUser);
            System.out.println(uidUser);
        }

        HttpClient httpClient = null;
        httpClient = until.configHTTPClient(httpClient, proxy);
        Map<String, String> mapInforDTSG;
        String jazoest = "";
        String fb_dtsg = "";
        try {
            mapInforDTSG = until.getFBDTSG3(httpClient, cookie, userAgent,
                    "https://www.facebook.com/");
            if (!mapInforDTSG.containsKey("jazoest")) {
                System.out.println(uidUser + " Khong lay dc dtsg ");
            }

            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");
            System.out.println(uidUser + " get fb_dtsg success");

            until.randomSleep(3000, 5000);
            Set<String> myGroups = null;
            if (this.cookie.split("\\|").length == 3) {
                System.out.println("lay theo cach moi");
                myGroups = until.getGroupsJoinedSortByDate(httpClient, cookieUser,
                        userAgent, uidUser, 800, fb_dtsg, jazoest);
            } else {
                myGroups = until.getGroupsJoinedSortByDate(httpClient, cookieUser,
                        userAgent, uidUser, 800, fb_dtsg, jazoest);
                // myGroups = getUIDMyGroups(httpClient, cookieUser, userAgent, uidUser,
                // fb_dtsg, jazoest);

                System.out.println(myGroups);
            }
            String comamdIDPost = "";
            String time = ContainsVariable.time;

            // ========
            Set<String> uidGroupChecked = new HashSet<>();

            try (BufferedReader br = new BufferedReader(new FileReader("./UID_Group_Da_Len_Lich_Bai_Viet_AUTO.txt"))) {
                String line;

                while ((line = br.readLine()) != null) {

                    String user = line.split("\\|")[1].trim();
                    uidGroupChecked.add(user);

                }

            } catch (IOException e) {
                e.printStackTrace();
            }

            // Phần chỉ có trong set1
            Set<String> onlyInSet1 = new HashSet<>(myGroups);
            onlyInSet1.removeAll(uidGroupChecked);
            System.out.println(onlyInSet1.size());

            for (String uid : onlyInSet1) {
                // TODO:
                comamdIDPost = "";
                comamdIDPost = getCommandIDPostPendingPost(httpClient, uid, uidUser, cookieUser,
                        userAgent, fb_dtsg, jazoest);
                System.out.println("get comandID: " + comamdIDPost);

                time = ContainsVariable.time;

                String statusEdit = "";
                for (int i = 0; i < ContainsVariable.COUNT_POST; i++) {
                    try {
                        statusEdit = len_Lich_Bai_Viet(httpClient, uid, uidUser, cookieUser,
                                userAgent, fb_dtsg, jazoest,
                                comamdIDPost.split("\\|")[1],
                                comamdIDPost.split("\\|")[0], ContainsVariable.text, time);
                        System.out.println("time : " + time + ", uid group: " + uid);
                        time = addHours(time, 5);
                        until.randomSleep(5000, 10000);
                        statusEdit = uidUser + "|" + uid;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

                synchronized (fileWriteLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "./UID_Group_Da_Len_Lich_Bai_Viet_AUTO.txt", true),
                                    StandardCharsets.UTF_8))) {

                        writer.println(statusEdit);
                        writer.flush();

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

            }
        } catch (Exception e) {
            System.out.println(uidUser + "|" + e.getMessage());
            e.printStackTrace();
        }

    }

    // Main --------------------------
    public static void main(String[] args) throws IOException {
        String fileCookie = "./CookiesClaimAdmin.txt";
        String listUIDSharePost = "./UID_Bai_Viet_Chia_Se.txt";
        String fileUID = "./DataUIDNoAdmins.txt";
        ArrayList<String> listUIDSplit = splitUID(ContainsVariable.numberOfGroupsNeededToJoin, fileUID);
        ArrayList<String> proxies = FileIO.ConverFileToList(listUIDSharePost);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestJoinAndClaimGroups);
        ArrayList<String> UIDPost = until.converFileToList("./KeyWordsSpam.txt");

        ArrayList<String> uidGroupsCheckedError = new ArrayList<>();

        // -----------Lay infor cookie page
        String fileCookiesPage = "./CookiesPage.txt";

        ArrayList<String> listCookieAndUserAgentPage = FileIO.ConverFileToList(fileCookiesPage);

        ArrayList<String> listFullInforCookiePage = new ArrayList<>();
        for (String lineCookieAndUserAgentPage : listCookieAndUserAgentPage) {
            String uidPage = lineCookieAndUserAgentPage.split("\\|")[2];
            String cookiePage = lineCookieAndUserAgentPage.split("\\|")[0];
            cookiePage = "i_user=" + uidPage + "; " + cookiePage;
            String userAgentPage = lineCookieAndUserAgentPage.split("\\|")[1];

            HttpClient httpClient = null;
            httpClient = until.configHTTPClient(httpClient, "proxy");
            Map<String, String> mapInforDTSG;
            String jazoestPage;
            String fb_dtsgPage;
            String lineFullInforPage = "";

            try {

                mapInforDTSG = until.getFBDTSG3(httpClient, cookiePage, userAgentPage,
                        "https://www.facebook.com/");

                jazoestPage = mapInforDTSG.get("jazoest");
                fb_dtsgPage = mapInforDTSG.get("fb_dtsg");
                lineFullInforPage = uidPage + "|" + cookiePage + "|" + userAgentPage + "|" + fb_dtsgPage + "|"
                        + jazoestPage;
                listFullInforCookiePage.add(lineFullInforPage);
                lineFullInforPage = "";

            } catch (Exception e) {
                continue;
            }
        }
        // ------------------------------------END lay infor

        ArrayList<String> listUIDPostShare = FileIO.ConverFileToList(listUIDSharePost);

        for (int i = 0; i <= cookies.size() - 1; i++) {
            Random random = new Random();

            int randomIndexPRoxy = random.nextInt(proxies.size());
            String listStringUIDGroups = "";
            if (i <= listUIDSplit.size() - 1) {
                listStringUIDGroups = listUIDSplit.get(i);
            }
            Runnable worker = new Auto_Len_Lich(cookies.get(i),
                    proxies.get(randomIndexPRoxy),
                    listStringUIDGroups, listFullInforCookiePage, listUIDPostShare);
            executor.execute(worker);
        }

        executor.shutdown();
        while (!executor.isTerminated()) {
            // System.out.println("Scan ...");
        }
        System.out.println(uidGroupsCheckedError);
        System.out.println("Scan Done");
    }

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay;
        Thread.sleep(delay);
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

    //
    public Set<String> getUIDMyGroups(HttpClient httpClient, String cookie, String userAgent, String uidUser,
            String fb_dtsg, String jazoest) throws ClientProtocolException, IOException, InterruptedException {
        String endCursor = "";
        Boolean hasNextPage = true;
        Set<String> setGroupsReCheck = new HashSet<>();
        String urlGetFBDTSG = "https://www.facebook.com/groups/feed/";
        HttpGet httpGet = new HttpGet(urlGetFBDTSG);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("authority", "m.facebook.com");
        httpGet.setHeader("accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        httpGet.setHeader("accept-language", "en-US,en;q=0.9");
        httpGet.setHeader("cache-control", "max-age=0");
        httpGet.setHeader("dpr", "1");
        httpGet.setHeader("sec-ch-prefers-color-scheme", "light");
        httpGet.setHeader("sec-ch-ua", "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
        httpGet.setHeader("sec-ch-ua-full-version-list", "");
        httpGet.setHeader("sec-ch-ua-mobile", "?0");
        httpGet.setHeader("sec-ch-ua-model", "\"\"");
        httpGet.setHeader("sec-ch-ua-platform", "\"Windows\"");
        httpGet.setHeader("sec-ch-ua-platform-version", "\"\"");
        httpGet.setHeader("sec-fetch-dest", "document");
        httpGet.setHeader("sec-fetch-mode", "navigate");
        httpGet.setHeader("sec-fetch-site", "none");
        httpGet.setHeader("sec-fetch-user", "?1");
        httpGet.setHeader("upgrade-insecure-requests", "1");
        httpGet.setHeader("user-agent", userAgent);
        httpGet.setHeader("viewport-width", "564");

        HttpResponse response = httpClient.execute(httpGet);

        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();

        if (statusCode == 200) {
            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            int startIndex = htmlContent.indexOf("adminGroups\":") + 13;
            int endIndex = htmlContent.indexOf("has_next_page", startIndex) + 23;

            String jsonResponeMyGroups = htmlContent.substring(startIndex, endIndex);
            try {
                JSONObject jsonObject = new JSONObject(jsonResponeMyGroups);
                JSONObject groupsTab = jsonObject.getJSONObject("groups_tab");
                JSONObject tabGroupsList = groupsTab.getJSONObject("tab_groups_list");
                JSONArray edges = tabGroupsList.getJSONArray("edges");
                if (edges.length() == 0) {
                    System.out.println(uidUser + " have 0 Group");
                    return setGroupsReCheck;
                }
                JSONObject page_info = tabGroupsList.getJSONObject("page_info");
                endCursor = page_info.getString("end_cursor");
                hasNextPage = page_info.getBoolean("has_next_page");

                for (int i = 0; i < edges.length(); i++) {
                    JSONObject edge = edges.getJSONObject(i);
                    JSONObject node = edge.getJSONObject("node");
                    String id = node.getString("id");
                    setGroupsReCheck.add(id);
                }

            } catch (Exception e) {
                System.out.println(uidUser + " Loi o phan lay uid my Groups Buoc 1");
            }
        }

        while (hasNextPage != false) {
            String bodyRequestSeeMoreUIDNoAdmins = "av=UIDUSER&__user=UIDUSER&__a=1&__req=65&__hs=19658.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=JAZOES&lsd=sDfqpuznICJ-kL6f7ELGJN&__aaid=0&__spin_r=1009551078&__spin_b=trunk&__spin_t=1698514516&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsLeftRailGroupsYouManagePaginatedQuery&variables={\"count\":10,\"cursor\":\"CURSOR\",\"scale\":1}&server_timestamps=true&doc_id=5500019486766376";
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("UIDUSER", uidUser);
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("FBDTSG", fb_dtsg);
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("JAZOES", jazoest);
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("CURSOR", endCursor);

            String urlReferRer = "https://www.facebook.com/groups/feed/";

            HttpPost httpPost = new HttpPost("https://m.facebook.com/api/graphql/");
            cookieHeader = new BasicHeader("Cookie", cookie);
            httpPost.setHeader(cookieHeader);
            httpPost.setHeader("authority", "https://m.facebook.com");
            httpPost.setHeader("accept", "*/*");
            httpPost.setHeader("accept-language", "en-US,en;q=0.9");
            httpPost.setHeader("cache-control", "max-age=0");
            httpPost.setHeader("dpr", "1");
            httpPost.setHeader("sec-ch-prefers-color-scheme", "light");
            httpPost.setHeader("sec-ch-ua",
                    "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\",\"Not=A?Brand\";v=\"99\"");
            httpPost.setHeader("sec-ch-ua-full-version-list", "");
            httpPost.setHeader("sec-ch-ua-mobile", "?0");
            httpPost.setHeader("sec-ch-ua-model", "\"\"");
            httpPost.setHeader("sec-ch-ua-platform", "\"Windows\"");
            httpPost.setHeader("sec-ch-ua-platform-version", "\"\"");
            httpPost.setHeader("sec-fetch-dest", "empty");
            httpPost.setHeader("sec-fetch-mode", "cors");
            httpPost.setHeader("sec-fetch-site", "same-origin");
            httpPost.setHeader("sec-fetch-user", "?1");
            httpPost.setHeader("user-agent", userAgent);
            httpPost.setHeader("viewport-width", "564");
            httpPost.setHeader("origin", "https://m.facebook.com");
            httpPost.setHeader("referer", urlReferRer);
            httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
            httpPost.setHeader("x-asbd-id", "129477");
            httpPost.setHeader("x-fb-friendly-name",
                    "MGroupsLandingYourGroupNonAdminListPaginationQuery");

            HttpEntity entity2 = new StringEntity(bodyRequestSeeMoreUIDNoAdmins);
            httpPost.setEntity(entity2);
            randomSleep(3000, 10000);
            response = httpClient.execute(httpPost);

            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");

            statusLine = response.getStatusLine();
            statusCode = statusLine.getStatusCode();

            if (statusCode == 200) {
                // int startIndex = htmlContent.indexOf("adminGroups\":") + 13;
                // int endIndex = htmlContent.indexOf("has_next_page", startIndex) + 23;
                //
                // String jsonResponeMyGroups = htmlContent.substring(startIndex, endIndex);
                // System.out.println(htmlContent);
                try {
                    JSONObject jsonObject = new JSONObject(htmlContent);
                    JSONObject groupsTab = jsonObject.getJSONObject("data").getJSONObject("viewer")
                            .getJSONObject("groups_tab");
                    JSONObject tabGroupsList = groupsTab.getJSONObject("tab_groups_list");
                    JSONArray edges = tabGroupsList.getJSONArray("edges");
                    if (edges.length() == 0) {
                        System.out.println(uidUser + " have 0 Group");
                        return setGroupsReCheck;
                    }
                    JSONObject page_info = tabGroupsList.getJSONObject("page_info");
                    endCursor = page_info.getString("end_cursor");
                    hasNextPage = page_info.getBoolean("has_next_page");

                    for (int i = 0; i < edges.length(); i++) {
                        JSONObject edge = edges.getJSONObject(i);
                        JSONObject node = edge.getJSONObject("node");
                        String id = node.getString("id");
                        setGroupsReCheck.add(id);
                    }

                } catch (Exception e) {
                    System.out.println(uidUser + " Loi o phan lay uid my Groups Buoc 2");
                    e.printStackTrace();
                }
            }

        }
        if (statusCode != 200) {
            System.out.println(uidUser + "CheckPoint");
            return setGroupsReCheck;
        }
        return setGroupsReCheck;
    }

    public static String getIDPendingPostAndPageInfo(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String cursor) throws ClientProtocolException, IOException {

        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UIDGROUP";
        urlReferRer = urlReferRer.replace("UIDGROUP", uidGroup);
        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("authority", "www.facebook.com");
        httpPost.setHeader("accept", "*/*");
        httpPost.setHeader("accept-language", "en-US,en;q=0.9");
        httpPost.setHeader("cache-control", "max-age=0");
        httpPost.setHeader("dpr", "1");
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
        httpPost.setHeader("sec-fetch-user", "?1");
        httpPost.setHeader("user-agent", userAgent);
        httpPost.setHeader("viewport-width", "564");
        httpPost.setHeader("origin", "https://www.facebook.com");
        httpPost.setHeader("referer", urlReferRer);
        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometScheduledPostsFeedPaginationQuery");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=y&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometScheduledPostsFeedPaginationQuery&variables={\"count\":3,\"cursor\":\"CURRSORRR\",\"feedLocation\":\"GROUP_SCHEDULED\",\"feedbackSource\":0,\"focusCommentID\":null,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"group_scheduled_queue\",\"scale\":1,\"useDefaultActor\":false,\"id\":\"GROUPIDD\",\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__CometFeedStoryDynamicResolutionPhotoAttachmentRenderer_experimentWidthrelayprovider\":500,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":false,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__CometIsReplyPagerDisabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":true,\"__relay_internal__pv__CometFeedPYMKHScrollInitialPaginationCountrelayprovider\":10,\"__relay_internal__pv__FBReelsIFUTileContent_reelsIFUPlayOnHoverrelayprovider\":false,\"__relay_internal__pv__EventCometCardImage_prefetchEventImagerelayprovider\":false}&server_timestamps=true&doc_id=29013165211661116";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("CURRSORRR", cursor);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        if (responseBody.contains("should_reverse_message_and_attachment_position")) {
            JSONObject jsonObject = new JSONObject(responseBody);

            JSONObject data = jsonObject.getJSONObject("data");

            JSONObject pageInfo = data.getJSONObject("node").getJSONObject("group_scheduled_stories")
                    .getJSONObject("page_info");

            String has_next_page = pageInfo.get("has_next_page").toString();
            String end_cursor = pageInfo.get("end_cursor").toString();
            String pageInfoString = end_cursor + "|" + has_next_page;
            String listID = "";

            JSONArray listEdges = data.getJSONObject("node").getJSONObject("group_scheduled_stories")
                    .getJSONArray("edges");
            for (int i = 0; i < listEdges.length(); i++) {
                String ID = listEdges.getJSONObject(i).getJSONObject("node").getJSONObject("comet_sections")
                        .getJSONObject("feedback").getJSONObject("story").get("id").toString();
                if (i == (listEdges.length() - 1)) {
                    listID += ID;

                } else {
                    listID += ID + "|";
                }

            }

            return listID + "||" + pageInfoString;

        }

        return "";

    }

    public static String getAllIDPendingPost(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        String dataID = "";

        String IDAndPageInfo = getIDPendingPostAndPageInfo(httpClient, uidGroup, uidUser, cookie, userAgent, fb_dtsg,
                jazoest, "");
        while (true) {
            String cursor = IDAndPageInfo.split("\\|\\|")[1].split("\\|")[0];

            dataID += IDAndPageInfo.split("\\|\\|")[0] + "|";
            if (IDAndPageInfo.contains("false")) {
                break;
            }
            IDAndPageInfo = getIDPendingPostAndPageInfo(httpClient, uidGroup, uidUser, cookie, userAgent, fb_dtsg,
                    jazoest, cursor);

        }

        return dataID;

    }

    // Sửa bài viết theo dạng chia sẻ
    public static String editPendingPost(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String storyID, String content, String IDSHAREPOST)
            throws ClientProtocolException, IOException {

        String noidung = URLEncoder.encode(content, "UTF-8");
        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UIDGROUP/scheduled_posts";
        urlReferRer = urlReferRer.replace("UIDGROUP", uidGroup);
        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("authority", "www.facebook.com");
        httpPost.setHeader("accept", "*/*");
        httpPost.setHeader("accept-language", "en-US,en;q=0.9");
        httpPost.setHeader("cache-control", "max-age=0");
        httpPost.setHeader("dpr", "1");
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
        httpPost.setHeader("sec-fetch-user", "?1");
        httpPost.setHeader("user-agent", userAgent);
        httpPost.setHeader("viewport-width", "564");
        httpPost.setHeader("origin", "https://www.facebook.com");
        httpPost.setHeader("referer", urlReferRer);
        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "ComposerStoryEditMutation");

        // Chạy ổn rồi:=====
        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=2a&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG=&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=ComposerStoryEditMutation&variables={\"input\":{\"composer_entry_point\":\"inline_composer\",\"composer_source_surface\":\"group\",\"composer_type\":\"edit\",\"logging\":{\"composer_session_id\":\"\"},\"story_id\":\"STORY_IDD\",\"message\":{\"ranges\":[],\"text\":\"CONTENT\"},\"with_tags_ids\":[],\"inline_activities\":[],\"text_format_preset_id\":\"0\",\"attachments\":[{\"link\":{\"share_scrape_data\":\"{\\\"share_type\\\":22,\\\"share_params\\\":[IDSHAREPOST]}\"}}],\"editable_post_feature_capabilities\":[\"CONTAINED_LINK\",\"CONTAINED_MEDIA\",\"POLL\"],\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"feedLocation\":\"GROUP\",\"feedbackSource\":1,\"focusCommentID\":null,\"scale\":1,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"group_scheduled_queue\",\"useDefaultActor\":false,\"isGroupViewerContent\":false,\"isSocialLearning\":false,\"isWorkDraftFor\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__CometFeedStoryDynamicResolutionPhotoAttachmentRenderer_experimentWidthrelayprovider\":500,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__CometIsReplyPagerDisabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":true,\"__relay_internal__pv__CometFeedPYMKHScrollInitialPaginationCountrelayprovider\":10,\"__relay_internal__pv__FBReelsIFUTileContent_reelsIFUPlayOnHoverrelayprovider\":false,\"__relay_internal__pv__EventCometCardImage_prefetchEventImagerelayprovider\":false}&server_timestamps=true&doc_id=9649047038491269";
        // End chạy r

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("IDSHAREPOST", IDSHAREPOST);
        requestBody = requestBody.replace("CONTENT", noidung);
        requestBody = requestBody.replace("STORY_IDD", storyID);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        // if (responseBody.contains("story_edit\":{\"story")) {
        // return "true";
        // }

        return responseBody;
    }

    // Lat commandID va sequenID AUTOPOST
    public static String getCommandIDPostPendingPost(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        urlReferRer = urlReferRer.replace("UID", uidGroup);
        HttpPost httpPost = new HttpPost(urlOutGroup);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("authority", "www.facebook.com");
        httpPost.setHeader("accept", "*/*");
        httpPost.setHeader("accept-language", "en-US,en;q=0.9");
        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.setHeader("dpr", "1");
        httpPost.setHeader("origin", "https://www.facebook.com");
        httpPost.setHeader("referer", urlReferRer);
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
        httpPost.setHeader("x-fb-friendly-name",
                "GroupsCometAAV5RootGroupsContainerQuery");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=m&dpr=1&__ccg=EXCELLENT&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5RootGroupsContainerQuery&variables={\"automationTargetID\":\"GROUPIDD\",\"expandedCategory\":null,\"scale\":1,\"timeFilter\":\"TODAY\"}&server_timestamps=true&doc_id=9669115086465449";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        try {
            Map<String, String> mapIDCommand = new HashMap<>();
            JSONObject jsonObject = new JSONObject(responseBody);
            JSONArray command_sequences_Array = jsonObject.getJSONObject("data")
                    .getJSONObject("automation_assistant_home").getJSONArray("command_sequence_sets");
            for (int i = 0; i <= command_sequences_Array.length(); i++) {
                String textManage = command_sequences_Array.getJSONObject(i).getJSONObject("title").get("text") + "";
                textManage = URLDecoder.decode(textManage, "UTF-8");
                if (textManage.trim().contains("Create posts") || textManage.trim().contains("Tạo")) {
                    System.out.println("vào đây nè");
                    String commandID = command_sequences_Array.getJSONObject(i).getJSONArray("command_sequences")
                            .getJSONObject(1).get("id") + "";
                    String commandSequenceID = command_sequences_Array.getJSONObject(i)
                            .getJSONArray("command_sequences")
                            .getJSONObject(1).getJSONArray("commands").getJSONObject(0).get("id").toString();
                    return commandID + "|" + commandSequenceID;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lên lịch 1 bài dạng text
    public static String len_Lich_Bai_Viet(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commandID, String sequenceID, String text, String time)
            throws ClientProtocolException, IOException {

        if (text == "") {
            text = "Facebook";
        }
        String noidung = URLEncoder.encode(text, "UTF-8");

        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1); // Lùi 1 ngày

        String yesterday = formatter.format(calendar.getTime());
        System.out.println("hom qua: " + yesterday + " " + uidGroup);

        String timeFormat = "TIMETHOURS0000";
        timeFormat = timeFormat.replace("TIME", yesterday);
        timeFormat = timeFormat.replace("HOURS", time);
        System.out.println(timeFormat + " Time format " + uidGroup);

        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UIDGROUP/scheduled_posts";
        urlReferRer = urlReferRer.replace("UIDGROUP", uidGroup);
        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("authority", "www.facebook.com");
        httpPost.setHeader("accept", "*/*");
        httpPost.setHeader("accept-language", "en-US,en;q=0.9");
        httpPost.setHeader("cache-control", "max-age=0");
        httpPost.setHeader("dpr", "1");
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
        httpPost.setHeader("sec-fetch-user", "?1");
        httpPost.setHeader("user-agent", userAgent);
        httpPost.setHeader("viewport-width", "564");
        httpPost.setHeader("origin", "https://www.facebook.com");
        httpPost.setHeader("referer", urlReferRer);
        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometAAV5ApplySingleCriteriaMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=34&dpr=1&__ccg=EXCELLENT&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"SCHEDULE_RECURRING_PROMPT\",\"automation_target_id\":\"UIDGROUPP\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEID\",\"condition_object\":{\"actions\":null,\"condition_id\":\"QUFCb3Q6R3JvdXBBZG1pbkJvdENvbmRpdGlvbkJhc2U6MjIwODc4ODcwOTMwNjk2MzpzY2hlZHVsZV9yZWN1cnJpbmdfcHJvbXB0OmNvbnRlbnRfc2NoZWR1bGVfcmVjdXJyaW5nX3Byb21wdDpBdXRvbWF0aW9uQXNzaXN0UHJvbXB0UmVjaXBlRnJpZGF5RmF2b3JpdGVz\",\"condition_input\":{\"input_type\":\"STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":\"DTSTART;TZID=Asia/Saigon:TIMEE\\nRRULE:FREQ=DAILY\"},\"condition_type\":\"CONTENT_SCHEDULE_RECURRING_PROMPT\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":[{\"auto_comment_types\":[],\"text\":\"NOIDUNG\",\"text_format_preset_id\":\"175493843120364\"}],\"selected_chats_ids\":null,\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"2\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=9133760233360419";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("UIDGROUPP", uidGroup);

        requestBody = requestBody.replace("NOIDUNG", noidung);

        requestBody = requestBody.replace("COMMANDIDD", commandID);

        requestBody = requestBody.replace("SEQUENCEID", sequenceID);
        requestBody = requestBody.replace("TIMEE", timeFormat);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        // if (responseBody.contains("story_edit\":{\"story")) {
        // return "true";
        // }

        return responseBody;
    }

    public static String addHours(String hourStr, int addHours) {
        // Chuyển đổi chuỗi giờ thành số nguyên
        int hour = Integer.parseInt(hourStr);

        // Cộng thêm số giờ và lấy phần dư để đảm bảo trong khoảng 0-23
        int newHour = (hour + addHours) % 24;

        // Định dạng lại kết quả thành chuỗi có 2 chữ số
        return String.format("%02d", newHour);
    }

}