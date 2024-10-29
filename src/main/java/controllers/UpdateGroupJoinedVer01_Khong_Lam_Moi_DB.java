package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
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
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.bson.Document;
// import org.apache.http.util.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

import controllers.Cons.untils.until;

public class UpdateGroupJoinedVer01_Khong_Lam_Moi_DB implements Runnable {
    private String cookie;
    private String proxy;
    private String listUIDNoAdmins;
    private ArrayList<String> UIDGroupsERRO;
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

    public String getProxy() {
        return this.proxy;
    }

    public UpdateGroupJoinedVer01_Khong_Lam_Moi_DB(String cookie, String proxy, String listUIDNoAdmins,
            ArrayList<String> UIDGroupsERRO)
            throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listUIDNoAdmins = listUIDNoAdmins;
        this.UIDGroupsERRO = UIDGroupsERRO;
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
            // mapInforDTSG = until.getFBDTSG(httpClient, cookie, userAgent);
            mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent, "https://mbasic.facebook.com");
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(1000, 2000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/profile.php");
                System.out.println(uidUser + " Khong lay dc dtsg 1");

            }

            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(1000, 2000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/messages");
                System.out.println(uidUser + " Khong lay dc dtsg 2");

            }
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(1000, 2000);

                System.out.println(uidUser + " Khong lay dc dtsg 3");

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/groups/709664864591915");

            }
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(1000, 2000);

                System.out.println(uidUser + " Khong lay dc dtsg 4");

                mapInforDTSG = until.getFBDTSG3(httpClient, cookie, userAgent,
                        "https://www.facebook.com/");

            }

            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");
            System.out.println(jazoest);
            System.out.println(fb_dtsg);

            until.randomSleep(3000, 6000);

            Set<String> setGroupsReCheck = new HashSet<>();
            try {
                setGroupsReCheck = until.getGroupsJoinedSortByDate(httpClient, cookieUser,
                        userAgent, uidUser, 5000, fb_dtsg, jazoest);
            } catch (Exception e) {
                setGroupsReCheck.clear();
                e.printStackTrace();
                // Thread.sleep(6000);
                // setGroupsReCheck = until.loopGetUIDGroupsNonAdmins(httpClient, cookieUser,
                // userAgent, fb_dtsg, jazoest, uidUser);
            } finally {
            }
            System.out.println(uidUser + " Joined " + setGroupsReCheck.size());
            MongoCollection<Document> collection = null;

            try (MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/")) {
                // TODO: update: nếu chạy thêm mới lại toàn bộ

                MongoDatabase database = mongoClient.getDatabase("AccountAdmin");
                collection = database.getCollection("Admin");

                // Document document = new Document("UID", uidUser)
                // .append("Groups", setGroupsReCheck)
                // .append("MyGroups", new HashSet<>());

                // Chèn document vào collection
                if (setGroupsReCheck.size() != 0) {
                    Document document = new Document("UID", uidUser)
                            .append("Groups", setGroupsReCheck)
                            .append("MyGroups", new HashSet<>());

                    collection.insertOne(document);
                }

                System.out.println(uidUser + "them moi toan bo");
            } catch (Exception e) {
                MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");
                MongoDatabase database = mongoClient.getDatabase("AccountAdmin");
                collection = database.getCollection("Admin");
                Document query = new Document("UID", uidUser);
                Document result = collection.find(query).first();
                ArrayList<String> listMyGroups = (ArrayList<String>) result.getList("MyGroups", String.class);
                ArrayList<String> listAllGroupsDB = (ArrayList<String>) result.getList("Groups", String.class);

                Set<String> setListMyGroup = new HashSet<>(listMyGroups);
                System.out.println("++++++++++++++");
                System.out.println(listAllGroupsDB);
                System.out.println("++++++++++++++");
                for (String uidGroup : setGroupsReCheck) {
                    if (!listAllGroupsDB.contains(uidGroup)) {
                        if (!listMyGroups.contains(uidGroup.trim())) {
                            query = new Document("$push", new Document("Groups", uidGroup));
                            collection.updateOne(new Document("UID", uidUser), query);
                            System.out.println(uidUser + " Update + " + uidGroup);
                        }

                    }

                }

                System.err.println(uidUser + "| " + e.getMessage());
            } finally {
                // MongoClient mongoClient =
                // MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");
                // MongoDatabase database = mongoClient.getDatabase("AccountAdmin");
                // collection = database.getCollection("Admin");

                // Document updateQuery2 = new Document("$addToSet",
                // new Document("Groups", new Document("$each", setGroupsReCheck)));
                // collection.updateOne(Filters.eq("UID", uidUser), updateQuery2);

            }

        } catch (Exception e) {

            System.out.println(uidUser + "|" + e.getMessage());
            until.logger(
                    uidUser + " loi update groups joined" + "\n" + e.getMessage() + "\n" + e.getStackTrace());

        }
    }

    // Main --------------------------
    public static void main(String[] args) throws IOException, InterruptedException {

        String fileCookie = "./CookiesClaimAdmin.txt";
        String fileProxies = "./Proxies.txt";
        String fileUID = "./DataUIDNoAdmins.txt";
        ArrayList<String> listUIDSplit = splitUID(ContainsVariable.numberOfGroupsNeededToJoin, fileUID);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestJoinAndClaimGroups);

        ArrayList<String> uidGroupsCheckedError = new ArrayList<>();

        for (int i = 0; i <= cookies.size() - 1; i++) {
            Random random = new Random();

            int randomIndexPRoxy = random.nextInt(proxies.size());
            String listStringUIDGroups = "";
            if (i <= listUIDSplit.size() - 1) {
                listStringUIDGroups = listUIDSplit.get(i);
            }
            Runnable worker = new UpdateGroupJoinedVer01_Khong_Lam_Moi_DB(cookies.get(i),
                    proxies.get(randomIndexPRoxy),
                    listStringUIDGroups, uidGroupsCheckedError);
            executor.execute(worker);
        }

        executor.shutdown();
        while (!executor.isTerminated()) {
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

    // looop

    public static Set<String> loopGetUIDGroups(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser)
            throws Exception {
        String endCursor = "";
        Boolean hasNextPage = true;
        Set<String> dataUIDAll = new HashSet<>();
        String[] arrUID = null;
        Map<String, String> mapInfoScanUIDNonAdmin = new HashMap<>();
        String dataUID = "";
        mapInfoScanUIDNonAdmin = getAllUIDGroupsRequestFist(httpClient, cookie, userAgent, FBDTSG, jazoest,
                uidUser);
        dataUID = mapInfoScanUIDNonAdmin.get("DATAUID");
        endCursor = mapInfoScanUIDNonAdmin.get("CURSOR");
        hasNextPage = Boolean.parseBoolean(mapInfoScanUIDNonAdmin.get("HAS_NEXTPAGE"));

        arrUID = dataUID.split("\\|");
        for (String uid : arrUID) {
            dataUIDAll.add(uid);
        }

        int i = 0;
        while (hasNextPage != false) {
            // until.randomSleep(4000, 10000);
            until.randomSleep(1000, 2000);

            try {
                System.out.println(i++);
                endCursor = "shfasfsafka";
                mapInfoScanUIDNonAdmin = until.getAllUIDGroups(httpClient, cookie, userAgent, FBDTSG, jazoest,
                        uidUser, endCursor);
                System.out.println(endCursor);
                dataUID = mapInfoScanUIDNonAdmin.get("DATAUID");
                endCursor = mapInfoScanUIDNonAdmin.get("CURSOR");
                System.out.println(endCursor);
                hasNextPage = Boolean.parseBoolean(mapInfoScanUIDNonAdmin.get("HAS_NEXTPAGE"));

                arrUID = dataUID.split("\\|");
                for (String uid : arrUID) {
                    System.out.println(uid);
                    dataUIDAll.add(uid);
                }
            } catch (Exception e) {
                e.printStackTrace();
                break;
            }
            dataUID = mapInfoScanUIDNonAdmin.get("DATAUID");
            endCursor = mapInfoScanUIDNonAdmin.get("CURSOR");
            System.out.println("_____" + endCursor);
            hasNextPage = Boolean.parseBoolean(mapInfoScanUIDNonAdmin.get("HAS_NEXTPAGE"));

        }
        return dataUIDAll;
    }

    // lấy cursor đầu tiên qua lấy order by date
    public static Map<String, String> getAllUIDGroupsRequestFist(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser)
            throws Exception {
        Map<String, String> mapInforScanUID = new HashMap<>();

        Set<String> dataUID = new HashSet<>();
        Boolean hasNextPage = false;
        String urlGraph = "https://www.facebook.com/api/graphql/";
        HttpPost httpPost = new HttpPost(urlGraph);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("authority", "www.facebook.com");
        httpPost.setHeader("accept", "*/*");
        httpPost.setHeader("accept-language", "en-US,en;q=0.9");
        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
        httpPost.setHeader("dpr", "1");
        httpPost.setHeader("origin", "https://www.facebook.com");
        httpPost.setHeader("referer", "https://www.facebook.com");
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
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometAllJoinedGroupsSectionPaginationQuery");

        String requestBody = "";

        requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=2p&dpr=1&__ccg=EXCELLENT&__rev=1013912855&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_r=1013912855&__spin_b=trunk&__spin_t=1717239133&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAllJoinedGroupsSectionPaginationQuery&variables={\\\"count\\\":20,\\\"cursor\\\": null,\\\"ordering\\\":[\\\"integrity_signals\\\"],\\\"scale\\\":1}&server_timestamps=true&doc_id=6009728632468556";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", FBDTSG);

        HttpEntity entity = new StringEntity(requestBody);
        httpPost.setEntity(entity);
        HttpResponse response = httpClient.execute(httpPost);

        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        String responeString = EntityUtils.toString(response.getEntity());
        if (statusCode != 200) {
            throw new Exception("Loi scan uid groups, co the check point");
        }

        try {
            JSONObject jsonObject = new JSONObject(responeString);
            JSONArray adgeArray = jsonObject.getJSONObject("data").getJSONObject("viewer")
                    .getJSONObject("all_joined_groups").getJSONObject("tab_groups_list").getJSONArray("edges");
            JSONObject page_infor = jsonObject.getJSONObject("data").getJSONObject("viewer")
                    .getJSONObject("all_joined_groups").getJSONObject("tab_groups_list").getJSONObject("page_info");
            hasNextPage = page_infor.getBoolean("has_next_page");
            String endCursor = page_infor.getString("end_cursor");
            String uid = "";
            for (int i = 0; i < adgeArray.length(); i++) {
                JSONObject edge = adgeArray.getJSONObject(i);
                uid += edge.getJSONObject("node").getString("id")
                        + "|";
                mapInforScanUID.put("DATAUID", uid);
                mapInforScanUID.put("CURSOR", endCursor);
                mapInforScanUID.put("HAS_NEXTPAGE", hasNextPage + "");
            }

            // return mapInforScanUID;

        } catch (Exception e) {
            until.logger(uidUser + "lay group joined fail\n" + responeString);
            e.printStackTrace();
        }
        return mapInforScanUID;
    }

}
