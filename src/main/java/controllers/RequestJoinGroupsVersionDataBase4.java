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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Collections;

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
import org.bson.Document;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import controllers.Cons.untils.until;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;

public class RequestJoinGroupsVersionDataBase4 implements Runnable {
    private String cookie;
    private String proxy;
    private String listUIDNoAdmins;
    private ArrayList<String> listFullInforPage;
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

    public RequestJoinGroupsVersionDataBase4(String cookie, String proxy, String listUIDNoAdmins,
            ArrayList<String> listFullInforPage)
            throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listUIDNoAdmins = listUIDNoAdmins;
        this.listFullInforPage = listFullInforPage;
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
        String locationGroup = "";
        String lineCheck = "";
        int membersCountInt = 0;
        String statusUNARCHIVE = "false";
        String statusPageJoinGroup = "";
        String statusInviteAdminBackup = "";
        String statusBecomAdminPage = "false";
        String statusGroup = "";
        String memberCount = "";
        String ipProxy = "";
        String statusRemoveInvite = "";
        ArrayList<String> listInforCookiePage = new ArrayList<>();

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
        httpClient = until.configHTTPClientTestProxy(httpClient, this.proxy);

        // Check dia chi proxy
        try {
            ipProxy = until.getIPV6Proxy(httpClient);
            System.out.println(ipProxy);
        } catch (ClientProtocolException e) {
            // Có thể set vào không proxy
            e.printStackTrace();
        } catch (IOException e) {
        }

        // End Check dia chi proxy

        Map<String, String> mapInforDTSG;
        String jazoest;
        String fb_dtsg;
        try {
            // mapInforDTSG = until.getFBDTSG(httpClient, cookie, userAgent);
            mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent, "https://mbasic.facebook.com");
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(5000, 10000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/profile.php");

            }
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(5000, 10000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/groups/930498478323121");

            }

            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(5000, 10000);

