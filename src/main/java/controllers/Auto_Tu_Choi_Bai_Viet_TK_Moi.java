package controllers;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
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
import org.apache.http.NameValuePair;
import org.apache.http.StatusLine;
import org.apache.http.auth.AuthScope;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.checkerframework.checker.units.qual.s;
// import org.apache.http.util.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import controllers.Cons.untils.until;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;

public class Auto_Tu_Choi_Bai_Viet_TK_Moi implements Runnable {
    private String cookie;
    private String proxy;
    private String listUIDNoAdmins;
    private ArrayList<String> listFullInforPage;
    private ArrayList<String> listKeySpam;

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

    public Auto_Tu_Choi_Bai_Viet_TK_Moi(String cookie, String proxy, String listUIDNoAdmins, ArrayList<String> listFullInforPage,
            ArrayList<String> listKeySpam)
            throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listUIDNoAdmins = listUIDNoAdmins;
        this.listFullInforPage = listFullInforPage;
        this.listKeySpam = listKeySpam;

    }

    // Run ----------------------------
    @Override
    public void run() {

        ArrayList<String> listAdminBackup = new ArrayList<>();
        listAdminBackup.add(ContainsVariable.AdminAll);
        listAdminBackup.add(ContainsVariable.AdminAsia);
        listAdminBackup.add(ContainsVariable.AdminBackupAll1);
        listAdminBackup.add(ContainsVariable.AdminBackupAll2);
        listAdminBackup.add(ContainsVariable.AdminBackupAll3);
        listAdminBackup.add(ContainsVariable.AdminBackupAll4);
        listAdminBackup.add(ContainsVariable.AdminGlobalTinyAll);
        listAdminBackup.add(ContainsVariable.AdminIndonexia);
        listAdminBackup.add(ContainsVariable.AdminPhilip);
        listAdminBackup.add(ContainsVariable.AdminThailand);
        listAdminBackup.add(ContainsVariable.AdminUS_EU);
        listAdminBackup.add(ContainsVariable.AdminVNBe);
        listAdminBackup.add(ContainsVariable.AdminUS_Latin);
        listAdminBackup.add(ContainsVariable.AdminVNBe);
        listAdminBackup.add("61557988473386");
        listAdminBackup.add("61551674947313");
        listAdminBackup.add("61555687337638");
        listAdminBackup.add("61558256843324");
        listAdminBackup.add("100041041322000");
        listAdminBackup.add("100010096576195");
        listAdminBackup.add("61558246886705");
        listAdminBackup.add("61558810441602");
        listAdminBackup.add("61564064188005");
        listAdminBackup.add("61555282831599");
        listAdminBackup.add("100087161461616");
        listAdminBackup.add("61567938462647");
        listAdminBackup.add("61568522103136");
        listAdminBackup.add("61565814236296");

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
            mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent, "https://mbasic.facebook.com");

            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(1000, 3000);

                System.out.println(uidUser + " Khong lay dc dtsg 4");

                mapInforDTSG = until.getFBDTSG3(httpClient, cookie, userAgent,
                        "https://www.facebook.com/");

            }
            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");
            System.out.println(uidUser + " get fb_dtsg success");

            until.randomSleep(3000, 5000);
            Set<String> myGroups = null;
            if (this.cookie.split("\\|").length == 3) {
                System.out.println("lay theo cach moi");
                myGroups = until.getGroupsJoinedSortByDate(httpClient, cookieUser,
                        userAgent, uidUser, 1000, fb_dtsg, jazoest);
            } else {
                myGroups = getUIDMyGroups(httpClient, cookieUser, userAgent, uidUser, fb_dtsg, jazoest);

            }
            System.out.println(myGroups);
            Map<String, String> mapInforGroup = new HashMap<>();
            String inforGroup = "";
            String insight = "";
            for (String uid : myGroups) {
                String tuChoiBaiChuaLinkVaChiaSe = "";
                String tuChoiBaiVietFakeAccKhongAnhVaMoiTao = "";
                String tuChoiBaiVietSpam = "";
                String tuChoiBaiVietNeuTaiKhoanMoi = "";
                String tuChoiBaiVietBiBaoCao = "";
                String tuChoiBaiVietDangAnDanh = "";
                String tuChoiBaiVietSaiSuThat = "";
                String tuChoiBinhLuanChuaLink = "";
                String statusBackupPage = "";
                String tuChoiTinNhanSpam = "";
                String tuChoiBinhLuanSpam = "";

                until.unarrchiveGroup(httpClient, uid, uidUser, cookieUser, userAgent, fb_dtsg, jazoest);
                String comamdIDPost = "";
                String comamdIDCommnet = "";
                for (String uiddup : myGroups) {
                    comamdIDPost = until.getCommandIDPost(httpClient, uiddup, uidUser, cookieUser, userAgent,
                            fb_dtsg,
                            jazoest);
                    randomSleep(2000, 5000);

                    comamdIDCommnet = until.getCommandIDComment(httpClient, uiddup, uidUser, cookieUser, userAgent,
                            fb_dtsg,
                            jazoest);

                    if (comamdIDCommnet != "" && comamdIDPost != "") {
                        break;
                    }

                }
                randomSleep(2000, 5000);
                System.out.println(uid + " Process... ");
                uid.trim();
                // until.randomSleep(6000, 10000);
                // insight = until.getInsights(httpClient, uid, uidUser, cookieUser, userAgent,
                // fb_dtsg, jazoest);
                //
                mapInforGroup = until.scanInforGroup(httpClient, cookieUser, userAgent, uid,
                        uidUser, fb_dtsg, jazoest);
                String memberCount = mapInforGroup.get("MEMBER_COUNT");
                String adminCount = mapInforGroup.get("ADMIN_COUNT");
                String hasBecomeAdmin = mapInforGroup.get("BECOME_ADMIN");
                until.randomSleep(6000, 10000);
                String location = "";
                try {
                    location = this.getLocationsGroup(httpClient, uid, uidUser, cookieUser, userAgent,
                            fb_dtsg, jazoest);
                } catch (Exception e) {
                    until.unarrchiveGroup(httpClient, uid, uidUser, cookieUser, userAgent, fb_dtsg, jazoest);
                }
                if (location != "") {
                    location = this.getLocationsGroup(httpClient, uid, uidUser, cookieUser, userAgent,
                            fb_dtsg, jazoest);
                } else {
                    try {
                        until.randomSleep(6000, 10000);
                        location = this.getLocationsGroup(httpClient, uid, uidUser, cookieUser, userAgent,
                                fb_dtsg, jazoest);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
                until.randomSleep(6000, 10000);

                RandomSleep.randomSleep();

                inforGroup = uidUser + "|Admin " + uid + "|Members: " + memberCount + "|Admin Count: " + adminCount
                        + "|location: " + location;

                // Tuw dodongj phe duyet
                try {
                    randomSleep(3000, 5000);
                    String commandID = comamdIDPost.split("\\|")[0];
                    String sequenceID = comamdIDPost.split("\\|")[1];

                    tuChoiBaiChuaLinkVaChiaSe = until.tuChoiBaiChuaLinkVaChiaSe(httpClient, uid, uidUser, cookieUser,
                            userAgent,
                            fb_dtsg, jazoest);

                    until.randomSleep(1000, 3000);
                    tuChoiBaiVietFakeAccKhongAnhVaMoiTao = until.tuChoiBaiVietFakeAccKhongAnhVaMoiTao(httpClient, uid,
                            uidUser, cookieUser,
                            userAgent,
                            fb_dtsg, jazoest, "48");

                    until.randomSleep(1000, 3000);
                    tuChoiBaiVietSpam = until.tuChoiBaiVietSpam(httpClient, uid, uidUser, cookieUser,
                            userAgent,
                            fb_dtsg, jazoest);

                    until.randomSleep(1000, 3000);
                    tuChoiBaiVietNeuTaiKhoanMoi = until.tuChoiBaiVietNeuTaiKhoanMoi(httpClient, uid, uidUser,
                            cookieUser,
                            userAgent,
                            fb_dtsg, jazoest, commandID, sequenceID, 42);

                    until.randomSleep(5000, 10000);

                    tuChoiBaiVietBiBaoCao = until.tuChoiBaiVietBiBaoCao(httpClient, uid, uidUser, cookieUser,
                            userAgent,
                            fb_dtsg, jazoest, commandID, sequenceID, 2);

                    until.randomSleep(5000, 10000);

                    tuChoiBaiVietDangAnDanh = until.tuChoiBaiVietDangAnDanh(httpClient, uid, uidUser, cookieUser,
                            userAgent,
                            fb_dtsg, jazoest, "DISABLED");

                    tuChoiBaiVietSaiSuThat = until.tuChoiBaiVietSaiSuThat(httpClient, uid,
                            uidUser, cookieUser, userAgent, fb_dtsg,
                            jazoest,
                            comamdIDPost.split("\\|")[0],
                            comamdIDPost.split("\\|")[1], this.listKeySpam);
                    randomSleep(6000, 10000);

                    tuChoiBinhLuanChuaLink = until.tuChoiBinhLuanChuaLink(httpClient, uid, uidUser, cookieUser,
                            userAgent, fb_dtsg, jazoest,
                            comamdIDCommnet.split("\\|")[0], comamdIDCommnet.split("\\|")[1]);
                    randomSleep(6000, 10000);
                    tuChoiBinhLuanSpam = until.tuChoi_Binh_Luan_Spam(httpClient, uid, uidUser, cookieUser, userAgent,
                            fb_dtsg, jazoest, 12);
                    randomSleep(6000, 10000);
                    tuChoiBinhLuanSpam = until.tuChoi_Tin_Nhan_Spam(httpClient, uid, uidUser, cookieUser, userAgent,
                            fb_dtsg, jazoest);
                    randomSleep(6000, 10000);

                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("===== Loi phan tu dong tu choi");
                }

                // String tuChoiBaiChuaLinkVaChiaSe = "";
                // String tuChoiBaiVietFakeAccKhongAnhVaMoiTao = "";
                // String tuChoiBaiVietSpam = "";
                // String tuChoiBaiVietNeuTaiKhoanMoi = "";
                // String tuChoiBaiVietBiBaoCao = "";
                // String tuChoiBaiVietDangAnDanh = "";
                // String tuChoiBaiVietSaiSuThat = "";
                // String tuChoiBinhLuanChuaLink = "";
                // String statusBackupPage = "";
                // String tuChoiTinNhanSpam = "";
                // String tuChoiBinhLuanSpam = "";
                // Tuw dodongj phe duyet

                String statusGroup = "";
                randomSleep(6000, 10000);
                statusGroup = until.getStatusGroup(httpClient, uid, uidUser, cookieUser,
                        userAgent,
                        fb_dtsg, jazoest);
                randomSleep(6000, 10000);

                if (statusGroup.contains("không có") || statusGroup.contains("has no")) {
                    until.bat_Phe_Duyet_Co_All_Post(httpClient, uid, uidUser, cookieUser,
                            userAgent, fb_dtsg, jazoest, false);

                } else {
                    until.bat_Phe_Duyet_Co_All_Post(httpClient, uid, uidUser, cookieUser,
                            userAgent, fb_dtsg, jazoest, true);

                }
                randomSleep(6000, 10000);
                // until.tatPheDuyetNguoiThamGia(httpClient, uid, uidUser, cookieUser,
                // userAgent, fb_dtsg, jazoest);

                // Mooi page khi chua moi admin nao
                // ArrayList<String> listAdminInvited = until.getAdminInvite(httpClient, uid,
                // uidUser, cookieUser,
                // userAgent, fb_dtsg, jazoest);
                // String listUIDAdminInvite = String.join("-", listAdminInvited);
                // if (listUIDAdminInvite.length() <= 0 && adminCount.contains("1")) {
                // for (String lineFullInforPage : this.listFullInforPage) {
                // String uidPageBK = lineFullInforPage.split("\\|")[0];
                // String cookiePage = lineFullInforPage.split("\\|")[1];
                // String userAgentPage = lineFullInforPage.split("\\|")[2];
                // String dtsgPage = lineFullInforPage.split("\\|")[3];
                // String jazestPage = lineFullInforPage.split("\\|")[4];
                // String statusBecomAdminPage = "false";

                // try {
                // String statusPageJoinGroup = until.joinGroupsUsePage(httpClient, cookiePage,
                // userAgentPage,
                // uid, uidPageBK, dtsgPage, jazestPage);
                // statusBackupPage += statusPageJoinGroup;
                // if (statusPageJoinGroup.contains("true")) {
                // until.randomSleep(3000, 6000);
                // String statusInviteAdminBackup = until.inviteAdmin(httpClient, cookieUser,
                // userAgent,
                // fb_dtsg, jazoest, uidUser, uidPageBK, uid);
                // until.randomSleep(3000, 6000);
                // statusBecomAdminPage = until.becomeAdminUsePage(httpClient, uid, uidPageBK,
                // cookiePage, userAgentPage, dtsgPage, jazestPage);
                // until.randomSleep(3000, 6000);
                // if (!statusBecomAdminPage.contains("true")) {
                // statusBecomAdminPage = until.becomeAdminUsePage(httpClient, uid, uidPageBK,
                // cookiePage, userAgentPage, dtsgPage, jazestPage);
                // }

                // }
                // if (statusBecomAdminPage.contains("true")) {

                // break;
                // }
                // } catch (Exception e) {
                // }

                // }
                // }

                // End ---------------Mooi page khi chua moi admin nao

                String statusRemoveInvitedAdmin = "";

                // Xóa admin invited
                // for (String uidInvited : listAdminInvited) {
                // if (!listAdminBackup.contains(uidInvited)) {
                // randomSleep(6000, 100000);

                // statusRemoveInvitedAdmin += " " + until.removeInviteAdmin(httpClient, uid,
                // uidUser, cookieUser,
                // userAgent, fb_dtsg, jazoest, uidInvited);
                // }
                // }
                // end Xóa admin invited

                inforGroup += " |status: " + statusGroup + "| Invited: " + "| Remove: "
                        + statusRemoveInvitedAdmin;
                synchronized (fileWriteLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "./MyGroups.txt", true),
                                    StandardCharsets.UTF_8))) {

                        writer.println(inforGroup);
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
        String fileProxies = "./Proxies.txt";
        String fileUID = "./DataUIDNoAdmins.txt";
        ArrayList<String> listUIDSplit = splitUID(ContainsVariable.numberOfGroupsNeededToJoin, fileUID);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestJoinAndClaimGroups);
        ArrayList<String> listKeySpam = until.converFileToList("./KeyWordsSpam.txt");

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

                mapInforDTSG = until.getFBDTSG2(httpClient, cookiePage, userAgentPage,
                        "https://mbasic.facebook.com");
                if (!mapInforDTSG.containsKey("jazoest")) {
                    randomSleep(6000, 100000);

                    mapInforDTSG = until.getFBDTSG2(httpClient, cookiePage, userAgentPage,
                            "https://mbasic.facebook.com/profile.php");
                    // System.out.println(uidUser + " Khong lay dc dtsg 1");

                }
                if (!mapInforDTSG.containsKey("jazoest")) {
                    randomSleep(6000, 100000);

                    mapInforDTSG = until.getFBDTSG2(httpClient, cookiePage, userAgentPage,
                            "https://mbasic.facebook.com/groups/930498478323121");

                }

                if (!mapInforDTSG.containsKey("jazoest")) {
                    randomSleep(6000, 100000);

                    mapInforDTSG = until.getFBDTSG2(httpClient, cookiePage, userAgentPage,
                            "https://mbasic.facebook.com/messages");

                }
                if (!mapInforDTSG.containsKey("jazoest")) {
                    randomSleep(1000, 2000);
                    mapInforDTSG = until.getFBDTSG3(httpClient, cookiePage, userAgentPage,
                            "https://www.facebook.com/");

                }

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

        for (int i = 0; i <= cookies.size() - 1; i++) {
            Random random = new Random();

            int randomIndexPRoxy = random.nextInt(proxies.size());
            String listStringUIDGroups = "";
            if (i <= listUIDSplit.size() - 1) {
                listStringUIDGroups = listUIDSplit.get(i);
            }
            Runnable worker = new Auto_Tu_Choi_Bai_Viet_TK_Moi(cookies.get(i),
                    proxies.get(randomIndexPRoxy),
                    listStringUIDGroups, listFullInforCookiePage, listKeySpam);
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
            String bodyRequestSeeMoreUIDNoAdmins = "av=UIDUSER&__user=UIDUSER&__a=1&__req=65&__hs=19658.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__comet_req=15&fb_dtsg=FBDTSG&jazoest=JAZOES&lsd=sDfqpuznICJ-kL6f7ELGJN&__aaid=0&__spin_r=1009551078&__spin_b=trunk&__spin_t=1698514516&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsLeftRailGroupsYouManagePaginatedQuery&variables={\\\"count\\\":10,\\\"cursor\\\":\\\"CURSOR\\\",\\\"scale\\\":1}&server_timestamps=true&doc_id=5500019486766376";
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

    public String getLocationsGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        Instant thoi_diem_hien_tai = Instant.now();
        long timestampNow = thoi_diem_hien_tai.getEpochSecond();
        String endTime = timestampNow + "";
        String startTime = "949363199";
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
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometForumInsightsParticipantsRootQuery");

        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=w&dpr=1&__ccg=EXCELLENT&__rev=1011112398&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometForumInsightsParticipantsRootQuery&variables={\"audienceFilter\":\"EVERYONE\",\"endTime\":ENDTIMEE,\"groupID\":\"GROUPIDD\",\"scale\":1,\"startTime\":STARTTIMEE}&server_timestamps=true&doc_id=6246941915411537";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);
        requestBody = requestBody.replace("ENDTIMEE", endTime);
        requestBody = requestBody.replace("STARTTIMEE", startTime);

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());

        if (responseBody.contains("forum_user_country_breakdown")) {
            JSONObject jsonObject = new JSONObject(responseBody);

            JSONArray forum_user_country_breakdown = jsonObject.getJSONObject("data").getJSONObject("group")
                    .getJSONObject("group_insights").getJSONArray("forum_user_country_breakdown");
            String topCountry = forum_user_country_breakdown.getJSONObject(0).getString("name");
            String countMembersCountry = forum_user_country_breakdown.getJSONObject(0).get("value") + "";
            return topCountry + ": " + countMembersCountry;
        }
        //
        return "";

    }
}