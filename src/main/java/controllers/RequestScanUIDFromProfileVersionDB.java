package controllers;

import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import controllers.Cons.untils.until;

import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.apache.http.HttpResponse;

public class RequestScanUIDFromProfileVersionDB implements Runnable {
    private String cookie;
    private String proxy;
    private String token;
    private ArrayList<String> dataUID;

    private final MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");

    private String pathFileUID = "./DataUID.txt";

    FileWriter fileWriter;
    public static Set<String> setIndexWordsErrors = new HashSet<>();
    private static final Object fileWriteLock = new Object();

    public void setPathFileUID(String path) {
        this.pathFileUID = path;
    }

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

    public ArrayList<String> getDataUID() {
        return this.dataUID;
    }

    public void setDataUID(ArrayList<String> dataUID) {
        this.dataUID = dataUID;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getProxy() {
        return this.proxy;
    }

    public RequestScanUIDFromProfileVersionDB(String cookie, String token, ArrayList<String> listUID, String proxy) {
        this.cookie = cookie;
        this.token = token;
        this.dataUID = listUID;
        this.proxy = proxy;

    }

    public static void main(String[] args) throws IOException {

        String fileCookie = "./CookieScanUID.txt";
        String fileUID = "./UIDUSER.txt";
        String fileProxies = "./Proxies.txt";
        String fileToken = "./TokenScanUID.txt";

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanInforGroups);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<String> tokens = FileIO.ConverFileToList(fileToken);
        int flagCookieToken = 0;
        int flagProxy = 0;

        ArrayList<ArrayList<String>> dataUIDSplit = splitUID(cookies.size(), fileUID);
        System.out.println(dataUIDSplit.size());
        for (int i = 0; i < cookies.size(); i++) {
            if (flagCookieToken == (cookies.size() - 1)) {
                flagCookieToken = 0;
            }
            if (flagProxy == (proxies.size() - 1)) {
                flagProxy = 0;
            }

            Runnable worker = new RequestScanUIDFromProfileVersionDB(cookies.get(flagCookieToken),
                    tokens.get(flagCookieToken),
                    dataUIDSplit.get(i), proxies.get(flagProxy));
            executor.execute(worker);
            flagCookieToken++;
            flagProxy++;
        }

        executor.shutdown();
        while (!executor.isTerminated()) {
        }
        System.out.println("Scan Done");

    }

    @Override
    public void run() {
        String cookieUser = null;
        String userAgent = "";
        String uidUser = "";
        String threadName = Thread.currentThread().getName();

        System.out.println(threadName + " start scanning " + this.dataUID.size());
        try {
            Map<String, String> mapInfosAccount = until.getCookie(this.cookie);
            uidUser = mapInfosAccount.get("UID");
            cookieUser = mapInfosAccount.get("cookie");
            userAgent = mapInfosAccount.get("userAgent");
        } catch (IOException e) {
            e.printStackTrace();
        }
        HttpClient httpClient = null;
        httpClient = until.configHTTPClient(httpClient, proxy);

        String inforGroup;

        for (String uidProfile : this.dataUID) {
            inforGroup = "";
            try {
                until.randomSleep(ContainsVariable.minDelayScanUID, ContainsVariable.maxDelayScanUID);
                inforGroup = getUIDFromProfile(httpClient, uidProfile, uidUser, cookieUser, this.token, userAgent,
                        mongoClient);

            } catch (Exception e) {
                e.printStackTrace();
                System.out.println(uidProfile + "ERROR Proxy , next UID ....");
                try {
                    until.randomSleep(1000, 6000);
                } catch (InterruptedException e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
                }
                continue;
            }

            if (inforGroup.equals("368")) {
                System.out.println("block fast");
                break;
            }
            if (inforGroup.equals("190")
                    || inforGroup.equals("104")) {
                System.out.println(uidUser + " Loi Code " + inforGroup);
                break;
            }
            if (inforGroup.equals("1")) {
                System.out.println(uidUser + " Loi Code " + inforGroup);
                // lỗi này là do time out hoạc không xác định, thay uid vẫn chạy
                continue;
            }
            if (inforGroup.contains("khong co du lieu XXX")) {
                System.out.println(uidUser + " :" + uidProfile + " 0 line");
                continue;
            }
            if (inforGroup != "") {
                synchronized (fileWriteLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "./DataUID.txt", true),
                                    StandardCharsets.UTF_8))) {

                        writer.println(inforGroup);
                        writer.flush();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                // listInfoGr.add(inforGroup);
            }

            try {
                until.randomSleep(7000, 16000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

    }

    public static ArrayList<ArrayList<String>> splitUID(int countCookies, String path) throws IOException {

        BufferedReader reader = new BufferedReader(new FileReader(path));
        int lineOfFile = (int) reader.lines().count();
        System.out.println(lineOfFile);
        countCookies = (int) Math.ceil(lineOfFile / countCookies);
        System.out.println(countCookies);
        String line;
        reader.close();
        reader = new BufferedReader(new FileReader(path));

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
            if (lineCount == countCookies) {
                partsUID.add(new ArrayList<>(listCurrentPartUID));

                listCurrentPartUID = new ArrayList<>();

                lineCount = 0;
            }

        }
        reader.close();
        return partsUID;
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

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay;
        Thread.sleep(delay);
    }

