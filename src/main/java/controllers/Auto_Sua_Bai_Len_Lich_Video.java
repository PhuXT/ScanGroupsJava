// Leen bai hen gio su dung anh

package controllers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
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

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.apache.http.entity.mime.HttpMultipartMode;
// import org.apache.http.util.ExceptionUtils;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.entity.mime.content.StringBody;
import org.json.JSONArray;
import org.json.JSONObject;

import controllers.Cons.untils.until;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;

public class Auto_Sua_Bai_Len_Lich_Video implements Runnable {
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

    public Auto_Sua_Bai_Len_Lich_Video(String cookie, String proxy, String listUIDNoAdmins,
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
            }

            jazoest = mapInforDTSG.get("jazoest");
            jazoest = jazoest.split("\"")[0];
            fb_dtsg = mapInforDTSG.get("fb_dtsg");

            until.randomSleep(3000, 5000);
            Set<String> myGroups = null;
            if (this.cookie.split("\\|").length == 3) {
                myGroups = until.getGroupsJoinedSortByDate(httpClient, cookieUser,
                        userAgent, uidUser, 800, fb_dtsg, jazoest);
            } else {
                myGroups = getUIDMyGroups(httpClient, cookieUser, userAgent, uidUser,
                        fb_dtsg, jazoest);

            }

            // TODO:get
            // String fileSize = getFileSize("C:\\Users\\love\\Pictures\\Quần
            // áo\\2585040.mp4");
            // System.out.println(fileSize);
            // String IDVideo = getIDVideoUpload(httpClient, statusUnarchiveGroup, uidUser,
            // cookieUser,
            // userAgent, fb_dtsg, jazoest,
            // fileSize);
            // until.randomSleep(1000, 3000);
            // buoc2UploadVideo(httpClient, statusUnarchiveGroup, uidUser, cookieUser,
            // userAgent, fb_dtsg, jazoest,
            // fileSize);
            // until.randomSleep(1000, 3000);

            // UzpfSTYxNTc2OTg0OTM0MTY2OlZLOjE0NzE5NjU1OTQyMTY4NTA=,
            // UzpfSTYxNTc2OTg0OTM0MTY2OlZLOjE0NzE5NjU4MTQyMTY4Mjg=,
            // UzpfSTYxNTc2OTg0OTM0MTY2OlZLOjE0NzE5NjYwNjQyMTY4MDM=,
            // UzpfSTYxNTc2OTg0OTM0MTY2OlZLOjE0NzE5NjYyNTc1NTAxMTc=

            // video id 1240631124513780 1463755637982991 1098087788835962

            guiVideo(httpClient, "1097450555642407", uidUser, cookieUser, userAgent, fb_dtsg, jazoest,
                    "1280730453620488",
                    "C:\\Users\\love\\Pictures\\Quần áo\\Quần kẻ\\4953033.mp4");

            System.out.println("cahy den day");
            until.randomSleep(5000, 30000);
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
            String comamdIDPost = "";
            String time = ContainsVariable.time;

            // Phần chỉ có trong set1
            Set<String> onlyInSet1 = new HashSet<>(myGroups);
            onlyInSet1.removeAll(uidGroupChecked);
            System.out.println(onlyInSet1.size());
            // ===================

