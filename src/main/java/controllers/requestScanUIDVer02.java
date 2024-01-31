package controllers;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import controllers.Cons.untils.until;

public class requestScanUIDVer02 implements Runnable {
    private String cookie;
    private String proxy;
    private String keyWords;
    private int totalUID;
    private ArrayList<String> listKeyWord;

    private static final Object fileLock = new Object();
    private static final Object fileLockName = new Object();
    private String pathFileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\KeyWords.txt";
    public static String pathNameGroups = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\NameGroups.txt";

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

    public String getKeyWords() {
        return this.keyWords;
    }

    public ArrayList<String> getListKeyWord() {
        return this.listKeyWord;
    }

    public String getProxy() {
        return this.proxy;
    }

    public requestScanUIDVer02(String cookie, String proxy, String keyWords) throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.keyWords = keyWords;
    }

    public requestScanUIDVer02(String cookie, String proxy, ArrayList<String> listKeyWord) throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listKeyWord = listKeyWord;
    }

    @Override
    public void run() {
        ArrayList<String> dataNameGroups = new ArrayList<>();
        String cookieUser = "";
        String userAgent = "";
        String threadName = Thread.currentThread().getName();
        String uidUserArr[] = this.cookie.split(";");
        int flagSleep = 0;
        Random random = new Random();
        int flag = random.nextInt(4);

        int totalUID = 0;
        String uidUser = "";
        try {
            Map<String, String> mapInfosAccount = until.getCookie(this.cookie);
            uidUser = mapInfosAccount.get("UID");
            cookieUser = mapInfosAccount.get("cookie");
            userAgent = mapInfosAccount.get("userAgent");
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(uidUser + " Running ...");
        HttpClient httpClient = null;
        httpClient = until.configHTTPClient(httpClient, proxy);
        Map<String, String> mapInforDTSG;
        String jazoest;
        String fb_dtsg;
        Set<String> dataUID = new HashSet<>(totalUID);
        // PrintWriter writer = null;
        try {
            mapInforDTSG = until.getFBDTSG(httpClient, cookie, userAgent);
            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");
            for (int i = 0; i < this.getListKeyWord().size(); i++) {
                // until.randomSleep(5000, 10000);
                // dataUID = getUIDGroups(httpClient, arrKeyWords[i], cookie, userAgent,
                // uidUser, fb_dtsg,
                // jazoest, ContainsVariable.countUID, threadName);
                flagSleep++;

                dataUID = loopGetUIDGroups(httpClient, cookieUser, userAgent, fb_dtsg, jazoest, uidUser,
                        this.getListKeyWord().get(i),
                        300);
                System.out.println(threadName + " tim thay " + dataUID.size() + "Key: " + this.getListKeyWord().get(i));

                synchronized (fileLockName) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt", true),
                                    StandardCharsets.UTF_8))) {
                        for (String infosGr : dataUID) {
                            writer.println(infosGr);
                            writer.flush();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                if (flagSleep >= flag) {
                    System.out.println(threadName + " sleep mode");

                    until.randomSleep(50000, 100000);
                    flagSleep = 0;
                    flag = random.nextInt(4) + 1;

                }

            }

        } catch (Exception e) {
            System.out.println(uidUser + " " + e.getMessage());
            e.printStackTrace();
        } finally {
            // if (writer != null)
            // writer.close();
        }

    }

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay;
        Thread.sleep(delay);
    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookieScanUID.txt";
        String fileKeyWords = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\KeyWordsFB.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<ArrayList<String>> listKeyWord = splitUID(ContainsVariable.countKeyWordCheck, fileKeyWords);

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanUID);
        // int flagProxy = 0;

        for (int i = 0; i < cookies.size(); i++) {
            Random random = new Random();
            int randomIndexPRoxy = random.nextInt(proxies.size());
            Runnable worker = new requestScanUIDVer02(cookies.get(i), proxies.get(randomIndexPRoxy),
                    listKeyWord.get(i));
            executor.execute(worker);

        }
        executor.shutdown();
        while (!executor.isTerminated()) {
        }
        System.out.println("Scan Done");
    }

    public Set<String> getUIDGroups(HttpClient httpClient, String keyword, String cookie, String userAgent,
            String UID, String FBDTSG, String jazoest, int countUID, String threadName)
            throws Exception {
        String linkGetUID = "https://www.facebook.com/search/groups/?q=KEY";
        String filter = "&filters=eyJwdWJsaWNfZ3JvdXBzOjAiOiJ7XCJuYW1lXCI6XCJwdWJsaWNfZ3JvdXBzXCIsXCJhcmdzXCI6XCJcIn0ifQ%3D%3D";
        int flagPage = 0;
        int countPage = (int) Math.floor(countUID / 5);
        String requestBody;
        String responseBody;
        String inforMembersAndStatus;
        String groupUID;
        String groupName;
        String groupURL;
        String groupsMember;
        Boolean hasNextPage = true;
        Set<String> setDetailsInforsGroups = new HashSet<>();
        String detailsInfosGroups;

        if (ContainsVariable.isPublic) {
            linkGetUID += filter;
        }
        String keyWordEnCoded = "";
        try {
            keyWordEnCoded = URLEncoder.encode(keyword, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        linkGetUID = linkGetUID.replace("KEY", keyWordEnCoded);

        HttpGet httpGet = new HttpGet(linkGetUID);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("authority", "https://facebook.com");
        httpGet.setHeader("accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        httpGet.setHeader("accept-language", "en-US,en;q=0.9");
        httpGet.setHeader("cache-control", "max-age=0");
        httpGet.setHeader("dpr", "1");
        httpGet.setHeader("sec-ch-prefers-color-scheme", "light");
        httpGet.setHeader("sec-ch-ua",
                "\"Chromium\";v=\"116\", \"Not)A;Brand\";v=\"24\", \"Google Chrome\";v=\"116\"");
        httpGet.setHeader("sec-ch-ua-full-version-list",
                "\"Chromium\";v=\"116.0.5845.141\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.141\"");
        httpGet.setHeader("sec-ch-ua-mobile", "?0");
        httpGet.setHeader("sec-ch-ua-model", "\"\"");
        httpGet.setHeader("sec-ch-ua-platform", "\"Windows\"");
        httpGet.setHeader("sec-ch-ua-platform-version", "\"10.0.0\"");
        httpGet.setHeader("sec-fetch-dest", "document");
        httpGet.setHeader("sec-fetch-mode", "navigate");
        httpGet.setHeader("sec-fetch-site", "none");
        httpGet.setHeader("sec-fetch-user", "?1");
        httpGet.setHeader("upgrade-insecure-requests", "1");
        httpGet.setHeader("user-agent", userAgent);
        httpGet.setHeader("viewport-width", "564");

        HttpResponse respone = httpClient.execute(httpGet);
        StatusLine statusLine = respone.getStatusLine();
        int statusCode = statusLine.getStatusCode();

        Header[] headers = respone.getAllHeaders();
        String urlRiderect = "";
        for (Header header : headers) {
            String name = header.getName().toString().trim();
            if (name.equals("Location")) {
                System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
        }

        if (urlRiderect != "") {
            if (urlRiderect.contains("956"))
                throw new Exception("Checkpoint 956");
            if (urlRiderect.contains("282"))
                throw new Exception("Checkpoint 282");

        }

        String cursor = "";
        String htmlContent = EntityUtils.toString(respone.getEntity(), "UTF-8");
        int startIndex = htmlContent.indexOf("end_cursor") + 13;
        // int endIndex = htmlContent.indexOf("\"}}}},\"extensions", startIndex + 13);
        int endIndex = htmlContent.indexOf("\"", startIndex + 13);

        cursor = htmlContent.substring(startIndex, endIndex);
        if (cursor == "") {
            throw new Exception(UID + "Loi nay cursor");
        }
        System.out.println(UID + "Get cursor success");
        // Requet GRaph quet uid
        for (int i = 0; i <= countPage; i++) {
            until.randomSleep(1000, 3000);
            HttpPost httpPost = new HttpPost("https://www.facebook.com/api/graphql");
            cookieHeader = new BasicHeader("Cookie", cookie);
            httpPost.setHeader(cookieHeader);
            httpPost.setHeader("authority", "https://facebook.com");
            httpPost.setHeader("accept",
                    "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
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
            httpPost.setHeader("sec-ch-ua-platform-version", "\"10.0.0\"");
            httpPost.setHeader("sec-fetch-dest", "document");
            httpPost.setHeader("sec-fetch-mode", "navigate");
            httpPost.setHeader("sec-fetch-site", "none");
            httpPost.setHeader("sec-fetch-user", "?1");
            httpPost.setHeader("upgrade-insecure-requests", "1");
            httpPost.setHeader("user-agent", userAgent);
            httpPost.setHeader("viewport-width", "564");
            httpPost.setHeader("origin", "https://www.facebook.com");
            httpPost.setHeader("referer", linkGetUID);
            httpPost.setHeader("content-type", "application/x-www-form-urlencoded");
            // httpPost.setHeader("x-asbd-id", "129477");
            httpPost.setHeader("x-fb-friendly-name", "SearchCometResultsPaginatedResultsQuery");
            // httpPost.setHeader("X-Fb-Lsd", "ZGMiAx0tJHBrw80pjS1Yma");

            requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=1&__hs=19629.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1008940567&__s=3gx4pa:twi0sn:47phec&__hsi=7284145057959365691&__dyn=7AzHK4HzEmwIxt0mUyEqxenFwLBwopU98nwgUao4u5QdwSxucyUco5S3O2Saw8i2S1DwUx60DUG0Z82_CxS320om78bbwto88422y11xmfz81s8hwGxu782lwv89kbxS2218wc60D8vwRwlE-U2exi4UaEW2au1NxGm2SUbElxm3y3aexfxm16wUwxwjFovUy2a0SEuBwFKq2-azqwqo4i223908O321LwTwNxe6Uak1xwJwxyo6O1FwgU4q3G&__csr=gx7EAv5ilT4TTkW4kymAG6ikTETrs_6hiTeRv8JOljSKJATJRqFrS9VmZmhGGy97zp48ABpB-FkJrGm8_hk8CWgnGVF8K8BgKVBBUzHAyUCueDyBCDzF8CiqA9AhoDDCgKmFouK2aquii8zQbzEPBzouGAaDyolz8Kex6exzxW4opzbxyi5po9Ec9o8qzUWbyUcHwBzp8cXAxa2S48K6GxXzVEWbz9GUmwh8664Ue8d9EpyUmwwxp0mWwCwZGUC6UswCw-BwEzEbE4ycwzwu8vxy3i0wo1j9Ey0RU6O08zw29E1Eo1B84y6E0Xa02MCE0fMogw09U60bkw9x02HU0y-0zo2AwhQ0w828w54w2Io0x-02tS024G0Jpo0nwxWhw61w0OGw2FE3pw35o2hCgjhF-kiE1SU3wg4Lw44wqFFE&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&lsd=BC-BKTQjfW00o4bd2dyanr&__aaid=0&__spin_r=1008940567&__spin_b=trunk&__spin_t=1695972182&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=SearchCometResultsPaginatedResultsQuery&variables={\"UFI2CommentsProvider_commentsKey\":\"SearchCometResultsInitialResultsQuery\",\"allow_streaming\":false,\"args\":{\"callsite\":\"COMET_GLOBAL_SEARCH\",\"config\":{\"exact_match\":false,\"high_confidence_config\":null,\"intercept_config\":null,\"sts_disambiguation\":null,\"watch_config\":null},\"context\":{\"bsid\":\"a3df2556-825c-4f6c-8b02-7a71866d90ba\",\"tsid\":null},\"experience\":{\"encoded_server_defined_params\":null,\"fbid\":null,\"type\":\"GROUPS_TAB\"},\"filters\":[\"{\\\"name\\\":\\\"public_groups\\\",\\\"args\\\":\\\"\\\"}\"],\"text\":\"KEYWORD\"},\"count\":5,\"cursor\":\"CURSOR_VAR\",\"displayCommentsContextEnableComment\":false,\"displayCommentsContextIsAdPreview\":false,\"displayCommentsContextIsAggregatedShare\":false,\"displayCommentsContextIsStorySet\":false,\"displayCommentsFeedbackContext\":null,\"feedLocation\":\"SEARCH\",\"feedbackSource\":23,\"fetch_filters\":true,\"focusCommentID\":null,\"locale\":null,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"search_results_page\",\"scale\":1,\"stream_initial_count\":0,\"useDefaultActor\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__CometUFIIsRTAEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesRingrelayprovider\":false}&server_timestamps=true&doc_id=6865594040153256";
            requestBody = requestBody.replace("UID", UID);
            requestBody = requestBody.replace("KEYWORD", keyWordEnCoded);
            requestBody = requestBody.replace("FBDTSG", FBDTSG);
            requestBody = requestBody.replace("FBJAZOEST", jazoest);
            requestBody = requestBody.replace("CURSOR_VAR", cursor);

            HttpEntity entity2 = new StringEntity(requestBody);
            httpPost.setEntity(entity2);

            respone = httpClient.execute(httpPost);
            responseBody = EntityUtils.toString(respone.getEntity());
            if (requestBody.contains("error")) {
                return setDetailsInforsGroups;
            }

            JSONObject jsonObj = new JSONObject(responseBody);
            JSONObject data = jsonObj.getJSONObject("data").getJSONObject("serpResponse").getJSONObject("results");
            JSONArray edgesArray = data.getJSONArray("edges");
            for (Object objNodeInfosGroups : edgesArray) {
                JSONObject nodeInforsGroups = (JSONObject) objNodeInfosGroups;
                JSONObject inforGroups = nodeInforsGroups.getJSONObject("relay_rendering_strategy")
                        .getJSONObject("view_model");
                JSONObject inforNameAndUID = inforGroups.getJSONObject("profile");
                inforMembersAndStatus = (String) inforGroups.getJSONObject("primary_snippet_text_with_entities")
                        .get("text");
                groupUID = (String) inforNameAndUID.get("id");
                groupName = (String) inforNameAndUID.get("name");
                // groupURL = (String) inforNameAndUID.get("url");
                // groupsMember = inforMembersAndStatus.split("·")[1];

                cursor = (String) data.getJSONObject("page_info").get("end_cursor");
                hasNextPage = (Boolean) data.getJSONObject("page_info").get("has_next_page");
                detailsInfosGroups = groupUID;
                setDetailsInforsGroups.add(detailsInfosGroups);
                if (hasNextPage == false) {
                    return setDetailsInforsGroups;
                }
                // System.out.println(threadName + " finding: " + inforMembersAndStatus);
                // System.out.println(threadName + " receiving: " +
                // setDetailsInforsGroups.size());

            }
        }
        System.out.println(UID + " received " + setDetailsInforsGroups.size());

        return setDetailsInforsGroups;
    }

    public String checkStatusCookie(HttpClient httpClient, String cookie, String userAgent) throws Exception {

        HttpGet httpGet = new HttpGet("https://facebook.com");
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("authority", "https://facebook.com");
        httpGet.setHeader("accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        httpGet.setHeader("accept-language", "en-US,en;q=0.9");
        httpGet.setHeader("cache-control", "max-age=0");
        httpGet.setHeader("dpr", "1");
        httpGet.setHeader("sec-ch-prefers-color-scheme", "light");
        httpGet.setHeader("sec-ch-ua",
                "\"Chromium\";v=\"116\", \"Not)A;Brand\";v=\"24\", \"Google Chrome\";v=\"116\"");
        httpGet.setHeader("sec-ch-ua-full-version-list",
                "\"Chromium\";v=\"116.0.5845.141\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.141\"");
        httpGet.setHeader("sec-ch-ua-mobile", "?0");
        httpGet.setHeader("sec-ch-ua-model", "\"\"");
        httpGet.setHeader("sec-ch-ua-platform", "\"Windows\"");
        httpGet.setHeader("sec-ch-ua-platform-version", "\"10.0.0\"");
        httpGet.setHeader("sec-fetch-dest", "document");
        httpGet.setHeader("sec-fetch-mode", "navigate");
        httpGet.setHeader("sec-fetch-site", "none");
        httpGet.setHeader("sec-fetch-user", "?1");
        httpGet.setHeader("upgrade-insecure-requests", "1");
        httpGet.setHeader("user-agent", userAgent);
        httpGet.setHeader("viewport-width", "564");

        HttpResponse respone = httpClient.execute(httpGet);

        Header[] headers = respone.getAllHeaders();
        String urlRiderect = "";
        for (Header header : headers) {
            String name = header.getName().toString().trim();
            if (name.equals("Location")) {
                System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
        }

        if (urlRiderect.contains("956"))
            return "Checkpoint 956";
        if (urlRiderect.contains("282"))
            return "Checkpoint 282";
        return "Live";

    }

    public static Map<String, String> findUIDGroupsFromKeyWord(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser, String keyWord, String endCursor)
            throws Exception {
        Map<String, String> mapInforScanUID = new HashMap<>();

        Set<String> dataUID = new HashSet<>();
        Boolean hasNextPage = false;
        String urlGraph = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com";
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
        httpPost.setHeader("x-fb-friendly-name", "SearchCometResultsPaginatedResultsQuery");

        // Tim kiếm trùng lặp
        // String requestBody =
        // "av=UIDUSER&__user=UIDUSER&__a=1&__req=4p&__hs=19683.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1010009250&__hsi=7304206163018321067&__comet_req=15&fb_dtsg=FBDTSG&jazoest=25403&__aaid=0&__spin_r=1010009250&__spin_b=trunk&__spin_t=1700643022&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=SearchCometResultsPaginatedResultsQuery&variables={\"UFI2CommentsProvider_commentsKey\":\"SearchCometResultsInitialResultsQuery\",\"allow_streaming\":false,\"args\":{\"callsite\":\"COMET_GLOBAL_SEARCH\",\"config\":{\"exact_match\":false,\"high_confidence_config\":null,\"intercept_config\":null,\"sts_disambiguation\":null,\"watch_config\":null},\"context\":{\"bsid\":\"23c3c118-931b-40e9-acbb-3b54f162df74\",\"tsid\":\"0.12124477133783063\"},\"experience\":{\"encoded_server_defined_params\":null,\"fbid\":null,\"type\":\"GROUPS_TAB\"},\"filters\":[\"{\\\"name\\\":\\\"public_groups\\\",\\\"args\\\":\\\"\\\"}\"],\"text\":\"KEYWORD\"},\"count\":5,\"cursor\":\"CURSORRR\",\"displayCommentsContextEnableComment\":false,\"displayCommentsContextIsAdPreview\":false,\"displayCommentsContextIsAggregatedShare\":false,\"displayCommentsContextIsStorySet\":false,\"displayCommentsFeedbackContext\":null,\"feedLocation\":\"SEARCH\",\"feedbackSource\":23,\"fetch_filters\":true,\"focusCommentID\":null,\"locale\":null,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"search_results_page\",\"scale\":1,\"stream_initial_count\":0,\"useDefaultActor\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIIsRTAEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesRingrelayprovider\":false}&server_timestamps=true&doc_id=6954151207975822";
        // tim kiem khong trung lap
        // String requestBody =
        // public groups
        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=7s&__hs=19684.HYP:comet_plat_default_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1010019636&__hsi=7304504627949242528&__comet_req=1&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_r=1010019636&__spin_b=trunk&__spin_t=1700712514&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=SearchCometResultsPaginatedResultsQuery&variables={\"UFI2CommentsProvider_commentsKey\":\"SearchCometResultsInitialResultsQuery\",\"allow_streaming\":false,\"args\":{\"callsite\":\"comet:groups_search\",\"config\":{\"exact_match\":false,\"high_confidence_config\":null,\"intercept_config\":null,\"sts_disambiguation\":null,\"watch_config\":null},\"context\":{\"bsid\":\"0801ed85-d83a-4bdd-aa91-74f448edee07\",\"tsid\":\"0.5291111297851729\"},\"experience\":{\"encoded_server_defined_params\":null,\"fbid\":null,\"type\":\"GROUPS_TAB_GLOBAL\"},\"filters\":[\"{\\\"name\\\":\\\"public_groups\\\",\\\"args\\\":\\\"\\\"}\"],\"text\":\"KEYWORD\"},\"count\":5,\"cursor\":\"CURSORRR\",\"displayCommentsContextEnableComment\":false,\"displayCommentsContextIsAdPreview\":false,\"displayCommentsContextIsAggregatedShare\":false,\"displayCommentsContextIsStorySet\":false,\"displayCommentsFeedbackContext\":null,\"feedLocation\":\"SEARCH\",\"feedbackSource\":23,\"fetch_filters\":true,\"focusCommentID\":null,\"locale\":null,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"search_results_page\",\"scale\":1,\"stream_initial_count\":0,\"useDefaultActor\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIIsRTAEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesRingrelayprovider\":false}&server_timestamps=true&doc_id=6954151207975822";
        // Khong public
        // String requestBody =
        // "av=UIDUSER&__user=UIDUSER&__a=1&__req=7s&__hs=19684.HYP:comet_plat_default_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1010019636&__hsi=7304504627949242528&__comet_req=1&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_r=1010019636&__spin_b=trunk&__spin_t=1700712514&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=SearchCometResultsPaginatedResultsQuery&variables={\"UFI2CommentsProvider_commentsKey\":\"SearchCometResultsInitialResultsQuery\",\"allow_streaming\":false,\"args\":{\"callsite\":\"comet:groups_search\",\"config\":{\"exact_match\":false,\"high_confidence_config\":null,\"intercept_config\":null,\"sts_disambiguation\":null,\"watch_config\":null},\"context\":{\"bsid\":\"0801ed85-d83a-4bdd-aa91-74f448edee07\",\"tsid\":\"0.5291111297851729\"},\"experience\":{\"encoded_server_defined_params\":null,\"fbid\":null,\"type\":\"GROUPS_TAB_GLOBAL\"},\"text\":\"KEYWORD\"},\"count\":5,\"cursor\":\"CURSORRR\",\"displayCommentsContextEnableComment\":false,\"displayCommentsContextIsAdPreview\":false,\"displayCommentsContextIsAggregatedShare\":false,\"displayCommentsContextIsStorySet\":false,\"displayCommentsFeedbackContext\":null,\"feedLocation\":\"SEARCH\",\"feedbackSource\":23,\"fetch_filters\":true,\"focusCommentID\":null,\"locale\":null,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"search_results_page\",\"scale\":1,\"stream_initial_count\":0,\"useDefaultActor\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIIsRTAEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesRingrelayprovider\":false}&server_timestamps=true&doc_id=6954151207975822";

        // Khong co filter
        // String requestBody =
        // "av=UIDUSER&__user=UIDUSER&__a=1&__req=7s&__hs=19684.HYP:comet_plat_default_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1010019636&__hsi=7304504627949242528&__comet_req=1&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_r=1010019636&__spin_b=trunk&__spin_t=1700712514&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=SearchCometResultsPaginatedResultsQuery&variables={\"UFI2CommentsProvider_commentsKey\":\"SearchCometResultsInitialResultsQuery\",\"allow_streaming\":false,\"args\":{\"callsite\":\"comet:groups_search\",\"config\":{\"exact_match\":false,\"high_confidence_config\":null,\"intercept_config\":null,\"sts_disambiguation\":null,\"watch_config\":null},\"context\":{\"bsid\":\"0801ed85-d83a-4bdd-aa91-74f448edee07\",\"tsid\":\"0.5291111297851729\"},\"experience\":{\"encoded_server_defined_params\":null,\"fbid\":null,\"type\":\"GROUPS_TAB_GLOBAL\"},\"filters\":[],\"text\":\"KEYWORD\"},\"count\":5,\"cursor\":\"CURSORRR\",\"displayCommentsContextEnableComment\":false,\"displayCommentsContextIsAdPreview\":false,\"displayCommentsContextIsAggregatedShare\":false,\"displayCommentsContextIsStorySet\":false,\"displayCommentsFeedbackContext\":null,\"feedLocation\":\"SEARCH\",\"feedbackSource\":23,\"fetch_filters\":true,\"focusCommentID\":null,\"locale\":null,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"search_results_page\",\"scale\":1,\"stream_initial_count\":0,\"useDefaultActor\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIIsRTAEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":false,\"__relay_internal__pv__StoriesRingrelayprovider\":false}&server_timestamps=true&doc_id=6954151207975822";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", FBDTSG);
        requestBody = requestBody.replace("KEYWORD", keyWord);
        requestBody = requestBody.replace("CURSORRR", endCursor);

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
            JSONArray adgeArray = jsonObject.getJSONObject("data").getJSONObject("serpResponse")
                    .getJSONObject("results").getJSONArray("edges");
            JSONObject page_infor = jsonObject.getJSONObject("data").getJSONObject("serpResponse")
                    .getJSONObject("results")
                    .getJSONObject("page_info");
            hasNextPage = page_infor.getBoolean("has_next_page");
            endCursor = page_infor.getString("end_cursor");
            String uid = "";
            for (int i = 0; i < adgeArray.length(); i++) {
                JSONObject edge = adgeArray.getJSONObject(i);
                uid += edge.getJSONObject("relay_rendering_strategy")
                        .getJSONObject("view_model").getJSONObject("profile").getString("id")
                        + "|";
                mapInforScanUID.put("DATAUID", uid);
                mapInforScanUID.put("CURSOR", endCursor);
                mapInforScanUID.put("HAS_NEXTPAGE", hasNextPage + "");
            }

            return mapInforScanUID;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;

    }

    public static Set<String> loopGetUIDGroups(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser, String keyWord, int count)
            throws Exception {
        String endCursor = "";
        Boolean hasNextPage = true;
        Set<String> dataUIDAll = new HashSet<>();
        String[] arrUID = null;
        Map<String, String> mapInforScanUID = new HashMap<>();
        String dataUID = "";
        try {
            keyWord = URLEncoder.encode(keyWord, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.err.println("Unsupported encoding exception: " + e.getMessage());
        }
        mapInforScanUID = findUIDGroupsFromKeyWord(httpClient, cookie, userAgent, FBDTSG, jazoest,
                uidUser, keyWord, endCursor);
        dataUID = mapInforScanUID.get("DATAUID");
        endCursor = mapInforScanUID.get("CURSOR");
        hasNextPage = Boolean.parseBoolean(mapInforScanUID.get("HAS_NEXTPAGE"));

        arrUID = dataUID.split("\\|");
        for (String uid : arrUID) {
            dataUIDAll.add(uid);
        }

        int flagStopScan = (int) Math.floor(count / 6);
        for (int i = 0; i < ContainsVariable.numberPageGetUID; i++) {
            until.randomSleep(ContainsVariable.minDelayScanUID, ContainsVariable.maxDelayScanUID);
            if (hasNextPage = false) {
                return dataUIDAll;
            }
            try {
                mapInforScanUID = findUIDGroupsFromKeyWord(httpClient, cookie, userAgent, FBDTSG, jazoest,
                        uidUser, keyWord, endCursor);
                dataUID = mapInforScanUID.get("DATAUID");
                endCursor = mapInforScanUID.get("CURSOR");
                hasNextPage = Boolean.parseBoolean(mapInforScanUID.get("HAS_NEXTPAGE"));

                arrUID = dataUID.split("\\|");
                for (String uid : arrUID) {
                    dataUIDAll.add(uid);
                }
                System.out.println(uidUser + " Tim thay " + dataUIDAll.size());
            } catch (Exception e) {
                e.printStackTrace();
                break;
            }

        }
        return dataUIDAll;
    }

    public static ArrayList<ArrayList<String>> splitUID(int lineSplit, String path) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(path), "UTF-8"));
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

    public static byte[] encodeToUtf8(String input) {
        return input.getBytes(StandardCharsets.UTF_8);
    }

}
