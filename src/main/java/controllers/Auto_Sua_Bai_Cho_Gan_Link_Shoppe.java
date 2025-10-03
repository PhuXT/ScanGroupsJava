// Auto_Sua_Bai_Cho_Gan_Link_Shoppe

package controllers;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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

public class Auto_Sua_Bai_Cho_Gan_Link_Shoppe implements Runnable {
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

    public Auto_Sua_Bai_Cho_Gan_Link_Shoppe(String cookie, String proxy, String listUIDNoAdmins,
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
                // myGroups = until.getGroupsJoinedSortByDate(httpClient, cookieUser,
                // userAgent, uidUser, 800, fb_dtsg, jazoest);
                myGroups = getUIDMyGroups(httpClient, cookieUser, userAgent, uidUser,
                        fb_dtsg, jazoest);

                System.out.println(myGroups);
            }
            int count_Share = 0;

            // Phần lấy ra dữ liệu từ file txt
            ArrayList<String> listLinkPreViewAndContent = new ArrayList<>();
            ArrayList<String> tempList = new ArrayList<>(listLinkPreViewAndContent);

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream("./LinkVaNoidungShoppe.txt"), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String link = line.split("\\|")[0];
                    String content = line.split("\\|")[1];
                    String linkShoppePreview = getLinkShoppe(httpClient, uidPage, uidUser, cookieUser, userAgent,
                            fb_dtsg,
                            jazoest, link);
                    String newLine = linkShoppePreview + "|98$|" + content;
                    listLinkPreViewAndContent.add(newLine);
                    until.randomSleep(3000, 6000);
                }
            } catch (IOException e) {
            }

            Set<String> IDPostDaSuaBai = new HashSet<>();
            try (BufferedReader br = new BufferedReader(
                    new FileReader("./UID_Group_Da_Sua_Bai_Cho_Chia_Se_Link_Shoppe.txt"))) {
                String line;

                while ((line = br.readLine()) != null) {
                    String IDPost = line.split("\\|")[1];
                    IDPostDaSuaBai.add(IDPost);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }

            // TODO:

            for (String uid : myGroups) {

                String listIDPostPending = getAllIDPendingPost(httpClient, uid, uidUser, cookieUser, userAgent, fb_dtsg,
                        jazoest);
                String statusEdit = "";
                if (listIDPostPending == "") {
                    continue;
                }
                for (String IDPostPending : listIDPostPending.split("\\|")) {
                    // bỏ qua ID nếu đã sửa bài rồi
                    if (IDPostDaSuaBai.contains(IDPostPending)) {
                        continue;
                    }
                    if (tempList.size() <= 0) {
                        tempList = new ArrayList<>(listLinkPreViewAndContent);
                    }
                    Random rand = new Random();
                    int randomIndex = rand.nextInt(tempList.size());
                    String randomContent = tempList.get(randomIndex);
                    String noidung = randomContent.split("\\|98\\$\\|")[1];
                    String linkPreviewShoppe = randomContent.split("\\|98\\$\\|")[0];

                    try {
                        System.out.println(IDPostPending + "    ::  " + " grID " + uid);
                        until.randomSleep(2000, 8000);
                        statusEdit = editBaiVietChoChiaSeLinkShoppe(httpClient, uid, uidUser, cookieUser, userAgent,
                                fb_dtsg, jazoest,
                                IDPostPending, noidung, linkPreviewShoppe);
                        synchronized (fileWriteLock) {
                            try (PrintWriter writer = new PrintWriter(
                                    new OutputStreamWriter(
                                            new FileOutputStream(
                                                    "./UID_Group_Da_Sua_Bai_Cho_Chia_Se_Link_Shoppe.txt", true),
                                            StandardCharsets.UTF_8))) {

                                writer.println(uid + " | " + IDPostPending);

                                writer.flush();

                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (Exception e) {
                        continue;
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
            Runnable worker = new Auto_Sua_Bai_Cho_Gan_Link_Shoppe(cookies.get(i),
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

    // llặp đến khi gặp page = false
    public static String getAllIDPendingPost(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        String dataID = "";

        String IDAndPageInfo = getIDPendingPostAndPageInfo(httpClient, uidGroup, uidUser, cookie, userAgent, fb_dtsg,
                jazoest, "");
        if (IDAndPageInfo != "") {
            while (true) {
                String cursor = IDAndPageInfo.split("\\|\\|")[1].split("\\|")[0];

                dataID += IDAndPageInfo.split("\\|\\|")[0] + "|";
                if (IDAndPageInfo.contains("false")) {
                    break;
                }
                IDAndPageInfo = getIDPendingPostAndPageInfo(httpClient, uidGroup, uidUser, cookie, userAgent, fb_dtsg,
                        jazoest, cursor);

            }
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
        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=2a&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG=&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=ComposerStoryEditMutation&variables={\"input\":{\"composer_entry_point\":\"inline_composer\",\"composer_source_surface\":\"group\",\"composer_type\":\"edit\",\"logging\":{\"composer_session_id\":\"\"},\"story_id\":\"STORY_IDD\",\"message\":{\"ranges\":[],\"text\":\"CONTENT\"},\"with_tags_ids\":[],\"inline_activities\":[],\"text_format_preset_id\":\"0\",\"attachments\":[{\"link\":{\"share_scrape_data\":\"{\"share_type\":22,\"share_params\":[IDSHAREPOST]}\"}}],\"editable_post_feature_capabilities\":[\"CONTAINED_LINK\",\"CONTAINED_MEDIA\",\"POLL\"],\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"feedLocation\":\"GROUP\",\"feedbackSource\":1,\"focusCommentID\":null,\"scale\":1,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"group_scheduled_queue\",\"useDefaultActor\":false,\"isGroupViewerContent\":false,\"isSocialLearning\":false,\"isWorkDraftFor\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__CometFeedStoryDynamicResolutionPhotoAttachmentRenderer_experimentWidthrelayprovider\":500,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__CometIsReplyPagerDisabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":true,\"__relay_internal__pv__CometFeedPYMKHScrollInitialPaginationCountrelayprovider\":10,\"__relay_internal__pv__FBReelsIFUTileContent_reelsIFUPlayOnHoverrelayprovider\":false,\"__relay_internal__pv__EventCometCardImage_prefetchEventImagerelayprovider\":false}&server_timestamps=true&doc_id=9649047038491269";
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

    // lấy nội dung nhúng trong shopee
    public static String getLinkShoppe(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String linkShoppe)
            throws ClientProtocolException, IOException {

        // String noidung = URLEncoder.encode(content, "UTF-8");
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
        httpPost.setHeader("x-asbd-id", "359341");
        httpPost.setHeader("x-fb-friendly-name", "ComposerLinkAttachmentPreviewQuery");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=1r&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=jazoest&__spin_b=trunk&__crn=comet.fbweb.CometGroupAdminScheduledPostsRoute&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=ComposerLinkAttachmentPreviewQuery&variables={\"feedLocation\":\"FEED_COMPOSER\",\"focusCommentID\":null,\"goodwillCampaignId\":\"\",\"goodwillCampaignMediaIds\":[],\"goodwillContentType\":null,\"params\":{\"url\":\"LINKSHOPPE\"},\"privacySelectorRenderLocation\":\"COMET_COMPOSER\",\"renderLocation\":\"composer_preview\",\"parentStoryID\":null,\"scale\":1,\"useDefaultActor\":false,\"shouldIncludeStoryAttachment\":false,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__CometUFICommentAvatarStickerAnimatedImagerelayprovider\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__FBReels_enable_view_dubbed_audio_type_gkrelayprovider\":false,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true}&server_timestamps=true&doc_id=24757949097144697";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("LINKSHOPPE", linkShoppe);
        // requestBody = requestBody.replace("CONTENT", noidung);
        // requestBody = requestBody.replace("STORY_IDD", storyID);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        String link_preview = "";

        if (responseBody.contains("feed_comet_composer")) {
            JSONObject jsonObject = new JSONObject(responseBody);

            JSONObject data = jsonObject.getJSONObject("data");

            link_preview = data.getJSONObject("link_preview").get("share_scrape_data").toString();
        }

        return link_preview;
    }

    // Sửa bài viết đang chờ đăng chèn link shoppe
    public static String editBaiVietChoChiaSeLinkShoppe(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String storyID, String content, String linkShopeePreview)

            throws ClientProtocolException, IOException {
        linkShopeePreview = escapeForJava(linkShopeePreview);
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
        httpPost.setHeader("x-asbd-id", "359341");
        httpPost.setHeader("x-fb-friendly-name", "ComposerStoryEditMutation");

        String requestBody2 = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=22&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&__crn=comet.fbweb.CometGroupAdminScheduledPostsRoute&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=ComposerStoryEditMutation&variables={\"input\":{\"composer_entry_point\":\"inline_composer\",\"composer_source_surface\":\"group\",\"composer_type\":\"edit\",\"logging\":{\"composer_session_id\":\"\"},\"story_id\":\"STORY_IDD\",\"with_tags_ids\":[],\"inline_activities\":[],\"text_format_preset_id\":\"0\",\"group_flair\":{\"flair_id\":null},\"message\":{\"ranges\":[],\"text\":\"CONTENTT\"},\"attachments\":[{\"link\":{\"share_scrape_data\":\"DATASHOPPE\"}}],\"composed_text\":{\"block_data\":[\"{}\"],\"block_depths\":[0],\"block_types\":[0],\"blocks\":[\"CONTENTT\"],\"entities\":[\"[]\"],\"entity_map\":\"{}\",\"inline_styles\":[\"[]\"]},\"editable_post_feature_capabilities\":[\"CONTAINED_LINK\",\"CONTAINED_MEDIA\",\"POLL\"],\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"feedLocation\":\"GROUP\",\"feedbackSource\":1,\"focusCommentID\":null,\"scale\":1,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"group_scheduled_queue\",\"useDefaultActor\":false,\"isGroupViewerContent\":false,\"isSocialLearning\":false,\"isWorkDraftFor\":false,\"__relay_internal__pv__CometUFICommentAvatarStickerAnimatedImagerelayprovider\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__FeedDeepDiveTopicPillThreadViewEnabledrelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":true,\"__relay_internal__pv__FBReels_enable_view_dubbed_audio_type_gkrelayprovider\":false,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__CometUFI_dedicated_comment_routable_dialog_gkrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__FBReelsIFUTileContent_reelsIFUPlayOnHoverrelayprovider\":true}&server_timestamps=true&doc_id=31030547109922316";
        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=22&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&__crn=comet.fbweb.CometGroupAdminScheduledPostsRoute&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=ComposerStoryEditMutation&variables={\"input\":{\"composer_entry_point\":\"inline_composer\",\"composer_source_surface\":\"group\",\"composer_type\":\"edit\",\"logging\":{\"composer_session_id\":\"\"},\"story_id\":\"STORY_IDD\",\"with_tags_ids\":[],\"inline_activities\":[],\"text_format_preset_id\":\"0\",\"group_flair\":{\"flair_id\":null},\"message\":{\"ranges\":[],\"text\":\"CONTENTT\"},\"attachments\":[{\"link\":{\"share_scrape_data\":\"{\\\"share_type\\\":100,\\\"share_params\\\":{\\\"urlInfo\\\":{\\\"canonical\\\":\\\"https:\\\\/\\\\/s.shopee.ph\\\\/30eJfrQQVh\\\",\\\"final\\\":\\\"https:\\\\/\\\\/s.shopee.ph\\\\/30eJfrQQVh\\\",\\\"user\\\":\\\"https:\\\\/\\\\/s.shopee.ph\\\\/30eJfrQQVh\\\",\\\"fb_normalized\\\":\\\"https:\\\\/\\\\/s.shopee.ph\\\\/30eJfrQQVh\\\"},\\\"favicon\\\":\\\"https:\\\\/\\\\/s.shopee.ph\\\\/favicon.ico\\\",\\\"iframe\\\":[],\\\"title\\\":\\\"[BUY 1 TAKE 1] You Glow Babe Beauty White Soap 5pcs Per Pack 70g 10x Whitening Micro Peeling | Shopee Philippines\\\",\\\"summary\\\":\\\"Buy [BUY 1 TAKE 1] You Glow Babe Beauty White Soap 5pcs Per Pack 70g 10x Whitening Micro Peeling online today! Say hello to radiant, even-toned skin with our Beauty White Soap! \\\\ud83e\\\\uddfc\\\\ud83d\\\\udc95 Infused with Sea Buckthorn, Snail Extract, and Niacinamide, this soap helps to lighten dull, uneven skin and moist...\\\",\\\"images_sorted_by_dom\\\":[],\\\"ranked_images\\\":{\\\"images\\\":[\\\"https:\\\\/\\\\/down-ph.img.susercontent.com\\\\/file\\\\/promo-dim-010095a50032ada22ec433bf02f6962f3bd4\\\"],\\\"parsed_image_urls\\\":{\\\"og_images\\\":[\\\"https:\\\\/\\\\/down-ph.img.susercontent.com\\\\/file\\\\/promo-dim-010095a50032ada22ec433bf02f6962f3bd4\\\"],\\\"dom_images\\\":[],\\\"image_sources\\\":[],\\\"thumbnails\\\":[]},\\\"ranking_model_version\\\":0,\\\"default\\\":true,\\\"specified_og\\\":false},\\\"medium\\\":104,\\\"url\\\":\\\"https:\\\\/\\\\/s.shopee.ph\\\\/30eJfrQQVh\\\",\\\"global_share_id\\\":24801490849463523,\\\"video\\\":[],\\\"music\\\":[],\\\"asset_3d_infos\\\":[],\\\"extra\\\":{\\\"src\\\":\\\"\\\",\\\"title\\\":\\\"\\\",\\\"artist\\\":\\\"\\\",\\\"album\\\":\\\"\\\",\\\"type\\\":\\\"\\\"},\\\"amp_url\\\":\\\"\\\",\\\"url_scrape_id\\\":\\\"24185498831149635\\\",\\\"hmac\\\":\\\"AbyXJ5YbILNeFO-8g9UwLvL_o8U\\\",\\\"locale\\\":null,\\\"external_img\\\":\\\"{\\\\\\\"src\\\\\\\":\\\\\\\"https:\\\\\\\\\\\\/\\\\\\\\\\\\/down-ph.img.susercontent.com\\\\\\\\\\\\/file\\\\\\\\\\\\/promo-dim-010095a50032ada22ec433bf02f6962f3bd4\\\\\\\",\\\\\\\"width\\\\\\\":1125,\\\\\\\"height\\\\\\\":590}\\\"}}\"}}],\"composed_text\":{\"block_data\":[\"{}\"],\"block_depths\":[0],\"block_types\":[0],\"blocks\":[\"CONTENTT\"],\"entities\":[\"[]\"],\"entity_map\":\"{}\",\"inline_styles\":[\"[]\"]},\"editable_post_feature_capabilities\":[\"CONTAINED_LINK\",\"CONTAINED_MEDIA\",\"POLL\"],\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"feedLocation\":\"GROUP\",\"feedbackSource\":1,\"focusCommentID\":null,\"scale\":1,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"group_scheduled_queue\",\"useDefaultActor\":false,\"isGroupViewerContent\":false,\"isSocialLearning\":false,\"isWorkDraftFor\":false,\"__relay_internal__pv__CometUFICommentAvatarStickerAnimatedImagerelayprovider\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__FeedDeepDiveTopicPillThreadViewEnabledrelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":true,\"__relay_internal__pv__FBReels_enable_view_dubbed_audio_type_gkrelayprovider\":false,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__CometUFI_dedicated_comment_routable_dialog_gkrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__FBReelsIFUTileContent_reelsIFUPlayOnHoverrelayprovider\":true}&server_timestamps=true&doc_id=31030547109922316";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("DATASHOPPE", linkShopeePreview);
        requestBody = requestBody.replace("CONTENTT", noidung);
        requestBody = requestBody.replace("STORY_IDD", storyID);

        System.out.println("==============");
        System.out.println(linkShopeePreview);

        System.out.println("==============");

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        // if (responseBody.contains("story_edit\":{\"story")) {
        // return "true";
        // }

        return linkShopeePreview;
    }

    // Esacpe string chèn vào reuqe
    public static String escapeForJava(String input) {
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            switch (c) {
                case '\"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                default:
                    if (c < 32 || c > 126) {
                        // escape ký tự unicode không in được
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