            for (String uid : onlyInSet1) {
                int countPost = 0;
                comamdIDPost = "";
                comamdIDPost = getCommandIDPostPendingPost(httpClient, uid, uidUser, cookieUser,
                        userAgent, fb_dtsg, jazoest);

                int countPostEdit = 0;
                for (int i = 1; i <= 4; i++) {
                    time = addHours(time, 5);

                    Random rand = new Random();
                    String randomUIDPost = this.UIDPost.get(rand.nextInt(this.UIDPost.size()));
                    if (randomUIDPost.split("\\|").length > 2) {

                    }
                    String[] listContentAndImgURL = randomUIDPost.split("\\|");
                    String content = randomUIDPost.split("\\|")[0];
                    ArrayList<String> listURL = new ArrayList<>();
                    for (int a = 1; a < listContentAndImgURL.length; a++) {
                        System.out.println(listContentAndImgURL[a]);
                        listURL.add(listContentAndImgURL[a]);
                    }
                    System.out.println(listURL.size() + " so anh");
                    ArrayList<String> listIDImageUploaded = new ArrayList<>();
                    for (String URL : listURL) {
                        String imgID = editImgPending(httpClient, uidUser, cookieUser, userAgent, fb_dtsg, jazoest,
                                URL);
                        listIDImageUploaded.add(imgID);
                        until.randomSleep(2000, 5000);
                        System.out.println(imgID + " ID anh");
                    }
                    System.out.println(listIDImageUploaded + "id anh da upload");

                    until.randomSleep(2000, 5000);
                    String IDPost = getIDPost(httpClient, uid, uidUser, cookieUser, userAgent, fb_dtsg, jazoest,
                            content, listIDImageUploaded);
                    until.randomSleep(2000, 5000);

                    String statusAUTO = len_Lich_Bai_Viet(httpClient, uid, uidUser, cookieUser,
                            userAgent, fb_dtsg,
                            jazoest, comamdIDPost.split("\\|")[1], comamdIDPost.split("\\|")[0], IDPost, time);
                    System.out.println(statusAUTO);

                    until.randomSleep(3000, 5000);
                    ++countPost;

                }
                if (countPost == 4) {
                    synchronized (fileWriteLock) {
                        try (PrintWriter writer = new PrintWriter(
                                new OutputStreamWriter(
                                        new FileOutputStream(
                                                "./UID_Group_Da_Len_Lich_Bai_Viet_AUTO.txt", true),
                                        StandardCharsets.UTF_8))) {

                            writer.println(uidUser + "|" + uid);
                            writer.flush();

                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    // Main --------------------------
    public static void main(String[] args) throws IOException {
        String fileCookie = "./CookiesClaimAdmin.txt";
        String listUIDSharePost = "./UID_IMG_And_Content_Len_Lich.txt";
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
            Runnable worker = new Auto_Sua_Bai_Len_Lich_Video(cookies.get(i),
                    proxies.get(randomIndexPRoxy),
                    listStringUIDGroups, listFullInforCookiePage, listUIDPostShare);
            executor.execute(worker);
        }

        executor.shutdown();
        while (!executor.isTerminated()) {
        }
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
                try {
                    JSONObject jsonObject = new JSONObject(htmlContent);
                    JSONObject groupsTab = jsonObject.getJSONObject("data").getJSONObject("viewer")
                            .getJSONObject("groups_tab");
                    JSONObject tabGroupsList = groupsTab.getJSONObject("tab_groups_list");
                    JSONArray edges = tabGroupsList.getJSONArray("edges");
                    if (edges.length() == 0) {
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
                    e.printStackTrace();
                }
            }

        }
        if (statusCode != 200) {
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

    // Đăng ảnh lên post pending
    public static String editImgPending(HttpClient httpClient, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String fileName)
            throws ClientProtocolException, IOException {

        String urlClaimGroups = "https://upload.facebook.com/ajax/react_composer/attachments/photo/upload?av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=u&dpr=1&__ccg=EXCELLENT&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&qpl_active_flow_ids=25305590";
        urlClaimGroups = urlClaimGroups.replace("UIDUSER", uidUser);
        urlClaimGroups = urlClaimGroups.replace("FBJAZOEST", jazoest);
        urlClaimGroups = urlClaimGroups.replace("FBDTSG", fb_dtsg);
        System.out.println(urlClaimGroups);

        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("accept", "*/*");
        httpPost.setHeader("accept-language", "en-US,en;q=0.9");
        httpPost.setHeader("origin", "https://www.facebook.com");
        httpPost.setHeader("priority", "u=1, i");
        httpPost.setHeader("referer", "https://www.facebook.com/");
        httpPost.setHeader("sec-ch-ua",
                "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
        httpPost.setHeader("sec-ch-ua-mobile", "?0");
        httpPost.setHeader("sec-ch-ua-platform", "\"Windows\"");
        httpPost.setHeader("sec-fetch-dest", "empty");
        httpPost.setHeader("sec-fetch-mode", "cors");
        httpPost.setHeader("sec-fetch-site", "same-site");
        httpPost.setHeader("user-agent", userAgent);

        File file = new File(fileName);
        MultipartEntityBuilder builder = MultipartEntityBuilder.create();
        builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

        builder.addTextBody("source", "8", ContentType.TEXT_PLAIN);
        builder.addTextBody("profile_id", uidUser, ContentType.TEXT_PLAIN);
        builder.addTextBody("waterfallxapp", "comet", ContentType.TEXT_PLAIN);
        builder.addTextBody("upload_id", "jsc_c_4", ContentType.TEXT_PLAIN);

        builder.addBinaryBody(
                "farr",
                file,
                ContentType.APPLICATION_OCTET_STREAM,
                file.getName());
        httpPost.setEntity(builder.build());
        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        String key = "\"photoID\":\"";
        String photoId = "";
        int index = responseBody.indexOf(key);
        if (index != -1) {
            int start = index + key.length();
            int end = responseBody.indexOf("\"", start);
            if (end != -1) {
                photoId = responseBody.substring(start, end);
                System.out.println("photoID: " + photoId);
            } else {
                System.out.println("Không tìm thấy dấu \" kết thúc.");
            }
        } else {
            System.out.println("Không tìm thấy photoID.");
        }

        return photoId;
    }

    // Lấy danh sách bài viết có trong danh sách hỗ trợ quản trị, cả
    // admin khác
    public static ArrayList<String> getIDAutomationPost(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest)
            throws ClientProtocolException, IOException {
        ArrayList<String> listStoryId = new ArrayList<>();

        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com";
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
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometAAV5RootGroupsContainerQuery");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=16&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5RootGroupsContainerQuery&variables={\"automationTargetID\":\"UIDGROUPP\",\"expandedCategory\":null,\"scale\":1,\"timeFilter\":\"TODAY\"}&server_timestamps=true&doc_id=29544942948484765";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("UIDGROUPP", uidGroup);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        // =====================
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(
                                "./temp.txt", true),
                        StandardCharsets.UTF_8))) {

            writer.println(responseBody);
            writer.flush();

        } catch (IOException e) {
            e.printStackTrace();
        }
        // ======================

        if (responseBody.contains("expanded_categories")) {
            JSONObject jsonObject = new JSONObject(responseBody);

            JSONObject data = jsonObject.getJSONObject("data");

            JSONArray command_sequence_sets = data.getJSONObject("automation_assistant_home")
                    .getJSONArray("command_sequence_sets");

            for (int i = 0; i < command_sequence_sets.length(); i++) {
                if (command_sequence_sets.getJSONObject(i).toString().contains("CREATE_POSTS")) {
                    JSONArray command_sequences = command_sequence_sets.getJSONObject(i)
                            .getJSONArray("command_sequences");
                    for (int j = 0; j < command_sequences.length(); j++) {
                        if (command_sequences.getJSONObject(j).toString().contains("SCHEDULE_RECURRING_PROMPTS")) {
                            JSONArray commands = command_sequences.getJSONObject(j).getJSONArray("commands");
                            for (int k = 0; k < command_sequences.length(); k++) {
                                try {
                                    JSONArray conditions = commands.getJSONObject(k).getJSONArray("conditions");
                                    for (int f = 0; f < conditions.length(); f++) {
                                        if (conditions.getJSONObject(f).toString().contains(uidUser)) {
                                            String story_id = conditions.getJSONObject(f).getJSONObject("baseRenderer")
                                                    .getJSONArray("content").getJSONObject(0).get("story_id")
                                                    .toString();
                                            listStoryId.add(story_id);
                                        }
                                    }
                                } catch (Exception e) {
                                }
                            }
                            System.out.println("vao day roi ne");
                        }
                    }
                }

            }

        }
        System.out.println(uidGroup + " list id post " + listStoryId);

        return listStoryId;
    }

    // tra ve id post sau khi set tu dong
    public static String getIDPost(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String content, ArrayList<String> listImgID)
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
        httpPost.setHeader("x-asbd-id", "359341");
        httpPost.setHeader("x-fb-friendly-name", "ComposerStoryCreateMutation");

        String requestBody2 = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=1j&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&__crn=comet.fbweb.GroupsCometAdminAssistantRoute&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=ComposerStoryCreateMutation&variables={\"input\":{\"composer_entry_point\":\"admin_assist_content_creation\",\"composer_source_surface\":\"group\",\"composer_type\":\"group\",\"logging\":{\"composer_session_id\":\"\"},\"source\":\"WWW\",\"message\":{\"ranges\":[],\"text\":\"CONTENTTTTT\"},\"with_tags_ids\":null,\"inline_activities\":[],\"text_format_preset_id\":\"0\",\"automation_assist_preview_post_metadata\":{\"action_type\":\"SCHEDULE_RECURRING_PROMPT\"},\"unpublished_content_data\":{\"scheduled_publish_time\":null,\"unpublished_content_type\":\"DRAFT\"},\"attachments\":[IMGTEXTTTT],\"composed_text\":{\"block_data\":[\"{}\",\"{}\"],\"block_depths\":[0,0],\"block_types\":[0,0],\"blocks\":[\"Tesst hihi \",\"tesst hihi\"],\"entities\":[\"[]\",\"[]\"],\"entity_map\":\"{}\",\"inline_styles\":[\"[]\",\"[]\"]},\"navigation_data\":{\"attribution_id_v2\":\"GroupsCometAAV5Root.react,comet.groups.admin_assistant,via_cold_start,1749729961852,562446,,,\"},\"tracking\":[null],\"event_share_metadata\":{\"surface\":\"newsfeed\"},\"audience\":{\"to_id\":\"UIDGROUPPPP\"},\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"feedLocation\":\"ADMIN_ASSIST_CONTENT_CREATION\",\"feedbackSource\":0,\"focusCommentID\":null,\"gridMediaWidth\":null,\"groupID\":null,\"scale\":1,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"checkPhotosToReelsUpsellEligibility\":false,\"renderLocation\":\"group_admin_assist_preview\",\"useDefaultActor\":false,\"inviteShortLinkKey\":null,\"isFeed\":false,\"isFundraiser\":false,\"isFunFactPost\":false,\"isGroup\":false,\"isEvent\":false,\"isTimeline\":false,\"isSocialLearning\":false,\"isPageNewsFeed\":false,\"isProfileReviews\":false,\"isWorkSharedDraft\":false,\"hashtag\":null,\"canUserManageOffers\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":true,\"__relay_internal__pv__CometUFI_dedicated_comment_routable_dialog_gkrelayprovider\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__FBReelsIFUTileContent_reelsIFUPlayOnHoverrelayprovider\":true,\"__relay_internal__pv__GHLShouldChangeSponsoredAuctionDistanceFieldNamerelayprovider\":true}&server_timestamps=true&doc_id=10089260721139669";
        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=z&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&__crn=comet.fbweb.GroupsCometAdminAssistantRoute&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=ComposerStoryCreateMutation&variables={\"input\":{\"composer_entry_point\":\"admin_assist_content_creation\",\"composer_source_surface\":\"group\",\"composer_type\":\"group\",\"logging\":{\"composer_session_id\":\"a35eb241-1425-4bd7-8367-e54d467571f6\"},\"source\":\"WWW\",\"message\":{\"ranges\":[],\"text\":\"CONTENTTTTT\"},\"with_tags_ids\":null,\"inline_activities\":[],\"text_format_preset_id\":\"0\",\"automation_assist_preview_post_metadata\":{\"action_type\":\"SCHEDULE_RECURRING_PROMPT\"},\"unpublished_content_data\":{\"scheduled_publish_time\":null,\"unpublished_content_type\":\"DRAFT\"},\"attachments\":[IMGTEXTTTT],\"composed_text\":{\"block_data\":[\"{}\"],\"block_depths\":[0],\"block_types\":[0],\"blocks\":[\"CONTENTTTTT\"],\"entities\":[\"[]\"],\"entity_map\":\"{}\",\"inline_styles\":[\"[]\"]},\"navigation_data\":{\"attribution_id_v2\":\"GroupsCometAAV5Root.react,comet.groups.admin_assistant,via_cold_start,1749747306456,500600,,,\"},\"tracking\":[null],\"event_share_metadata\":{\"surface\":\"newsfeed\"},\"audience\":{\"to_id\":\"UIDGROUPPPP\"},\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"feedLocation\":\"ADMIN_ASSIST_CONTENT_CREATION\",\"feedbackSource\":0,\"focusCommentID\":null,\"gridMediaWidth\":null,\"groupID\":null,\"scale\":1,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"checkPhotosToReelsUpsellEligibility\":false,\"renderLocation\":\"group_admin_assist_preview\",\"useDefaultActor\":false,\"inviteShortLinkKey\":null,\"isFeed\":false,\"isFundraiser\":false,\"isFunFactPost\":false,\"isGroup\":false,\"isEvent\":false,\"isTimeline\":false,\"isSocialLearning\":false,\"isPageNewsFeed\":false,\"isProfileReviews\":false,\"isWorkSharedDraft\":false,\"hashtag\":null,\"canUserManageOffers\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":true,\"__relay_internal__pv__CometUFI_dedicated_comment_routable_dialog_gkrelayprovider\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__FBReels_deprecate_short_form_video_context_gkrelayprovider\":true,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__WorkCometIsEmployeeGKProviderrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__FBReelsIFUTileContent_reelsIFUPlayOnHoverrelayprovider\":true,\"__relay_internal__pv__GHLShouldChangeSponsoredAuctionDistanceFieldNamerelayprovider\":true}&server_timestamps=true&doc_id=10089260721139669";

        String imgText = "";
        for (String idImg : listImgID) {
            String baseText = "{\"photo\":{\"id\":\"IDD\"}}";
            baseText = baseText.replace("IDD", idImg);
            imgText += baseText + ",";

            // {"photo":{"id":"122100975254905510"}},{"photo":{"id":"122100978572905510"}}
        }
        if (imgText.endsWith(",")) {
            imgText = imgText.substring(0, imgText.length() - 1);
        }
        // imgText = listImgID.get(0);
        // System.out.println(imgText);
        System.out.println(" TEXTTTTTTT  " + imgText);
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("IMGTEXTTTT", imgText);
        requestBody = requestBody.replace("UIDGROUPPPP", uidGroup);

        requestBody = requestBody.replace("CONTENTTTTT", noidung);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        String postId = "";

        postId = responseBody.split("/permalink/")[1].split("/")[0];
        System.out.println(postId);

        return postId;

    }

    // set thoi gian cho post
    public static String len_Lich_Bai_Viet(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commandID, String sequenceID, String IDPost, String time)
            throws ClientProtocolException, IOException {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1); // Lùi 1 ngày

        String yesterday = formatter.format(calendar.getTime());
        System.out.println("hom qua: " + yesterday + " uid nhom " + uidGroup);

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

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=1e&dpr=1&__ccg=EXCELLENT&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&__crn=comet.fbweb.GroupsCometAdminAssistantRoute&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"SCHEDULE_RECURRING_PROMPT\",\"automation_target_id\":\"UIDGROUPP\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEID\",\"condition_object\":{\"actions\":null,\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"STRING\",\"string_input\":\"DTSTART;TZID=Asia/Saigon:TIMEE\\nRRULE:FREQ=DAILY\"},\"condition_type\":\"CONTENT_SCHEDULE_RECURRING_PROMPT\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":[{\"auto_comment_types\":[],\"post_id\":\"IDPOSST\"}],\"selected_chats_ids\":null,\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"3\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=9980943218640197";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("UIDGROUPP", uidGroup);
        requestBody = requestBody.replace("IDPOSST", IDPost);

        requestBody = requestBody.replace("COMMANDIDD", commandID);

        requestBody = requestBody.replace("SEQUENCEID", sequenceID);
        requestBody = requestBody.replace("TIMEE", timeFormat);

        MultipartEntityBuilder builder = MultipartEntityBuilder.create();
        builder.setCharset(StandardCharsets.UTF_8);
        builder.addPart("fb_dtsg", new StringBody(fb_dtsg, ContentType.TEXT_PLAIN));
        builder.addPart("fb_dtsg", new StringBody(fb_dtsg, ContentType.TEXT_PLAIN));
        builder.addPart("jazoest", new StringBody(jazoest, ContentType.TEXT_PLAIN));

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        if (responseBody.contains("condition_count")) {
            return "true";
        }

        return "false";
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

    public static String addHours(String hourStr, int addHours) {
        // Chuyển đổi chuỗi giờ thành số nguyên
        int hour = Integer.parseInt(hourStr);

        // Cộng thêm số giờ và lấy phần dư để đảm bảo trong khoảng 0-23
        int newHour = (hour + addHours) % 24;

        // Định dạng lại kết quả thành chuỗi có 2 chữ số
        return String.format("%02d", newHour);
    }

    // gui video len server
    public static String guiVideo(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String IDVideo, String videoPatch)
            throws ClientProtocolException, IOException {

        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[16]; // 16 bytes = 128 bits
        random.nextBytes(bytes);

        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b)); // chuyển thành hex
        }
        String randomtempIDVideo = sb.toString();

        File file = new File(videoPatch);
        byte[] videoBytes = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.read(videoBytes);
        }

        int startOffset = 0;
        int endOffset = videoBytes.length;
        System.out.println("END Offset: " + endOffset);

        String urlClaimGroups = "https://rupload-hkg4-1.up.facebook.com/fb_video/VIDEOTEMP_ID-0-END_OFFSET?__aaid=0&__user=UIDUSER&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FB_DTSGG&jazoest=JAZOESTT&__spin_b=trunk&__crn=comet.fbweb.GroupsCometAdminAssistantRoute";
        urlClaimGroups = urlClaimGroups.replace("VIDEOTEMP_ID", "d3f4a61b9c8e5f2d7369a7c134e6d90b");
        urlClaimGroups = urlClaimGroups.replace("END_OFFSET", endOffset + "");

        urlClaimGroups = urlClaimGroups.replace("UIDUSER", uidUser);
        urlClaimGroups = urlClaimGroups.replace("FB_DTSGG", fb_dtsg);
        urlClaimGroups = urlClaimGroups.replace("JAZOESTT", jazoest);

        System.out.println(urlClaimGroups);

        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.addHeader("accept", "*/*");
        httpPost.addHeader("accept-language", "en-US,en;q=0.9");
        // httpPost.addHeader("composer_session_id",
        // "4e98ccc7-2589-4efc-b54b-740cd80fca97");
        // httpPost.addHeader("cookie", "locale=en_US; sb=fJUeZlj5aX...");
        httpPost.addHeader("end_offset", endOffset + "");
        httpPost.addHeader("id", "undefined");
        httpPost.addHeader("offset", "0");
        httpPost.addHeader("origin", "https://www.facebook.com");
        httpPost.addHeader("priority", "u=1, i");
        httpPost.addHeader("product_media_id", IDVideo);
        httpPost.addHeader("referer", "https://www.facebook.com/");
        httpPost.addHeader("sec-ch-ua",
                "\"Chromium\";v=\"136\", \"Google Chrome\";v=\"136\", \"Not.A/Brand\";v=\"99\"");
        httpPost.addHeader("sec-ch-ua-mobile", "?0");
        httpPost.addHeader("sec-ch-ua-platform", "\"Windows\"");
        httpPost.addHeader("sec-fetch-dest", "empty");
        httpPost.addHeader("sec-fetch-mode", "cors");
        httpPost.addHeader("sec-fetch-site", "same-site");
        httpPost.addHeader("start_offset", "0");
        httpPost.addHeader("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 ...");
        httpPost.addHeader("x-entity-length", endOffset + "");
        httpPost.addHeader("x-entity-name", "undefined");
        httpPost.addHeader("x-entity-type", "application/octet-stream");
        httpPost.addHeader("x-total-asset-size", endOffset + "");

        httpPost.setEntity(new ByteArrayEntity(videoBytes));

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        System.out.println(responseBody);

        if (responseBody.contains("stream")) {
            System.out.println("chay vao day roi nhe, ok day");
            return "true";
        }

        return "false";
    }

    // khoi tao qua trinh upload, lay id video
    public static String getIDVideoUpload(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String fileSize)
            throws ClientProtocolException, IOException {

        String urlClaimGroups = "https://vupload-edge.facebook.com/ajax/video/upload/requests/start/?av=UIDUSERR&__a=1";
        urlClaimGroups = urlClaimGroups.replace("UIDUSERR", uidUser);

        HttpPost httpPost = new HttpPost(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.addHeader("accept", "*/*");
        httpPost.addHeader("accept-language", "en-US,en;q=0.9");
        httpPost.addHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.addHeader("cookie", cookie);
        httpPost.addHeader("origin", "https://www.facebook.com");
        httpPost.addHeader("priority", "u=1, i");
        httpPost.addHeader("referer", "https://www.facebook.com/");
        httpPost.addHeader("sec-ch-ua",
                "\"Chromium\";v=\"136\", \"Google Chrome\";v=\"136\", \"Not.A/Brand\";v=\"99\"");
        httpPost.addHeader("sec-ch-ua-mobile", "?0");
        httpPost.addHeader("sec-ch-ua-platform", "\"Windows\"");
        httpPost.addHeader("sec-fetch-dest", "empty");
        httpPost.addHeader("sec-fetch-mode", "cors");
        httpPost.addHeader("sec-fetch-site", "same-site");
        httpPost.addHeader("user-agent", userAgent);
        httpPost.addHeader("x_fb_video_waterfall_id", "7c16a691-e82d-4da6-8579-68d9f1aa08b7");

        String requestBody = "file_size=FILESIZZE&file_extension=mp4&target_id=UIDUSERR&source=composer&composer_dialog_version=&waterfall_id=7c16a691-e82d-4da6-8579-68d9f1aa08b7&composer_session_id=7c16a691-e82d-4da6-8579-68d9f1aa08b7&composer_entry_point_ref=group&composer_work_shared_draft_mode=&has_file_been_replaced=false&supports_chunking=true&supports_file_api=true&partition_start_offset=0&partition_end_offset=FILESIZZE&creator_product=2&spherical=false&video_publisher_action_source=&__aaid=0&__user=UIDUSERR&__a=1&__req=1j&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=JAOESST&__spin_b=trunk&__crn=comet.fbweb.GroupsCometAdminAssistantRoute";
        requestBody = requestBody.replace("FILESIZZE", fileSize);
        requestBody = requestBody.replace("UIDUSERR", uidUser);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("JAOESST", jazoest);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        System.out.println(responseBody);

        String startKey = "{\"video_id\":\"";
        String endKey = "\",\"start_offset\"";

        int startIndex = responseBody.indexOf(startKey);
        int endIndex = responseBody.indexOf(endKey);

        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            String videoId = responseBody.substring(startIndex + startKey.length(), endIndex);
            System.out.println("videoId " + videoId);
            return videoId;
        }

        return "";
    }

    // buoc 2 upload
    public static String buoc2UploadVideo(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String fileSize)
            throws ClientProtocolException, IOException {

        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[16]; // 16 bytes = 128 bits
        random.nextBytes(bytes);

        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b)); // chuyển thành hex
        }
        String randomtempIDVideo = sb.toString();

        String path = "C:\\Users\\love\\Pictures\\Quần áo\\1.mp4";
        File file = new File(path);
        byte[] videoBytes = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.read(videoBytes);
        }

        int startOffset = 0;
        int endOffset = videoBytes.length;

        String urlClaimGroups = "https://rupload-hkg4-1.up.facebook.com/fb_video/38822b9dce8a707f1faeb19b03f74981-0-FILESIZEE?__aaid=0&__user=UIDUSERR&__a=1&__req=1k&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg_ag=FBDTSG&jazoest=JAOESST&__spin_b=trunk&__crn=comet.fbweb.GroupsCometAdminAssistantRoute";
        urlClaimGroups = urlClaimGroups.replace("UIDUSERR", uidUser);
        urlClaimGroups = urlClaimGroups.replace("FILESIZEE", fileSize);
        urlClaimGroups = urlClaimGroups.replace("FBDTSG", fileSize);
        urlClaimGroups = urlClaimGroups.replace("JAOESST", fileSize);

        HttpGet httpPost = new HttpGet(urlClaimGroups);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.addHeader("accept", "*/*");
        httpPost.addHeader("accept-language", "en-US,en;q=0.9");
        httpPost.addHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.addHeader("cookie", cookie);
        httpPost.addHeader("origin", "https://www.facebook.com");
        httpPost.addHeader("priority", "u=1, i");
        httpPost.addHeader("referer", "https://www.facebook.com/");
        httpPost.addHeader("sec-ch-ua",
                "\"Chromium\";v=\"136\", \"Google Chrome\";v=\"136\", \"Not.A/Brand\";v=\"99\"");
        httpPost.addHeader("sec-ch-ua-mobile", "?0");
        httpPost.addHeader("sec-ch-ua-platform", "\"Windows\"");
        httpPost.addHeader("sec-fetch-dest", "empty");
        httpPost.addHeader("sec-fetch-mode", "cors");
        httpPost.addHeader("sec-fetch-site", "same-site");
        httpPost.addHeader("user-agent", userAgent);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        System.out.println(responseBody);

        return "";
    }

    public static String getFileSize(String filePath) {
        File file = new File(filePath);
        byte[] videoBytes = new byte[(int) file.length()];

        int endOffset = videoBytes.length;
        return endOffset + "";
    }

}
