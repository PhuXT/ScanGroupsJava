package controllers;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.EntityBuilder;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.checkerframework.checker.units.qual.g;
// import org.apache.http.util.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import controllers.Cons.untils.until;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;

public class RequestOutGroupsDB implements Runnable {
    private String cookie;
    private String proxy;
    private String listUIDNoAdmins;
    private ArrayList<String> UIDGroupsERRO;
    FileWriter fileWriter;
    public static int numberPageGetUID = ContainsVariable.numberPageGetUID;
    public static Set<String> setIndexWordsErrors = new HashSet<>();
    private static final Object fileWriteLock = new Object();
    private final MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");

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

    public RequestOutGroupsDB(String cookie, String proxy)
            throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
    }

    // Run ----------------------------
    @Override
    public void run() {
        String cookieUser = "";
        String userAgent = "";
        String threadName = Thread.currentThread().getName();
        String uidUser = "";
        String statusCheckAdmin;
        String statusJoinGroup;
        String lineCheck = "";

        try {
            Map<String, String> mapInfosAccount = until.getCookie(this.cookie);
            uidUser = mapInfosAccount.get("UID");
            cookieUser = mapInfosAccount.get("cookie");
            userAgent = mapInfosAccount.get("userAgent");
        } catch (IOException e) {
            until.logger(until.getUIDFromCookie(this.cookie) + "Loi lay mapInfosAccount" + "\n" + e.getMessage() + "\n"
                    + e.getStackTrace());
            e.printStackTrace();
        }

        HttpClient httpClient = null;
        httpClient = until.configHTTPClient(httpClient, proxy);
        Map<String, String> mapInforDTSG;
        String jazoest;
        String fb_dtsg;
        try {
            mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent, "https://mbasic.facebook.com");
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(5000, 10000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/profile.php");
                // System.out.println(uidUser + " Khong lay dc dtsg 1");

            }
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(5000, 10000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/groups/709664864591915");

            }

            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(5000, 10000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/messages");
                // System.out.println(uidUser + " Khong lay dc dtsg 2");

            }
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(1000, 2000);

                System.out.println(uidUser + " Khong lay dc dtsg 4");

                mapInforDTSG = until.getFBDTSG3(httpClient, cookie, userAgent,
                        "https://www.facebook.com/");

            }

            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");

            // Ngam trong facebook
            until.randomSleep(5000, 10000);
            MongoDatabase database = mongoClient.getDatabase("AccountAdmin");
            MongoCollection<org.bson.Document> collection = database.getCollection("Admin");
            // End Ngam

            // Set<String> setGroupsReCheck = new HashSet<>();
            // try {
            // setGroupsReCheck = until.loopGetUIDGroupsNonAdmins(httpClient, cookieUser,
            // userAgent, fb_dtsg, jazoest, uidUser);
            // if (setGroupsReCheck.contains("Admins")) {
            // }

            // } catch (Exception e) {
            // e.getMessage();
            // e.printStackTrace();
            // until.logger(
            // uidUser + " Loi lay setGroupsReCheck" + "\n" + e.getMessage() + "\n" +
            // e.getStackTrace());
            // Thread.sleep(6000);
            // setGroupsReCheck = until.loopGetUIDGroupsNonAdmins(httpClient, cookieUser,
            // userAgent, fb_dtsg, jazoest, uidUser);
            // } finally {
            // }

            // System.out.println(uidUser + " ReCheck " + setGroupsReCheck.size());
            // TODO: Lay list group database
            Document query = new Document("UID", uidUser);
            Document result = collection.find(query).first();
            ArrayList<String> listGroupsReCheck = (ArrayList<String>) result.getList("Groups", String.class);
            //
            for (String uidGroup : listGroupsReCheck) {
                String inforGroups = until.scanInforGroupGraphpAPI(httpClient, cookieUser, userAgent, uidGroup, uidUser,
                        fb_dtsg, jazoest);
                System.out.println(inforGroups);
                if (inforGroups.contains("Admins")) {
                    int adminCount = Integer.parseInt(inforGroups.split("\\|")[3].split(":")[1].trim());
                    if (adminCount > 0) {
                        until.randomSleep(3000, 6000);
                        System.out.println(adminCount);
                        String statusOutGroup = outGroup(httpClient, uidGroup, uidUser, cookieUser,
                                userAgent, fb_dtsg,
                                jazoest);
                        if (statusOutGroup.equals("true")) {
                            Document query2 = new Document("UID", uidUser.trim());
                            String elementToRemove = uidGroup;
                            Document update = new Document("$pull", new Document("Groups", elementToRemove));
                            collection.updateOne(query2, update);
                            until.randomSleep(ContainsVariable.minDelayOut, ContainsVariable.maxDelayOut);

                        }
                        if (statusOutGroup.equals("false")) {

                            statusOutGroup = outPrivateGroup(httpClient, uidGroup, uidUser, cookieUser, userAgent,
                                    fb_dtsg, jazoest) + " private";
                            Document query2 = new Document("UID", uidUser.trim());
                            String elementToRemove = uidGroup;
                            Document update = new Document("$pull", new Document("Groups", elementToRemove));
                            collection.updateOne(query2, update);
                            until.randomSleep(ContainsVariable.minDelayOut, ContainsVariable.maxDelayOut);

                        }
                        synchronized (fileWriteLock) {

                            try (PrintWriter writer = new PrintWriter(
                                    new OutputStreamWriter(
                                            new FileOutputStream(
                                                    "./GroupOuted.txt",
                                                    true),
                                            StandardCharsets.UTF_8))) {

                                writer.println(uidUser + " out group " + uidGroup + " " + statusOutGroup);
                                writer.flush();

                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
                until.randomSleep(300000, 700000);

            }
        } catch (Exception e) {

            System.out.println(uidUser + "|" + e.getMessage());
            e.printStackTrace();
            until.logger(
                    uidUser + " Loi lay chua xac dinh vi tri" + "\n" + e.getMessage() + "\n" + e.getStackTrace());
            try {
                PrintWriter printWriter = new PrintWriter(
                        new FileWriter(new File("./log.txt")));
                e.printStackTrace(printWriter);

            } catch (IOException e1) {
                e1.printStackTrace();
            }

        }
    }

    // Main --------------------------
    public static void main(String[] args) throws IOException, InterruptedException {
        String fileCookie = "./CookiesClaimAdmin.txt";
        String fileProxies = "./Proxies.txt";
        String fileUID = "./DataUIDNoAdmins.txt";
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestJoinAndClaimGroups);

        ArrayList<String> uidGroupsCheckedError = new ArrayList<>();

        for (int i = 0; i <= cookies.size() - 1; i++) {
            System.out.println(cookies.size());
            until.randomSleep(500, 2000);

            String listStringUIDGroups = "";

            Runnable worker = new RequestOutGroupsDB(cookies.get(i),
                    proxies.get(0));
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

    //
    public Set<String> getUIDGroupsJoined(HttpClient httpClient, String cookie, String userAgent, String uidUser,
            String fb_dtsg, String jazoest) throws ClientProtocolException, IOException, InterruptedException {
        String endCursor = "";
        Boolean hasNextPage = true;
        Set<String> setGroupsReCheck = new HashSet<>();
        String urlGetFBDTSG = "https://m.facebook.com/groups_browse/your_groups/";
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
            int startIndex = htmlContent.lastIndexOf("end_cursor:") + 12;
            int endIndex = htmlContent.indexOf(",has_next_page:", startIndex) - 1;
            endCursor = htmlContent.substring(startIndex, endIndex);
            int endIndexHasNextPage = htmlContent.indexOf("}},extensions:{i", endIndex);
            hasNextPage = Boolean.parseBoolean(htmlContent.substring(endIndex + 16, endIndexHasNextPage - 3));

            int startIndexNoAdminGroups = htmlContent.indexOf("nonAdminGroups") + 15;
            int endIndexOfNoAdminGroups = htmlContent.indexOf("extensions") - 1;
            String textContainUIDNoAdmins = htmlContent.substring(startIndexNoAdminGroups,
                    endIndexOfNoAdminGroups);

            try {
                JSONObject jsonObject = new JSONObject(textContainUIDNoAdmins);
                JSONObject groupsTab = jsonObject.getJSONObject("groups_tab");
                JSONObject tabGroupsList = groupsTab.getJSONObject("tab_groups_list");
                JSONArray edges = tabGroupsList.getJSONArray("edges");
                for (int i = 0; i < edges.length(); i++) {
                    JSONObject edge = edges.getJSONObject(i);
                    JSONObject node = edge.getJSONObject("node");
                    String id = node.getString("id");
                    setGroupsReCheck.add(id);
                }

            } catch (Exception e) {
                System.out.println(uidUser + " " + e.getMessage());
                e.printStackTrace();
                until.logger(
                        uidUser + " Loi lay get Groups Joined" + "\n" + e.getMessage() + "\n" + e.getStackTrace());
            }
        }

        while (hasNextPage != false) {
            String bodyRequestSeeMoreUIDNoAdmins = "av=UIDUSER&__user=UIDUSER&__a=1&dpr=1&__ccg=EXCELLENT&fb_dtsg=FBDTSG&jazoest=JAZOES&lsd=ISIzjSYhF8StowjvrmpX3S&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=MGroupsLandingYourGroupNonAdminListPaginationQuery&variables={\"count\":10,\"cursor\":\"CURSOR\"}&server_timestamps=true&doc_id=7546177848740513";
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("UIDUSER", uidUser);
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("FBDTSG", fb_dtsg);
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("JAZOES", jazoest);
            bodyRequestSeeMoreUIDNoAdmins = bodyRequestSeeMoreUIDNoAdmins.replace("CURSOR", endCursor);

            String urlReferRer = "https://m.facebook.com/groups_browse/your_groups/";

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
            httpPost.setHeader("origin", "https://m.facebook.com");
            httpPost.setHeader("referer", urlReferRer);
            httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
            httpPost.setHeader("x-asbd-id", "129477");
            httpPost.setHeader("x-fb-friendly-name", "MGroupsLandingYourGroupNonAdminListPaginationQuery");

            HttpEntity entity2 = new StringEntity(bodyRequestSeeMoreUIDNoAdmins);
            httpPost.setEntity(entity2);
            randomSleep(3000, 10000);
            response = httpClient.execute(httpPost);

            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            if (htmlContent.contains("Invalid Cursor")) {
                System.out.println(uidUser + " Loi lay cursor");
                until.logger(uidUser + " Loi lay cursor" + "\n" + htmlContent);
                return setGroupsReCheck;
            }
            if (htmlContent.contains("errorSummary") && htmlContent.contains("Please log in to your account")) {
                System.out.println(uidUser + " da cookie khi lay nhom joined");
                until.logger(uidUser + " da cookie khi lay nhom joined" + "\n" + htmlContent);
                return setGroupsReCheck;
            }
            if (htmlContent.contains("checkpoint")) {
                System.out.println(uidUser + " Check Point");
                until.logger(uidUser + " check point" + "\n" + htmlContent);
                return setGroupsReCheck;
            }
            try {
                JSONObject jsonObject = new JSONObject(htmlContent);
                JSONObject data = jsonObject.getJSONObject("data");
                JSONObject viewer = data.getJSONObject("viewer");
                JSONObject groupsTab = viewer.getJSONObject("groups_tab");
                JSONObject tabGroupsList = groupsTab.getJSONObject("tab_groups_list");
                JSONArray edges = tabGroupsList.getJSONArray("edges");

                // Lặp qua danh sách các node và lấy giá trị id từ mỗi node
                for (int i = 0; i < edges.length(); i++) {
                    JSONObject edge = edges.getJSONObject(i);
                    JSONObject node = edge.getJSONObject("node");
                    String id = node.getString("id");
                    setGroupsReCheck.add(id);
                }

                JSONObject pageInfors = tabGroupsList.getJSONObject("page_info");
                hasNextPage = pageInfors.getBoolean("has_next_page");
                endCursor = pageInfors.optString("end_cursor");

            } catch (Exception e) {
                until.logger(uidUser + " ERROR" + "\n" + htmlContent);
                System.out.println(uidUser + " ERROR");
                e.printStackTrace();
                break;
            }

        }
        if (statusCode != 200) {
            return setGroupsReCheck;
        }
        return setGroupsReCheck;
    }

    public String outGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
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
        httpPost.setHeader("x-fb-friendly-name", "GroupCometLeaveForumMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=1e&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupCometLeaveForumMutation&variables={\"imageMediaType\":\"image/x-auto\",\"input\":{\"attribution_id_v2\":\"CometGroupMembersAdminsRoot.react,comet.group.members.admins,via_cold_start,1707850370396,349984,,,\",\"group_id\":\"GROUPIDD\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"inviteShortLinkKey\":null,\"isChainingRecommendationUnit\":false,\"ordering\":[\"viewer_added\"],\"scale\":1,\"groupID\":\"GROUPIDD\",\"__relay_internal__pv__GroupsCometGroupChatLazyLoadLastMessageSnippetrelayprovider\":false}&server_timestamps=true&doc_id=7174035012676166";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("leave_forum_group") && responseBody.contains(uidGroup)) {
            return "true";
        }
        return "false";
    }

    public String outPrivateGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID/about";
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
        httpPost.setHeader("x-fb-friendly-name", "useGroupLeaveMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=17&dpr=1&__ccg=EXCELLENT&__rev=1011384864&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=useGroupLeaveMutation&variables={\"groupID\":\"GROUPIDD\",\"input\":{\"action_source\":\"COMET_GROUP_PAGE\",\"attribution_id_v2\":\"CometGroupAboutRoot.react,comet.group.about,via_cold_start,1707855536710,453143,2361831622,,\",\"group_id\":\"GROUPIDD\",\"readd_policy\":\"ALLOW_READD\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"ordering\":[\"viewer_added\"],\"scale\":1}&server_timestamps=true&doc_id=7432364163480581";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("group_leave") && responseBody.contains(uidGroup)) {
            return "true";
        }
        return "false";
    }
}
