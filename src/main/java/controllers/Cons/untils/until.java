package controllers.Cons.untils;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.time.temporal.ChronoUnit;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import com.google.gson.JsonArray;

import controllers.ContainsVariable;
import controllers.requestScanUIDVer02;
import controllers.Cons.Interface.StatusScanInfosCookie;

public class until implements StatusScanInfosCookie {
    public static Map<String, String> getCookie(String inforsAccount) throws IOException {
        Map<String, String> mapInforsAccount = new HashMap<>();
        String[] arrInfosAccount = inforsAccount.split("\\|");
        String uidUserArr[] = inforsAccount.split(";");
        String UID = "";

        for (String uid : uidUserArr) {
            if (uid.contains("c_user")) {
                UID = uid.split("=")[1];
                mapInforsAccount.put("UID", UID);
            }
        }
        if (inforsAccount.split("\\|").length >= 2) {
            mapInforsAccount.put("cookie", arrInfosAccount[0]);
            mapInforsAccount.put("userAgent", arrInfosAccount[1]);

        } else {
            mapInforsAccount.put("cookie", inforsAccount);
            mapInforsAccount.put("userAgent", getRandomUserAgent());
        }
        return mapInforsAccount;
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

    public static HttpClient configHTTPClient(HttpClient httpClient, String proxy) {
        if (ContainsVariable.useProxyScanUID) {
            String[] infosProxy = proxy.split("\\:");
            String host = infosProxy[2];
            int port = Integer.parseInt(infosProxy[3]);
            String proxyUsername = infosProxy[0];
            String proxyPassword = infosProxy[1];
            HttpHost proxyConfig = new HttpHost(host, port);
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                    new AuthScope(host, port),
                    new UsernamePasswordCredentials(proxyUsername, proxyPassword));
            RequestConfig requestConfig = RequestConfig.custom()
                    .setRedirectsEnabled(false) // Chặn tự động redirect
                    .build();
            httpClient = HttpClients.custom()
                    .setDefaultCredentialsProvider(credentialsProvider)
                    .setDefaultRequestConfig(RequestConfig.custom()
                            .setSocketTimeout(90000)
                            .setConnectTimeout(90000)
                            .build())
                    .setProxy(proxyConfig)
                    .setDefaultRequestConfig(requestConfig)
                    // .setRedirectStrategy(new LaxRedirectStrategy())
                    .build();

        } else {
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(90000)
                    .setSocketTimeout(90000)
                    .setRedirectsEnabled(false).build(); // Chặn tự động redirect
            httpClient = HttpClients.custom()
                    .setDefaultRequestConfig(requestConfig)
                    // test
                    // .setRedirectStrategy(new LaxRedirectStrategy())
                    .build();

        }
        return httpClient;
    }