                mapInforDTSG = until.getFBDTSG2(httpClient, cookie, userAgent,
                        "https://mbasic.facebook.com/messages");

            }
            if (!mapInforDTSG.containsKey("jazoest")) {
                randomSleep(1000, 2000);

                mapInforDTSG = until.getFBDTSG3(httpClient, cookie, userAgent,
                        "https://www.facebook.com/");

            }
            if (!mapInforDTSG.containsKey("jazoest")) {
                System.out.println(uidUser
                        + " Khong lay dc dtsg qua facebook.com lan 5 ===========Loi khong lay duoc dtsg============ UID nay loi can kiem tra");

            }

            jazoest = mapInforDTSG.get("jazoest");
            fb_dtsg = mapInforDTSG.get("fb_dtsg");

            until.randomSleep(5000, 10000);

            // End Ngam
            MongoDatabase database = mongoClient.getDatabase("AccountAdmin");
            MongoCollection<org.bson.Document> collection = database.getCollection("Admin");
            Document query = new Document("UID", uidUser);
            Document result = collection.find(query).first();
            ArrayList<String> listGroupsReCheck = (ArrayList<String>) result.getList("Groups", String.class);
            int coutLoopCheking = 0;

            if (this.getListUIDNoAdmins() == "") {
                // Khong co join

                // System.out.println(uidUser + " ReCheck " + listGroupsReCheck.size());
                while (true) {
                    coutLoopCheking++;

                    // -----Cách lam bỏ lặp
                    Collections.shuffle(listGroupsReCheck);
                    System.out.println(uidUser + " Loading " + coutLoopCheking + " %" + " IP Address: " + ipProxy);
                    Iterator<String> iterator = listGroupsReCheck.iterator();
                    while (iterator.hasNext()) {

                        statusUNARCHIVE = "false";
                        statusPageJoinGroup = "checkpoint";
                        statusInviteAdminBackup = "checkpoint";
                        statusBecomAdminPage = "checkpoint";
                        membersCountInt = 0;
                        locationGroup = "checkpoint";
                        statusRemoveInvite = "";

                        String UIDGroup = iterator.next();

                        until.randomSleep(ContainsVariable.minDelayClaimAdmin,
                                ContainsVariable.maxDelayClaimAdmin);
                        // Fix lai o day
                        try {
                            statusCheckAdmin = becomeAdmin(httpClient, UIDGroup, uidUser, cookieUser,
                                    userAgent,
                                    fb_dtsg,
                                    jazoest);
                            if (statusCheckAdmin == "khong xac dinh") {
                                until.randomSleep(3000, 5000);
                                statusCheckAdmin = becomeAdmin(httpClient, UIDGroup, uidUser, cookieUser,
                                        userAgent,
                                        fb_dtsg,
                                        jazoest) + " Lan 2";
                            }
                            if (statusCheckAdmin == "true" || statusCheckAdmin.contains("true")) {

                                until.randomSleep(3000, 5000);
                                statusUNARCHIVE = until.unarrchiveGroup(httpClient, UIDGroup, uidUser,
                                        cookieUser, userAgent, fb_dtsg, jazoest);
                                until.randomSleep(3000, 5000);

                                iterator.remove();
                                try {
                                    Document updateQuery = new Document("$pull", new Document("Groups", UIDGroup));
                                    collection.updateOne(new Document("UID", uidUser), updateQuery);
                                    updateQuery = new Document("$push", new Document("MyGroups", UIDGroup));
                                    collection.updateOne(new Document("UID", uidUser), updateQuery);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    continue;
                                }

                                // =============Phần join page và invite page
                                Collections.shuffle(this.listFullInforPage);
                                for (String lineFullInforPage : this.listFullInforPage) {
                                    String uidPage = lineFullInforPage.split("\\|")[0];
                                    String cookiePage = lineFullInforPage.split("\\|")[1];
                                    String userAgentPage = lineFullInforPage.split("\\|")[2];
                                    String dtsgPage = lineFullInforPage.split("\\|")[3];
                                    String jazestPage = lineFullInforPage.split("\\|")[4];
                                    statusInviteAdminBackup = "";

                                    try {
                                        statusPageJoinGroup = until.joinGroupsUsePage(httpClient, cookiePage,
                                                userAgentPage,
                                                UIDGroup, uidPage, dtsgPage, jazestPage);
                                        if (statusPageJoinGroup.contains("true")) {
                                            until.randomSleep(3000, 6000);
                                            statusInviteAdminBackup = until.inviteAdmin(httpClient, cookieUser,
                                                    userAgent,
                                                    fb_dtsg, jazoest, uidUser, uidPage, UIDGroup);
                                            if (!statusInviteAdminBackup.contains("true")) {
                                                until.randomSleep(3000, 6000);
                                                statusInviteAdminBackup = until.inviteAdmin(httpClient, cookieUser,
                                                        userAgent,
                                                        fb_dtsg, jazoest, uidUser, uidPage, UIDGroup);
                                            }

                                            if (statusInviteAdminBackup.contains("true")) {
                                                until.randomSleep(3000, 6000);
                                                statusBecomAdminPage = becomeAdminUsePage(httpClient, UIDGroup, uidPage,
                                                        cookiePage, userAgentPage, dtsgPage, jazestPage);
                                                until.randomSleep(3000, 6000);
                                                if (!statusBecomAdminPage.contains("true")) {
                                                    statusBecomAdminPage = becomeAdminUsePage(httpClient, UIDGroup,
                                                            uidPage,
                                                            cookiePage, userAgentPage, dtsgPage, jazestPage);
                                                }

                                            } else {
                                                break;
                                            }

                                        }
                                        if (statusBecomAdminPage.contains("true")) {
                                            break;
                                        }
                                    } catch (Exception e) {
                                    }

                                }

                                // Đếm ADMIN INVITED Và Xóa
                                try {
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

                                    ArrayList<String> listAdminInvited = until.getAdminInvite(httpClient, UIDGroup,
                                            uidUser,
                                            cookieUser,
                                            userAgent, fb_dtsg, jazoest);
                                    statusRemoveInvite += listAdminInvited.size();
                                    // ------------Xóa Admin invited
                                    for (String uidInvited : listAdminInvited) {
                                        if (!listAdminBackup.contains(uidInvited)) {
                                            until.randomSleep(3000, 5000);

                                            statusRemoveInvite += " "
                                                    + until.removeInviteAdmin(httpClient, UIDGroup, uidUser, cookieUser,
                                                            userAgent, fb_dtsg, jazoest, uidInvited);
                                        }
                                    }
                                } catch (Exception e) {
                                }

                                try {
                                    until.randomSleep(3000, 5000);

                                    statusGroup = until.getStatusGroup(httpClient, UIDGroup, uidUser, cookieUser,
                                            userAgent,
                                            fb_dtsg, jazoest);
                                    until.randomSleep(3000, 5000);

                                    if (statusGroup.contains("at risk") || statusGroup.contains("nguy")
                                            || statusGroup.contains("has some") || statusGroup.contains("một số")) {
                                        until.bat_Phe_Duyet_Co_All_Post(httpClient, UIDGroup, uidUser, cookieUser,
                                                userAgent, fb_dtsg, jazoest, true);

                                    } else {
                                        until.bat_Phe_Duyet_Co_All_Post(httpClient, UIDGroup, uidUser, cookieUser,
                                                userAgent, fb_dtsg, jazoest, false);

                                    }
                                    until.randomSleep(3000, 5000);

                                    until.tatPheDuyetNguoiThamGia(httpClient, UIDGroup, uidUser, cookieUser, userAgent,
                                            fb_dtsg, jazoest);
                                    ArrayList<String> listKeySpam = until.converFileToList("./KeyWordsSpam.txt");
                                    String comamdIDPost = until.getCommandIDPost(httpClient, UIDGroup, uidUser,
                                            cookieUser,
                                            userAgent,
                                            fb_dtsg,
                                            jazoest);
                                    until.randomSleep(3000, 5000);

                                    String comamdIDCommnet = until.getCommandIDComment(httpClient, UIDGroup, uidUser,
                                            cookieUser, userAgent,
                                            fb_dtsg,
                                            jazoest);
                                    until.randomSleep(3000, 5000);

                                    until.tuChoiBaiVietChuaLink(httpClient, UIDGroup, uidUser, cookieUser, userAgent,
                                            fb_dtsg, jazoest,
                                            comamdIDPost.split("\\|")[0], comamdIDPost.split("\\|")[1],
                                            listKeySpam);
                                    until.randomSleep(3000, 5000);

                                    until.tuChoiBaiVietSaiSuThat(httpClient, UIDGroup, uidUser, cookieUser, userAgent,
                                            fb_dtsg, jazoest,
                                            comamdIDPost.split("\\|")[0],
                                            comamdIDPost.split("\\|")[1], listKeySpam);
                                    until.randomSleep(3000, 5000);

                                    until.tuChoiBinhLuanChuaLink(httpClient, UIDGroup, uidUser, cookieUser, userAgent,
                                            fb_dtsg, jazoest,
                                            comamdIDCommnet.split("\\|")[0], comamdIDCommnet.split("\\|")[1]);
                                    until.randomSleep(3000, 5000);

                                    // until.tuChoiBaiVietTheoTuKhoa(httpClient, UIDGroup, uidUser, cookieUser,
                                    // userAgent,
                                    // fb_dtsg, jazoest,
                                    // comamdIDPost.split("\\|")[0], comamdIDPost.split("\\|")[1],
                                    // listKeySpam);

                                } catch (Exception e) {
                                }

                                try {
                                    until.randomSleep(3000, 5000);
                                    Map<String, String> mapInforGroup = until.scanInforGroup(httpClient, cookieUser,
                                            userAgent,
                                            UIDGroup,
                                            uidUser, fb_dtsg, jazoest);
                                    memberCount = mapInforGroup.get("MEMBER_COUNT");
                                    membersCountInt = Integer.parseInt(memberCount);
                                    statusCheckAdmin += "|members: " + memberCount;
                                    until.randomSleep(3000, 5000);
                                    locationGroup = getLocationsGroup(httpClient, UIDGroup, uidUser,
                                            cookieUser, userAgent, fb_dtsg, jazoest);
                                } catch (Exception e) {
                                }

                            }
                            lineCheck = uidUser + "| " + UIDGroup + "| Become Admin: " + statusCheckAdmin
                                    + "| Join Page: " + statusPageJoinGroup + "| Backup: "
                                    + statusInviteAdminBackup + " "
                                    + statusBecomAdminPage + "| Members: " + membersCountInt + "| Location: "
                                    + locationGroup
                                    + "| Status:" + statusGroup + " RM: " + statusRemoveInvite
                                    + "| checking count: " + coutLoopCheking;
                            if (membersCountInt > 50000) {
                                lineCheck += "| LARGE";
                                membersCountInt = 0;

                            }
                            // Vấn đề nhiều trường hợp sẽ không thông báo
                            synchronized (fileWriteLock) {

                                try (PrintWriter writer = new PrintWriter(
                                        new OutputStreamWriter(
                                                new FileOutputStream(
                                                        "./GroupsReCheckedAdmins.txt",
                                                        true),
                                                StandardCharsets.UTF_8))) {
                                    if (!lineCheck.contains("Become Admin: false")) {
                                        writer.println(lineCheck);
                                        writer.flush();
                                    }
                                    // writer.println(lineCheck);
                                    // writer.flush();

                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }

                        } catch (Exception e) {
                            System.out.println(uidUser + "Loi mang ........................................");
                            until.randomSleep(4000, 10000);
                            // continue;
                        }

                    }
                    statusUNARCHIVE = "false";
                    until.randomSleep(60000, 120000);
                    // -----Cách lam bỏ lặp

                }
                // ------------------------------------ Phần khi có nhóm để join ------------
            } else {
                String statusTraLoi = "";
                String arrUIDGroup[] = this.getListUIDNoAdmins().split("\\|");
                Set<String> setUIDGroup = new HashSet<>(Arrays.asList(arrUIDGroup));
                Document result2 = collection.find(query).first();
                listGroupsReCheck = (ArrayList<String>) result2.getList("Groups", String.class);
                for (String uidGroupsJoin : setUIDGroup) {
                    try {
                        String detailInfos = "";
                        uidGroupsJoin = uidGroupsJoin.trim();
                        if (listGroupsReCheck.contains(uidGroupsJoin)) {
                            System.out.println(uidUser + "| Joined: " + uidGroupsJoin + "| participated before");
                            lineCheck = uidUser + "| Joined: " + uidGroupsJoin + "| participated before";
                        } else {

                            until.randomSleep(ContainsVariable.minDelayJoin,
                                    ContainsVariable.maxDelayJoin);
                            // until.randomSleep(2000, 4000);
                            Map<String, String> inforJoinGroup = until.joinGroups(httpClient, cookieUser, userAgent,
                                    uidGroupsJoin, uidUser, fb_dtsg, jazoest);
                            statusJoinGroup = inforJoinGroup.get("STATUS");
                            if (statusJoinGroup.equals("true")) {

                                if (!listGroupsReCheck.contains("uidGroupsJoin")) {
                                    try {
                                        Document updateQuery = new Document("$push",
                                                new Document("Groups", uidGroupsJoin));
                                        collection.updateOne(new Document("UID", uidUser), updateQuery);
                                        System.out.println(uidUser + " joind db " + uidGroupsJoin);

                                    } catch (Exception e) {

                                    }
                                }

                                statusTraLoi = traLoiCauHoi(httpClient, uidGroupsJoin, uidUser, cookieUser,
                                        userAgent, fb_dtsg, jazoest);
                                until.randomSleep(ContainsVariable.minDelayClaimAdmin,
                                        ContainsVariable.maxDelayClaimAdmin);
                                statusCheckAdmin = becomeAdmin(httpClient, uidGroupsJoin.split("\\|")[0], uidUser,
                                        cookieUser, userAgent,
                                        fb_dtsg, jazoest);
                                if (statusCheckAdmin == "khong xac dinh") {
                                    statusCheckAdmin = becomeAdmin(httpClient, uidGroupsJoin.split("\\|")[0], uidUser,
                                            cookieUser, userAgent,
                                            fb_dtsg,
                                            jazoest);
                                }
                                if (statusCheckAdmin == "true") {

                                    try {
                                        Document updateQuery = new Document("$pull",
                                                new Document("Groups", uidGroupsJoin));
                                        collection.updateOne(new Document("UID", uidUser), updateQuery);
                                        updateQuery = new Document("$push", new Document("MyGroups", uidGroupsJoin));
                                        collection.updateOne(new Document("UID", uidUser), updateQuery);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                        continue;
                                    }

                                    until.unarrchiveGroup(httpClient, uidGroupsJoin.split("\\|")[0], uidUser,
                                            cookieUser, userAgent, fb_dtsg, jazoest);
                                    until.randomSleep(3000, 5000);

                                    Collections.shuffle(this.listFullInforPage);
                                    for (String lineFullInforPage : this.listFullInforPage) {
                                        String uidPage = lineFullInforPage.split("\\|")[0];
                                        String cookiePage = lineFullInforPage.split("\\|")[1];
                                        String userAgentPage = lineFullInforPage.split("\\|")[2];
                                        String dtsgPage = lineFullInforPage.split("\\|")[3];
                                        String jazestPage = lineFullInforPage.split("\\|")[4];

                                        try {
                                            statusPageJoinGroup = until.joinGroupsUsePage(httpClient, cookiePage,
                                                    userAgentPage,
                                                    uidGroupsJoin.split("\\|")[0], uidPage, dtsgPage, jazestPage);
                                            if (statusPageJoinGroup.contains("true")) {
                                                until.randomSleep(3000, 6000);
                                                statusInviteAdminBackup = until.inviteAdmin(httpClient, cookieUser,
                                                        userAgent,
                                                        fb_dtsg, jazoest, uidUser, uidPage,
                                                        uidGroupsJoin.split("\\|")[0]);
                                                until.randomSleep(3000, 6000);
                                                statusBecomAdminPage = becomeAdminUsePage(httpClient,
                                                        uidGroupsJoin.split("\\|")[0], uidPage,
                                                        cookiePage, userAgentPage, dtsgPage, jazestPage);
                                                until.randomSleep(3000, 6000);
                                                if (!statusBecomAdminPage.contains("true")) {
                                                    statusBecomAdminPage = becomeAdminUsePage(httpClient,
                                                            uidGroupsJoin.split("\\|")[0],
                                                            uidPage,
                                                            cookiePage, userAgentPage, dtsgPage, jazestPage);
                                                }

                                            }
                                            if (statusBecomAdminPage.contains("true")) {
                                                break;
                                            }
                                        } catch (Exception e) {
                                        }

                                    }

                                    // =============================================================

                                    try {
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
                                        ArrayList<String> listAdminInvited = until.getAdminInvite(httpClient,
                                                uidGroupsJoin.split("\\|")[0],
                                                uidUser,
                                                cookieUser,
                                                userAgent, fb_dtsg, jazoest);
                                        statusRemoveInvite += listAdminInvited.size();
                                        for (String uidInvited : listAdminInvited) {
                                            if (!listAdminBackup.contains(uidInvited)) {
                                                until.randomSleep(3000, 5000);

                                                statusRemoveInvite += " "
                                                        + until.removeInviteAdmin(httpClient,
                                                                uidGroupsJoin.split("\\|")[0], uidUser,
                                                                cookieUser,
                                                                userAgent, fb_dtsg, jazoest, uidInvited);
                                            }
                                        }
                                    } catch (Exception e) {
                                    }

                                    try {
                                        until.randomSleep(3000, 5000);

                                        statusGroup = until.getStatusGroup(httpClient, uidGroupsJoin.split("\\|")[0],
                                                uidUser, cookieUser,
                                                userAgent,
                                                fb_dtsg, jazoest);
                                        until.randomSleep(3000, 5000);

                                        if (statusGroup.contains("at risk") || statusGroup.contains("nguy")) {
                                            until.bat_Phe_Duyet_Co_All_Post(httpClient, uidGroupsJoin.split("\\|")[0],
                                                    uidUser, cookieUser,
                                                    userAgent, fb_dtsg, jazoest, true);

                                        } else {
                                            until.bat_Phe_Duyet_Co_All_Post(httpClient, uidGroupsJoin.split("\\|")[0],
                                                    uidUser, cookieUser,
                                                    userAgent, fb_dtsg, jazoest, false);

                                        }
                                        until.randomSleep(3000, 5000);

                                        until.tatPheDuyetNguoiThamGia(httpClient, uidGroupsJoin.split("\\|")[0],
                                                uidUser, cookieUser,
                                                userAgent,
                                                fb_dtsg, jazoest);
                                        ArrayList<String> listKeySpam = until.converFileToList("./KeyWordsSpam.txt");
                                        String comamdIDPost = until.getCommandIDPost(httpClient,
                                                uidGroupsJoin.split("\\|")[0], uidUser,
                                                cookieUser,
                                                userAgent,
                                                fb_dtsg,
                                                jazoest);
                                        until.randomSleep(3000, 5000);

                                        String comamdIDCommnet = until.getCommandIDComment(httpClient,
                                                uidGroupsJoin.split("\\|")[0],
                                                uidUser,
                                                cookieUser, userAgent,
                                                fb_dtsg,
                                                jazoest);
                                        until.randomSleep(3000, 5000);

                                        until.tuChoiBaiVietChuaLink(httpClient, uidGroupsJoin.split("\\|")[0], uidUser,
                                                cookieUser,
                                                userAgent,
                                                fb_dtsg, jazoest,
                                                comamdIDPost.split("\\|")[0], comamdIDPost.split("\\|")[1],
                                                listKeySpam);
                                        until.randomSleep(3000, 5000);

                                        until.tuChoiBaiVietSaiSuThat(httpClient, uidGroupsJoin.split("\\|")[0], uidUser,
                                                cookieUser,
                                                userAgent,
                                                fb_dtsg, jazoest,
                                                comamdIDPost.split("\\|")[0],
                                                comamdIDPost.split("\\|")[1], listKeySpam);
                                        until.randomSleep(3000, 5000);

                                        until.tuChoiBinhLuanChuaLink(httpClient, uidGroupsJoin.split("\\|")[0], uidUser,
                                                cookieUser,
                                                userAgent,
                                                fb_dtsg, jazoest,
                                                comamdIDCommnet.split("\\|")[0], comamdIDCommnet.split("\\|")[1]);
                                        until.randomSleep(3000, 5000);

                                        until.tuChoiBaiVietTheoTuKhoa(httpClient, uidGroupsJoin.split("\\|")[0],
                                                uidUser, cookieUser,
                                                userAgent,
                                                fb_dtsg, jazoest,
                                                comamdIDPost.split("\\|")[0], comamdIDPost.split("\\|")[1],
                                                listKeySpam);

                                    } catch (Exception e) {
                                    }

                                    // =================================================================
                                    String statusInviteAdmin = "";

                                    try {
                                        Map<String, String> mapInforGroup = until.scanInforGroup(httpClient,
                                                cookieUser, userAgent,
                                                uidGroupsJoin,
                                                uidUser, fb_dtsg, jazoest);
                                        memberCount = mapInforGroup.get("MEMBER_COUNT");
                                        membersCountInt = Integer.parseInt(memberCount);
                                        statusCheckAdmin += "| members" + memberCount;
                                        locationGroup = getLocationsGroup(httpClient, uidGroupsJoin, uidUser,
                                                cookieUser, userAgent, fb_dtsg, jazoest);

                                        detailInfos += "| Locatiom: " + locationGroup;
                                    } catch (Exception e) {
                                    }
                                }

                                // 100082469756448|Joined: 1545125556271398|Become Admin: checkpoint| No
                                // questions| Join Page: | Backup: false| Members: 0| Location: | Status: RM:

                                lineCheck = uidUser + "|" + "Joined: " + uidGroupsJoin + "|Become Admin: "
                                        + statusCheckAdmin + "| " + statusTraLoi + detailInfos + "| Join Page: "
                                        + statusPageJoinGroup + "| Backup: "
                                        + statusInviteAdminBackup + " "
                                        + statusBecomAdminPage + "| Members: " + membersCountInt + "| Location: "
                                        + locationGroup
                                        + "| Status:" + statusGroup + " RM: " + statusRemoveInvite;

                                if (membersCountInt > 50000) {
                                    lineCheck += "| LARRGE";
                                    membersCountInt = 0;
                                }
                            } else {
                                String errorMessage = inforJoinGroup.get("MESSAGE");
                                lineCheck = uidUser + "|" + "Not Join: " + uidGroupsJoin + "| " + errorMessage;
                            }

                        }

                        synchronized (fileWriteLock) {
                            try (PrintWriter writer = new PrintWriter(
                                    new OutputStreamWriter(
                                            new FileOutputStream(
                                                    "./GroupsCheckedAdmins.txt",
                                                    true),
                                            StandardCharsets.UTF_8))) {

                                writer.println(lineCheck);
                                writer.flush();

                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (Exception e) {
                        continue;
                    }

                }

                // Sau khi join Recheck lai
                Document query3 = new Document("UID", uidUser);
                Document result3 = collection.find(query3).first();
                ArrayList<String> listGroupsReCheck3 = (ArrayList<String>) result3.getList("Groups", String.class);

                System.out.println(uidUser + " " + listGroupsReCheck3.size() + "  hihihi");

                while (true) {
                    coutLoopCheking++;

                    Iterator<String> iterator = listGroupsReCheck3.iterator();
                    System.out.println(uidUser + " Loading " + coutLoopCheking + " %");

                    while (iterator.hasNext()) {
                        String UIDGroup = iterator.next();

                        until.randomSleep(ContainsVariable.minDelayClaimAdmin,
                                ContainsVariable.maxDelayClaimAdmin);
                        // Fix lai o day
                        try {
                            statusCheckAdmin = becomeAdmin(httpClient, UIDGroup, uidUser, cookieUser,
                                    userAgent,
                                    fb_dtsg,
                                    jazoest);
                            if (statusCheckAdmin == "khong xac dinh") {
                                statusCheckAdmin = becomeAdmin(httpClient, UIDGroup, uidUser, cookieUser,
                                        userAgent,
                                        fb_dtsg,
                                        jazoest) + " Lan 2";
                            }
                            if (statusCheckAdmin == "true") {

                                iterator.remove();
                                try {
                                    Document updateQuery = new Document("$pull", new Document("Groups", UIDGroup));
                                    collection.updateOne(new Document("UID", uidUser), updateQuery);
                                    updateQuery = new Document("$push", new Document("MyGroups", UIDGroup));
                                    collection.updateOne(new Document("UID", uidUser), updateQuery);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    continue;
                                }

                                Map<String, String> mapInforGroup = until.scanInforGroup(httpClient, cookieUser,
                                        userAgent,
                                        UIDGroup,
                                        uidUser, fb_dtsg, jazoest);
                                memberCount = mapInforGroup.get("MEMBER_COUNT");
                                membersCountInt = Integer.parseInt(memberCount);
                                statusCheckAdmin += "|members: " + memberCount;
                                // invite
                                try {
                                    // check location
                                    randomSleep(5000, 10000);
                                    locationGroup = getLocationsGroup(httpClient, UIDGroup, uidUser,
                                            cookieUser, userAgent, fb_dtsg, jazoest);
                                    String statusInviteAdmin = "false";

                                    statusCheckAdmin += "|invited Admin:" + statusInviteAdmin;
                                    System.out.println(uidUser + "| " + UIDGroup + "| " + statusCheckAdmin);
                                    System.out.println(UIDGroup + "location");
                                    if (locationGroup != "") {
                                        statusCheckAdmin += "|location: " + locationGroup;
                                    } else {
                                        try {
                                            statusUNARCHIVE = until.unarrchiveGroup(httpClient, UIDGroup, uidUser,
                                                    cookieUser, userAgent, fb_dtsg, jazoest);
                                        } catch (Exception e) {
                                            System.out.println("loi unarchive");
                                        }
                                        statusCheckAdmin += "|location: ARCHIVE| unarchive: " + statusUNARCHIVE;
                                    }
                                    System.out.println(locationGroup);
                                } catch (Exception e) {
                                    System.out.println(uidUser + "lay thong tim group loi");
                                }

                            }

                            lineCheck = uidUser + "| " + UIDGroup + "| Become Admin: " + statusCheckAdmin
                                    + "| checking count: " + coutLoopCheking;
                            if (membersCountInt >= 50000) {
                                lineCheck += "| LARGE";
                            }
                            synchronized (fileWriteLock) {

                                try (PrintWriter writer = new PrintWriter(
                                        new OutputStreamWriter(
                                                new FileOutputStream(
                                                        "./GroupsReCheckedAdmins.txt",
                                                        true),
                                                StandardCharsets.UTF_8))) {
                                    if (!lineCheck.contains("Become Admin: false")) {
                                        writer.println(lineCheck);
                                        writer.flush();
                                    }

                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }

                        } catch (Exception e) {
                            System.out.println(uidUser + "Loi mang ........................................");
                            until.randomSleep(4000, 10000);
                            // continue;
                        }

                        until.randomSleep(1000, 2000);

                    }
                    // -----Cách lam bỏ lặp

                }

            }

        } catch (

        Exception e) {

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
        String fileCookiesPage = "./CookiesPage.txt";

        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> listCookieAndUserAgentPage = FileIO.ConverFileToList(fileCookiesPage);
        ArrayList<String> listDataUIDNoAdmins = FileIO.ConverFileToList(fileUID);
        int numberOfGroupsNeededToJoin = (int) Math.ceil(listDataUIDNoAdmins.size() / cookies.size());

        // Lấy thông tin admin page, lấy ở main tránh lặp lại nhiều sẽ bị block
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
                    randomSleep(5000, 10000);

                    mapInforDTSG = until.getFBDTSG2(httpClient, cookiePage, userAgentPage,
                            "https://mbasic.facebook.com/profile.php");
                    // System.out.println(uidUser + " Khong lay dc dtsg 1");

                }
                if (!mapInforDTSG.containsKey("jazoest")) {
                    randomSleep(5000, 10000);

                    mapInforDTSG = until.getFBDTSG2(httpClient, cookiePage, userAgentPage,
                            "https://mbasic.facebook.com/groups/930498478323121");

                }

                if (!mapInforDTSG.containsKey("jazoest")) {
                    randomSleep(5000, 10000);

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

        //

        ArrayList<String> listUIDSplit = splitUID(numberOfGroupsNeededToJoin, fileUID);

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestJoinAndClaimGroups);

        ArrayList<String> uidGroupsCheckedError = new ArrayList<>();

        for (int i = 0; i <= cookies.size() - 1; i++) {
            String listStringUIDGroups = "";
            String proxy = "";
            if (i <= listUIDSplit.size() - 1) {
                listStringUIDGroups = listUIDSplit.get(i);
            }

            System.out.println(cookies.get(i));
            try {
                proxy = cookies.get(i).split("\\|")[2];
            } catch (Exception e) {
                proxy = "";
            }

            Runnable worker = new RequestJoinGroupsVersionDataBase4(cookies.get(i),
                    proxy,
                    listStringUIDGroups, listFullInforCookiePage);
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

    public String joinGroups(HttpClient httpClient, String uidGroups, String uidUser, String cookie, String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        String urlJoinGroup = "https://mbasic.facebook.com/a/group/join/?group_id=UID";
        urlJoinGroup = urlJoinGroup.replace("UID", uidGroups);
        HttpPost httpPost = new HttpPost(urlJoinGroup);
        Header cookieHeader = new BasicHeader("Cookie", this.getCookie());
        httpPost.setHeader(cookieHeader);
        httpPost.setHeader("authority", "https://mbasic.facebook.com/");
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
        httpPost.setHeader("sec-ch-ua-platform-version", "\"\"");
        httpPost.setHeader("sec-fetch-dest", "document");
        httpPost.setHeader("sec-fetch-mode", "navigate");
        httpPost.setHeader("sec-fetch-site", "none");
        httpPost.setHeader("sec-fetch-user", "?1");
        httpPost.setHeader("upgrade-insecure-requests", "1");
        httpPost.setHeader("user-agent", userAgent);
        httpPost.setHeader("viewport-width", "564");
        httpPost.setHeader("origin", "https://mbasic.facebook.com");
        httpPost.setHeader("referer", urlJoinGroup);
        httpPost.setHeader("content-type", "application/x-www-form-urlencoded");

        // Body request
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("fb_dtsg", fb_dtsg));
        params.add(new BasicNameValuePair("jazoest", jazoest));
        HttpEntity entity = new UrlEncodedFormEntity(params);
        httpPost.setEntity(entity);
        HttpResponse response = httpClient.execute(httpPost);
        // int statusCode = statusLine.getStatusCode();
        Header locationHeader = response.getFirstHeader("Location");
        String urlRidirect = locationHeader.getValue();
        if (urlRidirect.contains("checkpoint")) {
            return "checkpoint";
        }
        if (urlRidirect.contains("groups")) {
            return "true";
        } else {
            System.out.println("_________________");
            System.out.println(uidUser + "|Not Join " + uidGroups);
            System.out.println(urlRidirect);
            System.out.println("_________________");
            return "false";
        }

    }

    //
    public Set<String> getUIDGroupsJoind(HttpClient httpClient, String cookie, String userAgent, String uidUser,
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

    public String becomeAdmin(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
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
        httpPost.setHeader("x-asbd-id", "129477");
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometMembersInviteAdminMutation");

        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=2q&__hs=19606.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1008464652&__s=z7nz74:ysvi4d:5bbpvf&__hsi=7275659619784797715&__dyn=7AzHK4HzEmgDx-5Q1ryaxG4QjFwLBwopU98nwgUao4ubyQdwSAxacyUco5S3O2Saxa1NwJwpUe8hw8u5UB0fi0LVEtwMw5Qx278bbwto88422y11xmfz822wtU4a3a4oaEnxO0Bo4O2-2l2Utwwg4u0Mo4G1hx-3m1mzXw8W58jwGzEjzFU5e7oqBwJK2W5olwUwOzEjUlDw-wUwxwhFVovUy2a0SEuBwFKq2-azqwqo4i223908O3216xi4UdUcojxK2B0LwNwJwxyo566k1FwgU4q3G&__csr=gBk2l5l5lbOil5N5Et8Y9TvPT2Rl24AHNeBQ_d9-xneyQgG_sWlETisCGO-JayWvKRBpa_VmRqCAihrUx15ujRCCi8l9pGLiF4Fya8QAWlnjJ_K4GGjAfDqlVbZ24WhdDhtpJrG8KQajnx6QEHmu4i0wgx2HQBpuGGFaXWFbzawJKqGGUtCAJpqLJ28Wia-udGiZ4gPAy8OWghxyEKtfKcjypQil4h8OQhoG8LU9u4oS5FA9z4-miroWteibF344WBG6AHUO9gborK8ABxKbpUWUkyF9UyfAFe9DyEqBzUpyoG-ahUW6EK7kexHh9te44p4K5EF164kuUrxGfy-EycyUO6EpGAiaxS6U8V8ixzyEnLAyryoaWVUkxu2C2K260aBw30k04wo5i0tC0fiIw1C8WaCw7Mw8q06e9YB1OE1JE1ro1eU07wxe0ejw1lfde0c0w2oOkaxKvwFyu4kbxCKeyF2x2EgMF45ga8989E-5E1Io2Jw4QgK3i2OE1kNZ2h0ll9P0qE14U1OpIWx25U6-48J05iwbi17wgUao6i5ojQ8w5kwtawcJ077xi1rw2H8y8g8kfzoGq087ohw2580Aa0IGa8w4Rwdq8waSrg0GauUlxC9o2gP02U2w8q0dNxBybQ8Vx85K0my0sa05bx0c82lguwur8cwSwCKbyuHxwyK2G2C9wmU1xE4S320ugGDgC0baGEV0k8621oyE1FolwJwavg36w7iFG49Q3e1Z80BA0BU5a4A0nadxPFe&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&lsd=1BS2VdEv8OeOm2CWvwUuOr&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometMembersInviteAdminMutation&variables={\"groupID\":\"GROUPIDD\",\"memberID\":\"UIDUSER\",\"input\":{\"admin_type\":\"admin\",\"group_id\":\"GROUPIDD\",\"source\":\"member_list\",\"user_id\":\"UIDUSER\",\"actor_id\":\"UIDUSER\",\"client_mutation_id\":\"3\"},\"scale\":1,\"isContextualProfile\":false}&server_timestamps=true&doc_id=6468861103232606";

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
        } else if (responseBody.contains("group_add_admin")) {
            until.logger(uidUser + "_______Check Admin" + "\n" + responseBody);

            return "true";
        } else if (responseBody.contains(":1357053,")) {
            return "checkpoint";

        } else {

            until.logger(uidUser + " Becom admin khong xac dinh + " + statusCode + "\n" + responseBody);
            return "khong xac dinh";
        }

    }

    // Becom Admin Page
    public String becomeAdminUsePage(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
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

    // Get Location
    public String getLocationsGroup(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        Instant thoi_diem_hien_tai = Instant.now();
        long timestampNow = thoi_diem_hien_tai.getEpochSecond();
        String endTime = timestampNow + "";
        System.out.println(timestampNow);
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

    public String traLoiCauHoi(HttpClient httpClient, String uidGroup, String uidUser, String cookie,
            String userAgent,
            String fb_dtsg,
            String jazoest) throws ClientProtocolException, IOException {
        String status = "";
        String variableRequestTraLoi = "";
        String listCauTraLoi = "Xin phép tham gia nhóm! | May I join the group? | Darf ich der Gruppe beitreten? | Puis-je rejoindre le groupe ? | ¿Puedo unirme al grupo? | Posso unirmi al gruppo? | Mag ik me bij de groep aansluiten? | Posso entrar no grupo? | Czy mogę dołączyć do grupy? | Kan jeg bli med i gruppen? | Kan jeg blive medlem af gruppen? | Kan jag gå med i gruppen? | Võin ma grupiga liituda? | Galwaf ymuno â'r grŵp? | Posso aderir ao grupo? | Puedo formar parte del grupo? | Mogu li se pridružiti grupi? | Mohu se připojit ke skupině? | Kas galėčiau prisijungti prie grupės? | Vai es varu pievienoties grupai? | Μπορώ να μπω στην ομάδα; | Mogu li se pridružiti grupi? | Hozzá tudnék csatlakozni a csoporthoz? | Mogu li se pridružiti grupi? | Mohu se připojit ke skupině? | Ali lahko pristopim k skupini? | Pot să mă alătur grupului? | Kas saaksin grupiga liituda? | Saaneko liittyä ryhmään? | Mohu vstoupit do skupiny? | Je možno se připojit ke skupině? | Mohu se připojit ke skupině? | Môžem sa pridať do skupiny? | Puedo unirme al grupo? | Môžem sa pridať do skupiny? | Mohu se připojit ke skupině? | Kas saaksin grupiga liituda? | Võin ma grupiga liituda? | Posso unirmi al gruppo? | Pot să mă alătur grupului? | Je možno se připojit ke skupině? | Ali lahko pristopim k skupini? | Hozzá tudnék csatlakozni a csoporthoz? | Pot să mă alătur grupului? | Võin ma grupiga liituda? | Kan ik lid worden van de groep? | Kan jeg bli med i gruppen? | Kas saaksin grupiga liituda? | Võin ma grupiga liituda? | Pot să mă alătur grupului? | Je možno se připojit ke skupině? | Kas saaksin grupiga liituda? | Võin ma grupiga liituda? | Posso unirmi al gruppo? | Je možno se připojit ke skupině? | Hozzá tudnék csatlakozni a csoporthoz? | Kas galėčiau prisijungti prie grupės? | Môžem sa pridať do skupiny? | Je možno se připojit ke skupině? | Kan ik lid worden van de groep? | Posso unirmi al gruppo? | Posso entrar no grupo? | Kas galėčiau prisijungti prie grupės? | Mohu se připojit ke skupině? | Puedo unirme al grupo? | Posso entrar no grupo? | Pot să mă alătur grupului? | Je možno se připojit ke skupině? | Mohu vstoupit do skupiny? | Môžem sa pridať do skupiny? | Mohu se připojit ke skupině? | Ali lahko pristopim k skupini? | Posso aderir ao grupo? | Puedo formar parte del grupo? | Je možno se připojit ke skupině? | Mohu se připojit ke skupině? | Môžem sa pridať do skupiny? | Posso unirmi al gruppo? | Mohu se připojit ke skupině? | Kas galėčiau prisijungti prie grupės? | Pot să mă alătur grupului? | Puedo unirme al grupo? | Posso entrar no grupo? | Mohu vstoupit do skupiny? | Puedo formar parte del grupo? | Môžem sa pridať do skupiny? | Kas galėčiau prisijungti prie grupės? | Pot să mă alătur grupului? | Mohu se připojit ke skupině? | Môžem sa pridať do skupiny? | Mohu vstoupit do skupiny? | Puedo unirme al grupo? | Mohu vstoupit do skupiny? | Posso unirmi al gruppo? | Mohu vstoupit do skupiny? | Posso unirmi al gruppo? | Môžem sa pridať do skupiny? | Mohu vstoupit do skupiny?";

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
        httpPost.setHeader("x-fb-friendly-name", "GroupsCometRequestToParticipateOnJoinDialogQuery");

        String requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=16&dpr=1&__ccg=EXCELLENT&__rev=1011136669&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&__aaid=0&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=GroupsCometRequestToParticipateOnJoinDialogQuery&variables={\"groupID\":\"GROUPIDD\",\"scale\":1}&server_timestamps=true&doc_id=6925159420856679";
        requestBody = requestBody.replace("UIDUSER", uidUser);
        requestBody = requestBody.replace("FBJAZOEST", jazoest);
        requestBody = requestBody.replace("GROUPIDD", uidGroup);
        requestBody = requestBody.replace("FBDTSG", fb_dtsg);

        String PARAGRAPH_Tra_Loi = "";
        String CHECKBOXES_Tra_Loi = "";
        String MULTIPLE_CHOICE_Tra_Loi = "";

        HttpEntity entity2 = new StringEntity(requestBody);
        httpPost.setEntity(entity2);

        HttpResponse response = httpClient.execute(httpPost);
        String responseBody = EntityUtils.toString(response.getEntity());
        System.out.println(responseBody);
        if (responseBody.contains("community_participation_questions")) {
            System.out.println(">>>>>>Vao day ");
            JSONObject jsonObject = new JSONObject(responseBody);
            JSONArray community_participation_questions = jsonObject.getJSONObject("data").getJSONObject("group")
                    .getJSONArray("community_participation_questions");
            JSONArray membership_questions = jsonObject.getJSONObject("data").getJSONObject("group")
                    .getJSONArray("membership_questions");
            Boolean is_rules_agreement_enabled = jsonObject.getJSONObject("data").getJSONObject("group")
                    .getBoolean("is_rules_agreement_enabled");

            // nếu có câu hỏi và yêu cầu đồng ý
            if (community_participation_questions.length() != 0 || membership_questions.length() != 0
                    || is_rules_agreement_enabled) {
                System.out.println(community_participation_questions);

                for (int i = 0; i < community_participation_questions.length(); i++) {

                    String participation_question_type = community_participation_questions.getJSONObject(i)
                            .getString("participation_question_type");
                    System.out.println(participation_question_type + "       " + i);
                    String idQuestion = community_participation_questions.getJSONObject(i).get("id") + "";
                    if (participation_question_type.equals("PARAGRAPH")) {
                        System.out.println("para");
                        PARAGRAPH_Tra_Loi = "{\"answer\":\"QUESTTION_AS\",\"question_id\":\"QUESTIONID\",\"selected_options\":null}";
                        Random random = new Random();
                        int randomNumber = random.nextInt(listCauTraLoi.split("\\|").length - 1);
                        String cauTraLoi = listCauTraLoi.split("\\|")[randomNumber];

                        PARAGRAPH_Tra_Loi = PARAGRAPH_Tra_Loi.replace("QUESTTION_AS", cauTraLoi);
                        System.out.println("random: " + cauTraLoi);
                        PARAGRAPH_Tra_Loi = PARAGRAPH_Tra_Loi.replace("QUESTIONID", idQuestion);

                    }
                    if (participation_question_type.equals("CHECKBOXES")) {
                        String participation_question_options_ID = community_participation_questions.getJSONObject(i)
                                .getJSONObject("participation_question_options")
                                .getJSONArray("edges").getJSONObject(0).getJSONObject("node").get("id") + "";
                        CHECKBOXES_Tra_Loi = "{\"answer\":null,\"question_id\":\"QUESTIONID\",\"selected_options\":[\"SELECTOPTION\"]}";
                        CHECKBOXES_Tra_Loi = CHECKBOXES_Tra_Loi.replace("QUESTIONID", idQuestion);
                        CHECKBOXES_Tra_Loi = CHECKBOXES_Tra_Loi.replace("SELECTOPTION",
                                participation_question_options_ID);
                        System.out.println(PARAGRAPH_Tra_Loi);

                    }
                    if (participation_question_type.equals("MULTIPLE_CHOICE")) {

                        String participation_question_options_ID = community_participation_questions.getJSONObject(i)
                                .getJSONObject("participation_question_options")
                                .getJSONArray("edges").getJSONObject(0).getJSONObject("node").get("id") + "";
                        System.out.println(participation_question_options_ID);
                        MULTIPLE_CHOICE_Tra_Loi = "{\"answer\":null,\"question_id\":\"QUESTIONID\",\"selected_options\":[\"SELECTOPTION\"]}";
                        MULTIPLE_CHOICE_Tra_Loi = MULTIPLE_CHOICE_Tra_Loi.replace("QUESTIONID", idQuestion);
                        MULTIPLE_CHOICE_Tra_Loi = MULTIPLE_CHOICE_Tra_Loi.replace("SELECTOPTION",
                                participation_question_options_ID);
                    }
                }

                // Lay cau hoi xong bat dau tra loi
                urlReferRer = urlReferRer.replace("UIDGROUP", uidGroup);
                httpPost = new HttpPost(urlClaimGroups);
                cookieHeader = new BasicHeader("Cookie", cookie);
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
                httpPost.setHeader("x-fb-friendly-name", "useGroupsCometParticipationAnswersSaveMutation");
                requestBody = "av=UIDUSER&__user=UIDUSER&__a=1&__req=11&__hs=19753.HYP:comet_pkg.2.1..2.1&dpr=1&__ccg=EXCELLENT&__rev=1011112398&__comet_req=15&fb_dtsg=FBDTSG&jazoest=FBJAZOEST&lsd=CY5HDbVkN0DThl6SSy3iB6&__aaid=0&__spin_b=trunk&fb_api_caller_class=RelayModern&fb_api_req_friendly_name=useGroupsCometParticipationAnswersSaveMutation&variables={\"input\":{\"client_mutation_id\":\"2\",\"actor_id\":\"UIDUSER\",\"answers\":[";
                String anserConcat = "";
                ArrayList<String> listAnswer = new ArrayList<String>();
                if (PARAGRAPH_Tra_Loi != "") {
                    listAnswer.add(PARAGRAPH_Tra_Loi);
                }
                if (MULTIPLE_CHOICE_Tra_Loi != "") {
                    listAnswer.add(MULTIPLE_CHOICE_Tra_Loi);
                }
                if (CHECKBOXES_Tra_Loi != "") {
                    listAnswer.add(CHECKBOXES_Tra_Loi);
                }
                if (listAnswer.size() == 1) {
                    anserConcat = listAnswer.get(0);
                }
                if (listAnswer.size() == 2) {
                    anserConcat = listAnswer.get(0) + "," + listAnswer.get(1);
                }
                if (listAnswer.size() == 3) {
                    anserConcat = listAnswer.get(0) + "," + listAnswer.get(1) + "," + listAnswer.get(2);
                }
                requestBody += anserConcat
                        + "],\"group_id\":\"GROUPIDD\",\"rules_agreement_status\":\"ACCEPT_RULES\"},\"inviteShortLinkKey\":null,\"feedType\":\"DISCUSSION\",\"groupID\":\"GROUPIDD\",\"profileID\":null,\"scale\":1,\"renderLocation\":\"group_mall\"}&server_timestamps=true&doc_id=7119249141523902";
                requestBody = requestBody.replace("UIDUSER", uidUser);
                requestBody = requestBody.replace("FBJAZOEST", jazoest);
                requestBody = requestBody.replace("GROUPIDD", uidGroup);
                requestBody = requestBody.replace("FBDTSG", fb_dtsg);

                entity2 = new StringEntity(requestBody);
                httpPost.setEntity(entity2);

                response = httpClient.execute(httpPost);
                responseBody = EntityUtils.toString(response.getEntity());
                // System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>");
                // System.out.println(responseBody);

                if (responseBody.contains("errors") && responseBody.contains("message")) {
                    return "Tra loi false";

                } else {
                    return "Tra loi OK";
                }

            } else {

                System.out.println("Khong cau hoi");
                return "No questions";
            }
            ///

        }

        return "Join roi nhung khong biet tra loi chua";

    }

    public static ArrayList<String> ConverFileToList(String Path) {
        Path pathFile = Paths.get(Path);
        ArrayList<String> list = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(pathFile)) {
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

}
