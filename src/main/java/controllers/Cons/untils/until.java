package controllers.Cons.untils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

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
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import controllers.ContainsVariable;

public class until {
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
                            .setSocketTimeout(60000)
                            .setConnectTimeout(60000)
                            .build())
                    .setProxy(proxyConfig)
                    .setDefaultRequestConfig(requestConfig)
                    // .setRedirectStrategy(new LaxRedirectStrategy())
                    .build();

        } else {
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(60000)
                    .setSocketTimeout(60000)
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
        Element inputElement = doc.select("input[name=fb_dtsg]").first();
        if (inputElement != null) {
            fb_dtsg = inputElement.attr("value");
            inputElement = doc.select("input[name=jazoest]").first();
            jazoest = inputElement.attr("value");
            mapInforDTSG.put("jazoest", jazoest);
            mapInforDTSG.put("fb_dtsg", fb_dtsg);
        } else {
            until.randomSleep(5000, 10000);
            urlGetFBDTSG = "https://mbasic.facebook.com/groups/699948463503110";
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
                inputElement = doc.select("input[name=fb_dtsg]").first();
                fb_dtsg = inputElement.attr("value");
                inputElement = doc.select("input[name=jazoest]").first();
                jazoest = inputElement.attr("value");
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
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay;
        Thread.sleep(delay);
    }

    public static Map<String, String> scanInforGroup(HttpClient httpClient, String cookieUser, String userAgent,
            String uidGroup,
            String uidUser, String fb_dtsg, String jazoest) throws Exception {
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
            responeString.replace("for (;;);", "");
            jsonObject = new JSONObject(responeString);
            int keyError = jsonObject.getInt("error");
            String errorDes = jsonObject.getString("errorDescription");
            throw new Exception(uidUser + " |KEY ERROR: " + keyError + " |DES: " + errorDes);
        }
        jsonObject = new JSONObject(responeString);
        JSONObject inforGroupsJson = jsonObject.getJSONObject("data").getJSONObject("group");
        Boolean becomAdmin = false;
        int memberCount = inforGroupsJson.getJSONObject("group_member_profiles").getInt("count");
        int adminCount = inforGroupsJson.getJSONObject("admin_and_moderator_profiles").getInt("count");
        if (!inforGroupsJson.get("if_viewer_can_claim_adminship").toString().equals("null")) {
            becomAdmin = true;
        }
        Object hasBecomAdmin = inforGroupsJson.get("if_viewer_can_claim_adminship");
        Map<String, String> mapInforGr = new HashMap<>();
        mapInforGr.put("MEMBER_COUNT", memberCount + "");
        mapInforGr.put("ADMIN_COUNT", adminCount + "");
        mapInforGr.put("BECOME_ADMIN", becomAdmin + "");

        return mapInforGr;
    }

}