    public static Map<String, String> getFBDTSG(HttpClient httpClient, String cookie, String userAgent)
            throws Exception {
        Map<String, String> mapInforDTSG = new HashMap<>();

        String urlGetFBDTSG = "https://mbasic.facebook.com";
        HttpGet httpGet = new HttpGet(urlGetFBDTSG);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("authority", "https://mbasic.facebook.com");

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

        randomSleep(4000, 15000);
        HttpResponse response = ((HttpClient) httpClient).execute(httpGet);
        String fb_dtsg = null;
        String jazoest = null;
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();

        // tesst
        Header[] headers = response.getAllHeaders();
        String urlRiderect = "";
        for (Header header : headers) {
            String name = header.getName().toString().trim();
            if (name.equals("Request URL")) {
                // System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
            if (name.equals("Location")) {
                // System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
        }

        if (urlRiderect.contains("956"))
            throw new Exception("Checkpoint 956");
        if (urlRiderect.contains("282"))
            throw new Exception("Checkpoint 282");
        if (urlRiderect.contains("login"))
            throw new Exception("Bat Login");

        String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
        Document doc = Jsoup.parse(htmlContent);
        Element inputElementFBDTSG = doc.select("input[name=fb_dtsg]").first();
        Element inputElementJAZOEST = doc.select("input[name=jazoest]").first();

        if (inputElementFBDTSG != null && inputElementJAZOEST != null) {
            fb_dtsg = inputElementFBDTSG.attr("value");
            jazoest = inputElementJAZOEST.attr("value");
            mapInforDTSG.put("jazoest", jazoest);
            mapInforDTSG.put("fb_dtsg", fb_dtsg);
        } else {
            until.randomSleep(5000, 10000);
            urlGetFBDTSG = "https://mbasic.facebook.com/profile.php";
            httpGet = new HttpGet(urlGetFBDTSG);
            cookieHeader = new BasicHeader("Cookie", cookie);
            httpGet.setHeader(cookieHeader);
            httpGet.setHeader("authority", "https://mbasic.facebook.com");

            httpGet.setHeader("accept",
                    "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
            httpGet.setHeader("accept-language", "en-US,en;q=0.9");
            httpGet.setHeader("cache-control", "max-age=0");
            httpGet.setHeader("dpr", "1");
            httpGet.setHeader("sec-ch-prefers-color-scheme", "light");
            httpGet.setHeader("sec-ch-ua",
                    "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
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

            randomSleep(4000, 15000);
            response = ((HttpClient) httpClient).execute(httpGet);
            fb_dtsg = null;
            jazoest = null;
            statusLine = response.getStatusLine();
            statusCode = statusLine.getStatusCode();

            // tesst
            headers = response.getAllHeaders();
            urlRiderect = "";
            for (Header header : headers) {
                String name = header.getName().toString().trim();
                if (name.equals("Request URL")) {
                    // System.out.println("Header Value: " + header.getValue());
                    urlRiderect = header.getValue();
                }
                if (name.equals("Location")) {
                    // System.out.println("Header Value: " + header.getValue());
                    urlRiderect = header.getValue();
                }
            }

            if (urlRiderect.contains("956"))
                throw new Exception("Checkpoint 956");
            if (urlRiderect.contains("282"))
                throw new Exception("Checkpoint 282");
            if (urlRiderect.contains("login"))
                throw new Exception("Bat Login");

            htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            if (htmlContent != null) {
                doc = Jsoup.parse(htmlContent);
                if (!htmlContent.contains("jazoest")) {
                    System.out.println("Vao log roi");
                    until.logger(until.getUIDFromCookie(cookie) + "Loi da cookie" + "\n" + htmlContent);
                    System.out.println(htmlContent);

                    System.out.println(until.getUIDFromCookie(cookie) + " Bi da Login" + statusCode + urlRiderect);
                }
                inputElementFBDTSG = doc.select("input[name=fb_dtsg]").first();
                fb_dtsg = inputElementFBDTSG.attr("value");
                inputElementJAZOEST = doc.select("input[name=jazoest]").first();
                jazoest = inputElementJAZOEST.attr("value");
                mapInforDTSG.put("jazoest", jazoest);
                mapInforDTSG.put("fb_dtsg", fb_dtsg);
            } else {
                throw new Exception("Loi chua xac dinh get DTSG");
            }
        }

        return mapInforDTSG;
    }

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 2) + minDelay;
        Thread.sleep(delay);
    }

    public static Map<String, String> scanInforGroup(HttpClient httpClient, String cookieUser, String userAgent,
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

        JSONObject jsonObject;
        if (responeString.contains("error")) {
            if (responeString.contains(StatusScanInfosCookie.BlockSpeedCookie + "")) {
                System.out.println("Block cookie");

            }
            System.out.println("Loi truy van");
            until.logger(responeString);

            throw new Exception("Loi nay");

        } else {

            jsonObject = new JSONObject(responeString);

            JSONObject inforGroupsJson = jsonObject.getJSONObject("data").getJSONObject("group");
            Boolean becomAdmin = false;
            int memberCount = inforGroupsJson.getJSONObject("group_member_profiles").getInt("count");
            int adminCount = inforGroupsJson.getJSONObject("admin_and_moderator_profiles").getInt("count");
            if (!inforGroupsJson.get("if_viewer_can_claim_adminship").toString().equals("null")) {
                becomAdmin = true;
            }
            Object hasBecomAdmin = inforGroupsJson.get("if_viewer_can_claim_adminship");
            mapInforGr.put("MEMBER_COUNT", memberCount + "");
            mapInforGr.put("ADMIN_COUNT", adminCount + "");
            mapInforGr.put("BECOME_ADMIN", becomAdmin + "");
        }

        return mapInforGr;
    }

    public static Map<String, String> joinGroups(HttpClient httpClient, String cookieUser, String userAgent,
            String uidGroup,
            String uidUser, String fb_dtsg, String jazoest) throws ClientProtocolException, IOException {
        Map<String, String> mapInforJoinGr = new HashMap<>();

        String urlJoinGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        urlReferRer = urlReferRer.replace("UID", uidGroup);
        HttpPost httpPost = new HttpPost(urlJoinGroup);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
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
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupCometJoinForumMutation");
        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=r&__hs=19665.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1009699624&__s=vcvfy5:nmdpew:x1jr31&__hsi=7297686057724975740&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&lsd=9nMBfKlNLoTNd_AMdfxW30&__aaid=0&__spin_b=trunk&qpl_active_flow_ids=431626709&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupCometJoinForumMutation&variables={\"feedType\":\"DISCUSSION\",\"groupID\":\"GROUPIDD\",\"imageMediaType\":\"image/x-auto\",\"input\":{\"action_source\":\"GROUP_MALL\",\"attribution_id_v2\":\"CometGroupMembersAdminsRoot.react,comet.group.members.admins,via_cold_start,1699124943073,395812,,\",\"group_id\":\"GROUPIDD\",\"group_share_tracking_params\":{\"app_id\":\"2220391788200892\",\"exp_id\":\"undefined\",\"is_from_share\":false},\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"inviteShortLinkKey\":null,\"isChainingRecommendationUnit\":false,\"scale\":1,\"source\":\"GROUP_MALL\",\"renderLocation\":\"group_mall\",\"__relay_internal__pv__GroupsCometGroupChatLazyLoadLastMessageSnippetrelayprovider\":false}&server_timestamps=true&doc_id=7207621629270215&fb_api_analytics_tags=[\"qpl_active_flow_ids=431626709\"]";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity = new StringEntity(requestBody);
        httpPost.setEntity(entity);

        HttpResponse response = httpClient.execute(httpPost);
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        String responeString = EntityUtils.toString(response.getEntity());

        JSONObject jsonObject;
        mapInforJoinGr.put("UIDUSER", uidUser);
        mapInforJoinGr.put("UIDGROUP", uidGroup);
        if (statusCode != 200) {
            mapInforJoinGr.put("STATUS", "false");
            mapInforJoinGr.put("MESSAGE", statusCode + " Loi join group chua check");
            return mapInforJoinGr;
        }
        if (responeString.contains("errors")) {
            until.logger("until join groups loi \n" + responeString);
            jsonObject = new JSONObject(responeString);
            JSONArray arrErrors = jsonObject.getJSONArray("errors");
            String errorSummary = arrErrors.getJSONObject(0).getString("summary") != null
                    ? arrErrors.getJSONObject(0).getString("summary")
                    : "Loi chua check duoc, khong co sumary";
            mapInforJoinGr.put("STATUS", "false");
            mapInforJoinGr.put("MESSAGE", errorSummary);

            return mapInforJoinGr;

        } else if (responeString.contains("group_request_to_join") && responeString.contains("viewer")) {
            mapInforJoinGr.put("STATUS", "true");
            return mapInforJoinGr;

        } else {
            mapInforJoinGr.put("STATUS", "false");
            mapInforJoinGr.put("MESSAGE", "Loi join groups until chua check");
            return mapInforJoinGr;
        }
    }

    // Lấy tất cả nhóm đã tham gia , có đếm count

    public static Set<String> getGroupsJoinedSortByDate(HttpClient httpClient, String cookieUser, String userAgent,
            String uidUser, int count, String fb_dtsg, String jazoest) throws Exception {
        Set<String> setGroupsJoined = new HashSet<>();
        String urlGraph = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/joins/?nav_source=tab";
        HttpPost httpPost = new HttpPost(urlGraph);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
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
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometAllJoinedGroupsSectionPaginationQuery");
        // httpPost.setHeader("x-fb-lsd", "nwQfcZOVnWskPHqmYflgzK");
        // String requestBody =
        // "av=UIDUSER&__user=UIDUSER&__a=1&__req=v&__hs=19680.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1009980116&__hsi=7303048037921209054&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_r=1009980116&__spin_b=trunk&__spin_t=1700373375&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAllJoinedGroupsSectionPaginationQuery&variables={\"count\":COUNT,\"cursor\":null,\"ordering\":[\"viewer_added\"],\"scale\":1}&server_timestamps=true&doc_id=6009728632468556";
        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=v&__hs=19680.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAllJoinedGroupsSectionPaginationQuery&variables={\"count\":COUNT,\"cursor\":null,\"ordering\":[\"viewer_added\"],\"scale\":1}&server_timestamps=true&doc_id=6009728632468556";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("COUNT", count + "");
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity = new StringEntity(requestBody);
        httpPost.setEntity(entity);
        HttpResponse response = httpClient.execute(httpPost);
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        String responeString = EntityUtils.toString(response.getEntity());
        // if (responeString.contains("error") || statusCode != 200) {
        // throw new Exception("Loi get list groups join");
        // }

        JSONObject jsonObject = new JSONObject(responeString);
        JSONArray arrayGroupsJoined = new JSONArray(
                jsonObject.getJSONObject("data").getJSONObject("viewer").getJSONObject("all_joined_groups")
                        .getJSONObject("tab_groups_list").getJSONArray("edges"));
        for (int i = 0; i < arrayGroupsJoined.length(); i++) {
            JSONObject node = arrayGroupsJoined.getJSONObject(i).getJSONObject("node");
            String id = node.getString("id");
            String name = node.getString("name");
            // String inforGroup = id + "|name: " + name;
            String inforGroup = id;

            setGroupsJoined.add(inforGroup);
        }
        return setGroupsJoined;

    }

    public static void logger(String message) {
        String fileLogURL = "./log.txt";
        LocalDate currentDate = LocalDate.now();
        String lineDash = "____________________________________________________________";
        String messageError = "\n" + lineDash + "\n" + currentDate + "\n" + message + "\n" + lineDash;
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(
                                fileLogURL,
                                true),
                        StandardCharsets.UTF_8))) {

            writer.println(messageError);
            writer.flush();

        } catch (IOException e) {
            System.out.println("Log File ERROR");
            e.printStackTrace();
        }

    }

    public static String getUIDFromCookie(String cookie) {
        String UID = "";
        String uidUserArr[] = cookie.split(";");
        for (String uid : uidUserArr) {
            if (uid.contains("c_user")) {
                UID = uid.split("=")[1];
            }
        }
        return UID;
    }

    public static Map<String, String> getGroupsNonAdmin(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser, String endCursor)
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
        httpPost.setHeader("x-fb-friendly-name", "GroupsLeftRailYourGroupsPaginatedQuery");

        String requestBody = "";
        // Truong hop khong truyen cusor và count se tra ve 50 uid
        if (endCursor == "fisrt") {
            requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=39&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_r=1010190079&__spin_b=trunk&__spin_t=1701723485&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsLeftRailYourGroupsPaginatedQuery&variables={\"listType\":\"NON_ADMIN_MODERATOR_GROUPS\",\"scale\":1}&server_timestamps=true&doc_id=9822178014474235";

        } else {
            requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=39&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_r=1010190079&__spin_b=trunk&__spin_t=1701723485&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsLeftRailYourGroupsPaginatedQuery&variables={\"cursor\":\"CURSORRR\",\"listType\":\"NON_ADMIN_MODERATOR_GROUPS\",\"scale\":1}&server_timestamps=true&doc_id=9822178014474235";
        }
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", FBDTSG);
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
            JSONArray adgeArray = jsonObject.getJSONObject("data").getJSONObject("viewer")
                    .getJSONObject("groups_tab").getJSONObject("tab_groups_list").getJSONArray("edges");
            JSONObject page_infor = jsonObject.getJSONObject("data").getJSONObject("viewer")
                    .getJSONObject("groups_tab").getJSONObject("tab_groups_list").getJSONObject("page_info");
            hasNextPage = page_infor.getBoolean("has_next_page");
            endCursor = page_infor.getString("end_cursor");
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

    public static Set<String> loopGetUIDGroupsNonAdmins(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser)
            throws Exception {
        String endCursor = "";
        Boolean hasNextPage = true;
        Set<String> dataUIDAll = new HashSet<>();
        String[] arrUID = null;
        Map<String, String> mapInfoScanUIDNonAdmin = new HashMap<>();
        String dataUID = "";
        mapInfoScanUIDNonAdmin = getGroupsNonAdmin(httpClient, cookie, userAgent, FBDTSG, jazoest,
                uidUser, "fisrt");
        dataUID = mapInfoScanUIDNonAdmin.get("DATAUID");
        endCursor = mapInfoScanUIDNonAdmin.get("CURSOR");
        hasNextPage = Boolean.parseBoolean(mapInfoScanUIDNonAdmin.get("HAS_NEXTPAGE"));

        arrUID = dataUID.split("\\|");
        for (String uid : arrUID) {
            dataUIDAll.add(uid);
        }

        while (hasNextPage != false) {
            until.randomSleep(4000, 10000);
            try {
                mapInfoScanUIDNonAdmin = getGroupsNonAdmin(httpClient, cookie, userAgent, FBDTSG, jazoest,
                        uidUser, endCursor);
                dataUID = mapInfoScanUIDNonAdmin.get("DATAUID");
                endCursor = mapInfoScanUIDNonAdmin.get("CURSOR");
                hasNextPage = Boolean.parseBoolean(mapInfoScanUIDNonAdmin.get("HAS_NEXTPAGE"));

                arrUID = dataUID.split("\\|");
                for (String uid : arrUID) {
                    dataUIDAll.add(uid);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        return dataUIDAll;
    }

    public static String inviteAdmin(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser, String uidUserTarget, String uidGroups)
            throws ClientProtocolException, IOException {

        String urlGraph = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UIDGROUP/people";
        urlReferRer = urlReferRer.replace("UIDGROUP", uidGroups);
        HttpPost httpPost = new HttpPost(urlGraph);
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
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometMembersInviteAdminMutation");

        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=q&dpr=1&__ccg=EXCELLENT&__rev=1011102898&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometMembersInviteAdminMutation&variables={\"groupID\":\"UIDGROUP\",\"memberID\":\"UIDTARGET\",\"input\":{\"action_source\":\"MEMBER_LIST\",\"admin_type\":\"admin\",\"group_id\":\"UIDGROUP\",\"user_id\":\"UIDTARGET\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"scale\":1,\"isContextualProfile\":false}&server_timestamps=true&doc_id=24726722463608629";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", FBDTSG);
        requestBody = requestBody.replace("UIDTARGET", uidUserTarget);
        requestBody = requestBody.replace("UIDGROUP", uidGroups);

        HttpEntity entity = new StringEntity(requestBody);
        httpPost.setEntity(entity);
        HttpResponse response = httpClient.execute(httpPost);

        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        String responeString = EntityUtils.toString(response.getEntity());
        if (responeString.contains(uidGroups) && responeString.contains("count")) {
            return true + " " + uidUserTarget;
        }

        return false + " " + uidUserTarget;
    }

    public static Map<String, String> getFBDTSG2(HttpClient httpClient, String cookie, String userAgent,
            String urlGetFBDTSG)
            throws Exception {
        Map<String, String> mapInforDTSG = new HashMap<>();

        // String urlGetFBDTSG = "https://mbasic.facebook.com";
        HttpGet httpGet = new HttpGet(urlGetFBDTSG);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("authority", "https://mbasic.facebook.com");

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

        randomSleep(4000, 15000);
        HttpResponse response = ((HttpClient) httpClient).execute(httpGet);
        String fb_dtsg = null;
        String jazoest = null;
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();

        // tesst
        Header[] headers = response.getAllHeaders();
        String urlRiderect = "";
        for (Header header : headers) {
            String name = header.getName().toString().trim();
            if (name.equals("Request URL")) {
                // System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
            if (name.equals("Location")) {
                // System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
        }

        if (urlRiderect.contains("956"))
            throw new Exception("Checkpoint 956");
        if (urlRiderect.contains("282"))
            throw new Exception("Checkpoint 282");
        if (urlRiderect.contains("login"))
            throw new Exception("Bat Login");

        String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
        Document doc = Jsoup.parse(htmlContent);
        Element inputElementFBDTSG = doc.select("input[name=fb_dtsg]").first();
        Element inputElementJAZOEST = doc.select("input[name=jazoest]").first();

        if (inputElementFBDTSG != null && inputElementJAZOEST != null) {
            fb_dtsg = inputElementFBDTSG.attr("value");
            jazoest = inputElementJAZOEST.attr("value");
            mapInforDTSG.put("jazoest", jazoest);
            mapInforDTSG.put("fb_dtsg", fb_dtsg);
        }

        return mapInforDTSG;
    }

    // Quet thong tin group su dung graph coookie (de bi block)
    public static String scanInforGroupGraphpAPI(HttpClient httpClient, String cookieUser,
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

    public static Connection connectDataBase(String url, String userName, String passWord) {
        try {
            Connection connection = DriverManager.getConnection(url, userName, passWord);
            return connection;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Map<String, String> getFBDTSG3(HttpClient httpClient, String cookie, String userAgent,
            String urlGetFBDTSG)
            throws Exception {
        Map<String, String> mapInforDTSG = new HashMap<>();

        // String urlGetFBDTSG = "https://facebook.com";
        HttpGet httpGet = new HttpGet(urlGetFBDTSG);
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("authority", "https://facebook.com");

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
        httpGet.setHeader("user-agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/107.0.5091.97 Safari/537.36");
        httpGet.setHeader("viewport-width", "564");

        randomSleep(4000, 15000);
        HttpResponse response = ((HttpClient) httpClient).execute(httpGet);
        String fb_dtsg = null;
        String jazoest = null;
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();

        // tesst
        Header[] headers = response.getAllHeaders();
        String urlRiderect = "";
        for (Header header : headers) {
            String name = header.getName().toString().trim();
            if (name.equals("Request URL")) {
                // System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
            if (name.equals("Location")) {
                // System.out.println("Header Value: " + header.getValue());
                urlRiderect = header.getValue();
            }
        }

        if (urlRiderect.contains("956"))
            throw new Exception("Checkpoint 956");
        if (urlRiderect.contains("282"))
            throw new Exception("Checkpoint 282");
        if (urlRiderect.contains("login"))
            throw new Exception("Bat Login");

        String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");

        jazoest = htmlContent.substring(htmlContent.indexOf("15&jazoest") + 11,
                htmlContent.indexOf("\",\"", htmlContent.indexOf("15&jazoest")) + 11);

        fb_dtsg = htmlContent.substring(htmlContent.indexOf("token\":\"NA") + 8,
                htmlContent.indexOf("\"", htmlContent.indexOf("token\":\"NA") + 10));
        mapInforDTSG.put("jazoest", jazoest);
        mapInforDTSG.put("fb_dtsg", fb_dtsg);

        return mapInforDTSG;
    }

    public static Map<String, String> getAllUIDGroups(HttpClient httpClient, String cookie,
            String userAgent, String FBDTSG, String jazoest, String uidUser, String endCursor)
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
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometAllJoinedGroupsSectionPaginationQuery");

        String requestBody = "";

        requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=2p&dpr=1&__ccg=EXCELLENT&__rev=1013912855&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAllJoinedGroupsSectionPaginationQuery&variables={\"count\":20,\"cursor\": \"CURSORRR\",\"ordering\":[\"integrity_signals\"],\"scale\":1}&server_timestamps=true&doc_id=6009728632468556";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("FBDTSG", FBDTSG);
        requestBody = requestBody.replace("CURSORRR", endCursor);
        System.out.println("_" + requestBody);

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
            endCursor = page_infor.getString("end_cursor");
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

    // Bỏ lưu trữ nhóm
    public static String unarrchiveGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        String urlAPI = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com";
        urlReferRer = urlReferRer.replace("UIDGROUP", uidGroup);
        HttpPost httpPost = new HttpPost(urlAPI);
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
        httpPost.setHeader("x-fb-friendly-name", "useGroupUnarchiveMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=1e&__hs=19957.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=GOOD&__s=dxl4cf:basqpp:ppu5o5&__hsi=7405966002276463525&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=useGroupUnarchiveMutation&variables={\"currentSection\":null,\"input\":{\"group_id\":\"GROUPIDD\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"inviteShortLinkKey\":null,\"imageMediaType\":\"image/x-auto\",\"isChainingRecommendationUnit\":false,\"scale\":1,\"groupID\":\"GROUPIDD\"}&server_timestamps=true&doc_id=8029813637109486";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        if (responseBody.contains("is_archived\":false")) {
            return "true";
        }
        //
        return "false";

    }

    public static String outGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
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

    // Get Status Group
    public static String getStatusGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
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
        httpPost.setHeader("x-fb-friendly-name", "IntegrityHubProfileStatusRootQuery");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=22&__hs=19990.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=IntegrityHubProfileStatusRootQuery&variables={\"profile_id\":\"GROUPIDD\",\"scale\":1}&server_timestamps=true&doc_id=7939781586090496";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        String textStatusGroup = "";

        try {

            JSONObject jsonObject = new JSONObject(responseBody);

            textStatusGroup = jsonObject.getJSONObject("data").getJSONObject("cix_screen_profile_status")
                    .getJSONObject("view_model").getJSONObject("integrity_status").getJSONObject("body")
                    .getString("text");

            // return mapInforScanUID;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return textStatusGroup;
    }

    // Get list Inited Admin Group
    public static ArrayList<String> getAdminInvite(HttpClient httpClient, String uidGroup, String uidUser,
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
                "GroupsCometRoleCandidateSuggestionsDetailViewSeeAllInvitesDialogQuery");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=29&__hs=19990.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1016746436&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometRoleCandidateSuggestionsDetailViewSeeAllInvitesDialogQuery&variables={\"groupID\":\"GROUPIDD\",\"scale\":1}&server_timestamps=true&doc_id=7735018659866869";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        ArrayList<String> listAdminInvited = new ArrayList<>();

        try {

            JSONObject jsonObject = new JSONObject(responseBody);
            JSONArray arrayInfosAdminInvited = jsonObject.getJSONObject("data").getJSONObject("group")
                    .getJSONObject("adminInvites").getJSONArray("edges");
            for (int i = 0; i < arrayInfosAdminInvited.length(); i++) {
                String id = arrayInfosAdminInvited.getJSONObject(i).getJSONObject("node")
                        .getJSONObject("invited_member").get("id").toString();
                listAdminInvited.add(id);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return listAdminInvited;
    }

    // Get list Inited Admin Group
    public static String removeInviteAdmin(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String uidUserRemoveInvite) throws ClientProtocolException, IOException {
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
                "GroupsCometCancelPendingAdminshipInvitationMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=10&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometCancelPendingAdminshipInvitationMutation&variables={\"groupID\":\"GROUPIDD\",\"memberID\":\"UID_USER_REMOVE_INVITE\",\"input\":{\"action_source\":\"MEMBER_LIST\",\"group_id\":\"GROUPIDD\",\"pending_adminship_member_id\":\"UID_USER_REMOVE_INVITE\",\"pending_adminship_type\":\"ADMIN\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"scale\":1,\"isContextualProfile\":false}&server_timestamps=true&doc_id=27079032861710436";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("UID_USER_REMOVE_INVITE", uidUserRemoveInvite);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (requestBody.contains("{\"data\":{\"group_cancel_pending_adminship_invitation\":")) {
            return "rm " + uidUserRemoveInvite;
        }
        return uidUserRemoveInvite;
    }

    // Becom admin Page
    public static String becomeAdminUsePage(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        String urlClaimGroups = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID/members";
        urlReferRer = urlReferRer.replace("UID", uidGroup);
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
        // httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "useGroupsCometAcceptAdminshipInvitationMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=l&dpr=1&__ccg=EXCELLENT&__rev=1017119691&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&qpl_active_flow_ids=25305590&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=useGroupsCometAcceptAdminshipInvitationMutation&variables={\"input\":{\"admin_type\":\"ADMIN\",\"group_id\":\"GROUPIDD\",\"source\":\"COMET_GROUP_PAGE\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"inviteShortLinkKey\":null,\"scale\":1,\"__relay_internal__pv__GroupsCometGroupChatLazyLoadLastMessageSnippetrelayprovider\":false}&server_timestamps=true&doc_id=8199442433487696&fb_api_analytics_tags=[\"qpl_active_flow_ids=25305590\"]";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        // Check lai
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        if (responseBody.contains("A server error field_exception occured.")) {
            // until.logger(uidUser + " Becom admin False + " + statusCode + "\n" +
            // responseBody);

            return "false";

        } else if (responseBody.contains("Please review your account")) {
            // until.logger(uidUser + "_______Check Admin" + "\n" + responseBody);

            return "checkpoint";
        } else if (responseBody.contains("group_accept_admin_invite\":{\"group\":")) {

            return "true";
        } else if (responseBody.contains(":1357053,")) {
            return "checkpoint";

        } else {

            until.logger(uidUser + " Becom admin khong xac dinh + " + statusCode + "\n" + responseBody);
            return "khong xac dinh";
        }

    }

    // Join Use Page Profile
    public static String joinGroupsUsePage(HttpClient httpClient, String cookieUser, String userAgent,
            String uidGroup,
            String uidUser, String fb_dtsg, String jazoest) throws ClientProtocolException, IOException {
        Map<String, String> mapInforJoinGr = new HashMap<>();

        String urlJoinGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        urlReferRer = urlReferRer.replace("UID", uidGroup);
        HttpPost httpPost = new HttpPost(urlJoinGroup);
        Header cookieHeader = new BasicHeader("Cookie", cookieUser);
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
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupCometJoinForumMutation");
        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=1b&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupCometJoinForumMutation&variables={\"feedType\":\"DISCUSSION\",\"groupID\":\"GROUPIDD\",\"imageMediaType\":\"image/x-auto\",\"input\":{\"action_source\":\"GROUP_MALL\",\"attribution_id_v2\":\"CometGroupDiscussionRoot.react,comet.group,unexpected,1728333737406,403832,2361831622,,;CometGroupMembersAdminsRoot.react,comet.group.members.admins,via_cold_start,1728333728505,384007,,,\",\"group_id\":\"GROUPIDD\",\"group_share_tracking_params\":{\"app_id\":\"2220391788200892\",\"exp_id\":\"null\",\"is_from_share\":false},\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"2\"},\"inviteShortLinkKey\":null,\"isChainingRecommendationUnit\":false,\"scale\":1,\"source\":\"GROUP_MALL\",\"renderLocation\":\"group_mall\",\"__relay_internal__pv__GroupsCometRelatedGroupsDataSourcerelayprovider\":true,\"__relay_internal__pv__GroupsCometGroupChatLazyLoadLastMessageSnippetrelayprovider\":false}&server_timestamps=true&doc_id=9223454507715963&fb_api_analytics_tags=[\"qpl_active_flow_ids=25305590\\";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        HttpEntity entity = new StringEntity(requestBody);
        httpPost.setEntity(entity);

        HttpResponse response = httpClient.execute(httpPost);
        StatusLine statusLine = response.getStatusLine();
        int statusCode = statusLine.getStatusCode();
        String responeString = EntityUtils.toString(response.getEntity());

        JSONObject jsonObject;
        mapInforJoinGr.put("UIDUSER", uidUser);
        mapInforJoinGr.put("UIDGROUP", uidGroup);
        // System.out.println(responeString);

        if (responeString.contains("group_request_to_join") && responeString.contains("viewer")) {
            return "true";

        }
        return "false";
    }

    // get insights groups
    public static String getInsights(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {

        Instant thoi_diem_hien_tai = Instant.now();
        long timestampNow = thoi_diem_hien_tai.getEpochSecond() - (24 * 60 * 60);
        String endTime = timestampNow + "";
        long startTimeLong = timestampNow - (30 * 24 * 60 * 60);
        String startTime = startTimeLong + "";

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
                "GroupsCometForumInsightsGrowthRootQuery");

        // String requestBody =
        // "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=n&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometForumInsightsGrowthRootQuery&variables={\"audienceFilter\":\"EVERYONE\",\"currentGroupID\":\"GROUPIDD\",\"endTime\":1729270799,\"includeChildGroupMetrics\":true,\"startTime\":1726851599}&server_timestamps=true&doc_id=6380472982017708";
        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=n&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometForumInsightsGrowthRootQuery&variables={\"audienceFilter\":\"EVERYONE\",\"currentGroupID\":\"GROUPIDD\",\"endTime\":1729270799,\"includeChildGroupMetrics\":true,\"startTime\":1726851599}&server_timestamps=true&doc_id=6380472982017708";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("END_TIMEE", endTime);
        requestBody = requestBody.replace("START_TIMEE", startTime);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        String instightsDetail = "";
        try {
            // TODO:
            JSONObject jsonObject = new JSONObject(responseBody);
            JSONObject group_insights = jsonObject.getJSONObject("data").getJSONObject("group")
                    .getJSONObject("group_insights");
            String total_joined_count = group_insights.get("total_joined_count") + "";
            String joined_count_delta = group_insights.get("joined_count_delta") + "";
            double double_joined_count_delta = Double.parseDouble(joined_count_delta);

            String daily_post_comment_count = group_insights.get("daily_post_comment_count") + "";
            String post_comment_count_delta = group_insights.getInt("post_comment_count_delta") + "";
            double double_post_comment_count_delta = Double.parseDouble(post_comment_count_delta);

            String total_view_count = group_insights.get("total_view_count") + "";
            String view_count_delta = group_insights.get("view_count_delta") + "";
            double double_view_count_delta = Double.parseDouble(view_count_delta) * 100;
            int int_view_count_delta = (int) Math.round(double_view_count_delta);

            instightsDetail = "View: " + total_view_count + " - Growth: " + int_view_count_delta + "| Join count: "
                    + total_joined_count;
            if (int_view_count_delta > 100 || Integer.parseInt(total_joined_count) > 10000) {
                instightsDetail += "| An De Xuat Roi >>>>>";

            }
            return instightsDetail;

        } catch (Exception e) {
            return instightsDetail;
        }
    }

    // Tạm dừng nhóm
    public static String FreezeGroup(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {

        Instant thoi_diem_hien_tai = Instant.now();
        long endTimeLong = thoi_diem_hien_tai.getEpochSecond() + (30 * 24 * 60 * 60);
        String endTimeString = endTimeLong + "";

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
                "GroupsCometFreezeGroupMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=27&dpr=1&__ccg=EXCELLENT&__rev=1017621113&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometFreezeGroupMutation&variables={\"currentSection\":null,\"feedbackSource\":null,\"feedLocation\":null,\"focusCommentID\":null,\"groupID\":\"GROUPIDD\",\"hasHoistStories\":false,\"hoistStoriesCount\":0,\"hoistStories\":[],\"imageMediaType\":\"image/x-auto\",\"input\":{\"announcement\":\"\",\"group_id\":\"GROUPIDD\",\"resume_date\":END_TIMEE,\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"1\"},\"inviteShortLinkKey\":null,\"isChainingRecommendationUnit\":false,\"privacySelectorRenderLocation\":\"COMET_STREAM\",\"renderLocation\":\"group\",\"scale\":1,\"shouldDeferMainFeed\":false,\"sortingSetting\":null,\"useDefaultActor\":false,\"__relay_internal__pv__GroupsCometLazyLoadFeaturedSectionrelayprovider\":false,\"__relay_internal__pv__EventCometCardImage_prefetchEventImagerelayprovider\":true,\"__relay_internal__pv__GHLShouldChangeAdIdFieldNamerelayprovider\":false,\"__relay_internal__pv__GHLShouldChangeSponsoredDataFieldNamerelayprovider\":true,\"__relay_internal__pv__CometImmersivePhotoCanUserDisable3DMotionrelayprovider\":false,\"__relay_internal__pv__IsWorkUserrelayprovider\":false,\"__relay_internal__pv__IsMergQAPollsrelayprovider\":false,\"__relay_internal__pv__FBReelsMediaFooter_comet_enable_reels_ads_gkrelayprovider\":true,\"__relay_internal__pv__CometUFIReactionsEnableShortNamerelayprovider\":false,\"__relay_internal__pv__CometUFIShareActionMigrationrelayprovider\":true,\"__relay_internal__pv__IncludeCommentWithAttachmentrelayprovider\":true,\"__relay_internal__pv__StoriesArmadilloReplyEnabledrelayprovider\":true,\"__relay_internal__pv__GroupsCometGroupChatLazyLoadLastMessageSnippetrelayprovider\":false,\"__relay_internal__pv__GroupsCometRelatedGroupsDataSourcerelayprovider\":false}&server_timestamps=true&doc_id=27425185163763008";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("END_TIMEE", endTimeString);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("\"data\":{\"group_freeze\"")) {
            return "true";

        }
        return "false";
    }

    // Bật Chế độ phê duyệt bài viết
    public static String postApprovalModeSetting(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, boolean isPostApproval) throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        String post_APPROVAL_MODE_Value = "OFF";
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
                "useGroupsCometPostApprovalModeSettingMutation");

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=67&dpr=1&__ccg=EXCELLENT&__rev=1017621113&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=useGroupsCometPostApprovalModeSettingMutation&variables={\"input\":{\"client_mutation_id\":\"8\",\"actor_id\":\"UIDUSER\",\"group_id\":\"GROUPIDD\",\"setting_type\":\"POST_APPROVAL_MODE\",\"string_value\":\"APPROVAL_MODEEE\"}}&server_timestamps=true&doc_id=6971985732911115";

        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        if (isPostApproval) {
            post_APPROVAL_MODE_Value = "ALL_POSTS";
        }
        requestBody = requestBody.replace("APPROVAL_MODEEE", post_APPROVAL_MODE_Value);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("group_update_setting")) {
            return "true";

        }
        return "false";
    }

    // Xóa bài chứa từ khóa
    public static String tuChoiBaiVietTheoTuKhoa(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commnadID, String sequenceID, ArrayList<String> listKeyWord)
            throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        String post_APPROVAL_MODE_Value = "OFF";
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
                "GroupsCometAAV5ApplySingleCriteriaMutation");

        String requestBody = "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=3t&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"DECLINE_PENDING_POST\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[LISTKEYY],\"string_input\":null},\"condition_type\":\"POST_CONTAINS_KEYWORDS\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"6\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8608182875904695";

        requestBody = requestBody.replace("UIDUSERR", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("COMMANDIDD", commnadID);
        requestBody = requestBody.replace("SEQUENCEIDD", sequenceID);

        String keyWords = "\"true\"";
        for (String key : listKeyWord) {

            keyWords += ",\"" + key + "\"";
        }

        keyWords = keyWords.replaceFirst(",$", "");
        // \"true\",\"message\",\"bless\"
        requestBody = requestBody.replace("LISTKEYY", keyWords);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        System.out.println(requestBody);
        System.out.println("======================");

        if (responseBody.contains("When should Admin Assist suspend a person?")) {
            return "true";

        }
        return "false";
    }

    // Từ chối bài chứa link
    public static String tuChoiBaiVietChuaLink(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commnadID, String sequenceID, ArrayList<String> listKeyWord)
            throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        String post_APPROVAL_MODE_Value = "OFF";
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
                "GroupsCometAAV5ApplySingleCriteriaMutation");

        // String requestBody =
        // "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=3t&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"DECLINE_PENDING_POST\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[LISTKEYY],\"string_input\":null},\"condition_type\":\"POST_CONTAINS_KEYWORDS\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"6\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8608182875904695";

        String requestBody = "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=3t&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"DECLINE_PENDING_POST\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[LISTKEYY],\"string_input\":null},\"condition_type\":\"TYPEEE\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"6\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8608182875904695";
        // POST_CONTAINS_LINK
        // POST_CONTAINS_KEYWORDS
        // POST_CONTAINS_CONTENT_RATED_BY_3PFC_AS_MISINFO

        requestBody = requestBody.replace("UIDUSERR", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("COMMANDIDD", commnadID);
        requestBody = requestBody.replace("SEQUENCEIDD", sequenceID);
        requestBody = requestBody.replace("TYPEEE", "POST_CONTAINS_LINK");

        String keyWords = "\"true\"";
        for (String key : listKeyWord) {
            keyWords += ",\"" + key + "\"";
        }
        keyWords = keyWords.replaceFirst(",$", "");
        // \"true\",\"message\",\"bless\"
        requestBody = requestBody.replace("LISTKEYY", keyWords);
        requestBody = requestBody.replace("LISTKEYY", "");

        System.out.println("======================");
        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("When should Admin Assist suspend a person?")) {
            return "true";

        }
        return "false";

    }

    // Từ chối bài chứa SĐT
    public static String tuChoiBaiVietChuaSDT(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commnadID, String sequenceID)
            throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        String post_APPROVAL_MODE_Value = "OFF";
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
                "GroupsCometAAV5ApplySingleCriteriaMutation");

        String requestBody = "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=54&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"DECLINE_PENDING_POST\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":\"QUFCb3Q6R3JvdXBBZG1pbkJvdENvbmRpdGlvbkJhc2U6ODI5NzIxNzA4MzcxNjI3OmRlY2xpbmVfcGVuZGluZ19wb3N0X2FjdGlvbjpncm91cF9hZG1pbl9ib3RfcG9zdF9jb250YWluc19waG9uZV9udW1iZXI6\",\"condition_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"GROUP_ADMIN_BOT_POST_CONTAINS_PHONE_NUMBER\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"7\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8691925020900135";
        // POST_CONTAINS_LINK
        // POST_CONTAINS_KEYWORDS
        // POST_CONTAINS_CONTENT_RATED_BY_3PFC_AS_MISINFO

        requestBody = requestBody.replace("UIDUSERR", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("COMMANDIDD", commnadID);
        requestBody = requestBody.replace("SEQUENCEIDD", sequenceID);
        requestBody = requestBody.replace("TYPEEE", "GROUP_ADMIN_BOT_POST_CONTAINS_PHONE_NUMBER");

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("When should Admin Assist suspend a person?")) {
            return "true";

        }
        return "false";

    }

    // Từ chối bài sai sự thật
    public static String tuChoiBaiVietSaiSuThat(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commnadID, String sequenceID, ArrayList<String> listKeyWord)
            throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        String post_APPROVAL_MODE_Value = "OFF";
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
                "GroupsCometAAV5ApplySingleCriteriaMutation");

        // String requestBody =
        // "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=3t&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"DECLINE_PENDING_POST\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[LISTKEYY],\"string_input\":null},\"condition_type\":\"POST_CONTAINS_KEYWORDS\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"6\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8608182875904695";

        String requestBody = "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=3t&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"DECLINE_PENDING_POST\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[LISTKEYY],\"string_input\":null},\"condition_type\":\"TYPEEE\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"6\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8608182875904695";
        // POST_CONTAINS_LINK
        // POST_CONTAINS_KEYWORDS
        // POST_CONTAINS_CONTENT_RATED_BY_3PFC_AS_MISINFO

        requestBody = requestBody.replace("UIDUSERR", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("COMMANDIDD", commnadID);
        requestBody = requestBody.replace("SEQUENCEIDD", sequenceID);
        requestBody = requestBody.replace("TYPEEE", "POST_CONTAINS_CONTENT_RATED_BY_3PFC_AS_MISINFO");

        String keyWords = "\"true\"";
        for (String key : listKeyWord) {
            keyWords += ",\"" + key + "\"";
        }
        keyWords = keyWords.replaceFirst(",$", "");
        // \"true\",\"message\",\"bless\"
        requestBody = requestBody.replace("LISTKEYY", keyWords);
        requestBody = requestBody.replace("LISTKEYY", "");

        System.out.println("======================");
        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("When should Admin Assist suspend a person?")) {
            return "true";

        }
        return "false";
    }

    // Chuyển file to List
    public static ArrayList<String> converFileToList(String Path) {
        Path pathFile = Paths.get(Path);
        ArrayList<String> list = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(pathFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(line);
            }
            return list;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    // lấy command id từ chối tự động post
    public static String getCommandIDPost(HttpClient httpClient, String uidGroup, String uidUser,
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

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=1b&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&__jssesw=1&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5RootGroupsContainerQuery&variables={\"automationTargetID\":\"GROUPIDD\",\"expandedCategory\":null,\"scale\":1,\"timeFilter\":\"TODAY\"}&server_timestamps=true&doc_id=9295077770520939";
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
                System.out.println(textManage);
                if (textManage.trim().contains("Manage posts")) {
                    System.out.println("vao dayne ==============");
                    String commandID = command_sequences_Array.getJSONObject(i).getJSONArray("command_sequences")
                            .getJSONObject(1).get("id") + "";
                    String commandSequenceID = command_sequences_Array.getJSONObject(i)
                            .getJSONArray("command_sequences")
                            .getJSONObject(0).get("id") + "";
                    return commandID + "|" + commandSequenceID;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // lấy command id quản lí commment
    public static String getCommandIDComment(HttpClient httpClient, String uidGroup, String uidUser,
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

        String requestBody = "av=UIDUSER&__aaid=0&__user=UIDUSER&__a=1&__req=1b&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&__jssesw=1&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5RootGroupsContainerQuery&variables={\"automationTargetID\":\"GROUPIDD\",\"expandedCategory\":null,\"scale\":1,\"timeFilter\":\"TODAY\"}&server_timestamps=true&doc_id=9295077770520939";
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
                System.out.println(textManage);
                if (textManage.trim().contains("Manage comments")) {
                    System.out.println("vao dayne ==============");
                    String commandID = command_sequences_Array.getJSONObject(i).getJSONArray("command_sequences")
                            .getJSONObject(0).get("id") + "";
                    String commandSequenceID = command_sequences_Array.getJSONObject(i)
                            .getJSONArray("command_sequences")
                            .getJSONObject(0).get("id") + "";
                    return commandID + "|" + commandSequenceID;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Từ chối comments từ khóa
    public static String tuChoiBinhLuanTuKhoa(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commnadID, String sequenceID, ArrayList<String> listKeyWord)
            throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        String post_APPROVAL_MODE_Value = "OFF";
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
                "GroupsCometAAV5ApplySingleCriteriaMutation");

        String requestBody = "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=1z&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"REMOVE_COMMENT\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_COMMENT\"}],\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[LISTKEYY],\"string_input\":null},\"condition_type\":\"COMMENT_CONTAINS_KEYWORDS\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"3\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8608182875904695";

        requestBody = requestBody.replace("UIDUSERR", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("COMMANDIDD", commnadID);
        requestBody = requestBody.replace("SEQUENCEIDD", sequenceID);

        String keyWords = "\"true\"";
        for (String key : listKeyWord) {
            keyWords += ",\"" + key + "\"";
        }
        keyWords = keyWords.replaceFirst(",$", "");
        // \"true\",\"message\",\"bless\"
        requestBody = requestBody.replace("LISTKEYY", keyWords);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("When should Admin Assist suspend a person?")) {
            return "true";

        }
        return "false";
    }

    // Từ chối comments chứa link
    public static String tuChoiBinhLuanChuaLink(HttpClient httpClient, String uidGroup, String uidUser,
            String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest, String commnadID, String sequenceID)
            throws ClientProtocolException, IOException {

        String urlOutGroup = "https://www.facebook.com/api/graphql/";
        String urlReferRer = "https://www.facebook.com/groups/UID";
        String post_APPROVAL_MODE_Value = "OFF";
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
                "GroupsCometAAV5ApplySingleCriteriaMutation");

        String requestBody = "av=UIDUSERR&__aaid=0&__user=UIDUSERR&__a=1&__req=1z&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometAAV5ApplySingleCriteriaMutation&variables={\"currentSection\":\"ADMIN_ASSISTANT\",\"input\":{\"action_type\":\"REMOVE_COMMENT\",\"automation_target_id\":\"GROUPIDD\",\"command_id\":\"COMMANDIDD\",\"command_sequence_id\":\"SEQUENCEIDD\",\"condition_object\":{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_COMMENT\"}],\"condition_id\":\"\",\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"COMMENT_CONTAINS_LINK\",\"enabled_by_source\":\"DEFAULT\"},\"content_object\":null,\"selected_chats_ids\":null,\"actor_id\":\"UIDUSERR\",\"client_mutation_id\":\"3\"},\"scale\":1,\"suggestionParams\":null}&server_timestamps=true&doc_id=8608182875904695";

        requestBody = requestBody.replace("UIDUSERR", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("COMMANDIDD", commnadID);
        requestBody = requestBody.replace("SEQUENCEIDD", sequenceID);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        if (responseBody.contains("When should Admin Assist suspend a person?")) {
            return "true";

        }
        return "false";
    }

}