    // Method Scan ID Graph
    public static String getUIDFromProfile(HttpClient httpClient, String uidProfile, String uidUser, String cookieUser,
            String token,
            String userAgent, MongoClient mongoClient) throws UnsupportedEncodingException {

        String inforGroup = "";
        String url = "https://graph.facebook.com/graphql?access_token=USERTOKEN&q=nodes(PROFILEID)";
        String param = "{groups{nodes{id,name,viewer_post_status,visibility,group_member_profiles{count}}}}";
        String encodedParam = "";
        try {
            encodedParam = URLEncoder.encode(param, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.err.println("UTF-8 encoding is not supported.");
        }
        url += encodedParam;
        url = url.replace("PROFILEID", uidProfile);
        url = url.replace("USERTOKEN", token);

        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Referer", "https://facebook.com/");
        httpPost.setHeader("Accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        httpPost.setHeader("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
        httpPost.setHeader("Dpr", "1");
        httpPost.setHeader("Sec-Ch-Prefers-Color-", "light");
        httpPost.addHeader("cookie", cookieUser);

        httpPost.setHeader("Sec-Ch-Ua",
                "\"Chromium\";v=\"118\", \"Google Chrome\";v=\"118\", \"Not=A?Brand\";v=\"99\"");
        httpPost.addHeader("Sec-Ch-Ua-Full-Version-List", "");

        httpPost.setHeader("Sec-Ch-Ua-Mobile", "?0");
        httpPost.setHeader("Sec-Ch-Ua-Model", "");
        httpPost.setHeader("Sec-Ch-Ua-Platform", "\"Windows\"");
        httpPost.setHeader("Sec-Ch-Ua-Platform-Version", "\"\"");
        httpPost.setHeader("Sec-Fetch-Dest", "document");
        httpPost.setHeader("Sec-Fetch-Mode", "navigate");
        httpPost.setHeader("Sec-Fetch-Site", "none");
        httpPost.setHeader("Sec-Fetch-User", "?1");
        httpPost.addHeader("User-Agent", userAgent);
        try {
            HttpResponse response = httpClient.execute(httpPost);
            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");

            JSONObject objectInforGroups = new JSONObject(htmlContent);
            if (objectInforGroups.has("error")) {

                if (objectInforGroups.getJSONObject("error").has("api_error_code")) {
                    String errorCode = objectInforGroups.getJSONObject("error").get("api_error_code") + "";
                    return errorCode;
                }
                if (objectInforGroups.getJSONObject("error").has("code")) {
                    String errorCode = objectInforGroups.getJSONObject("error").get("code") + "";
                    return errorCode;
                }
            }
            try {
                if (objectInforGroups.length() == 0) {
                    return "khong co du lieu XXX";
                }
                MongoDatabase database = mongoClient.getDatabase("VanPhuFB");
                MongoCollection<org.bson.Document> collection = database.getCollection("UIDGroups");

                JSONArray listGroup = objectInforGroups.getJSONObject(uidProfile).getJSONObject("groups")
                        .getJSONArray("nodes");

                System.out.println(uidProfile + " joined " + listGroup.length() + " group");
                for (int i = 0; i < listGroup.length(); i++) {
                    JSONObject detailInfosGroup = listGroup.getJSONObject(i);
                    String uidGr = detailInfosGroup.get("id") + "";
                    String name = detailInfosGroup.get("name") + "";
                    String postStatus = detailInfosGroup.get("viewer_post_status") + "";
                    // String visibility = detailInfosGroup.get("visibility") + "";
                    String membersCount = detailInfosGroup.getJSONObject("group_member_profiles").get("count") + "";
                    String location = ContainsVariable.locations;
                    if (Integer.parseInt(membersCount) > ContainsVariable.membersCountClaimUIDProfile) {
                        Document document = new Document("UID", uidGr)
                                .append("Name", name)
                                .append("Members", Integer.parseInt(membersCount))
                                .append("Admins", 9999)
                                .append("Location", location.trim())
                                .append("PostStatus", postStatus);

                        try {
                            collection.insertOne(document);
                            inforGroup += uidGr + "\n";

                        } catch (Exception e) {
                            Document filter = new Document("UID", uidGr);
                            Document document2 = new Document("UID", uidGr)
                                    .append("Name", name)
                                    .append("Members", Integer.parseInt(membersCount))
                                    .append("Location", location.trim())
                                    .append("PostStatus", postStatus);
                            Document update = new Document("$set", document2);

                            collection.updateOne(filter, update);
                            System.out.println(uidGr + ": " + membersCount + " update");
                            // e.printStackTrace();
                            // continue;
                        }

                        // inforGroup += uidGr + "|" + name + "|" + membersCount + "\n";
                        // inforGroup += uidGr + "|" + name + "|" + membersCount + "|" + postStatus +
                        // "\n";

                    }
                    // inforGroup += uidGr + "|" + name + "|" + membersCount + "\n";
                }
                if (inforGroup.endsWith("\n")) {
                    return inforGroup.substring(0, inforGroup.length() - 1);
                }
                return inforGroup;

            } catch (Exception e) {
                System.out.println(uidUser + " Loi roi");
                // until.logger(uidUser + ":" + uidProfile + ":" + htmlContent);
                e.printStackTrace();
            }

        } catch (Exception e) {
            System.out.println(uidUser + " Scan GROUP ERROR" + uidProfile);
            e.printStackTrace();
        }
        return "";
    }

}