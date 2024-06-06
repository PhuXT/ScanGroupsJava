package controllers;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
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

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.bson.codecs.pojo.PojoCodecProvider;

import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import controllers.Cons.untils.until;

import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.apache.http.HttpResponse;
import org.apache.http.ParseException;
import org.apache.http.StatusLine;

public class RequestScanUID implements Runnable {
    private String cookie;
    private String proxy;
    private String keyWords;
    private static final Object fileLock = new Object();
    private ArrayList<String> listKeyWord;
    public static final MongoClient mongoClient = MongoClients.create("mongodb://PVP123456:PVP123456@localhost:27017/");

    private String pathFileUID = "./DataUID.txt";
    public static String pathNameGroups = "./NameGroups.txt";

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

    public RequestScanUID(String cookie, String proxy, String keyWords) throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.keyWords = keyWords;
    }

    public RequestScanUID(String cookie, String proxy, ArrayList<String> listKeyWords) throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.listKeyWord = listKeyWords;
    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "./CookieScanUID.txt";
        String fileKeyWords = "./KeyWordsMFB.txt";
        String fileProxies = "./Proxies.txt";
        // ArrayList<String> listKeyWords = FileIO.ConverFileToList(fileKeyWords);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);
        ArrayList<ArrayList<String>> listKeyWord = splitUID(ContainsVariable.countKeyWordCheck, fileKeyWords);

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanUID);
        // int flagProxy = 0;

        for (int i = 0; i < cookies.size(); i++) {
            Random random = new Random();
            int randomIndexPRoxy = random.nextInt(proxies.size());
            Runnable worker = new RequestScanUID(cookies.get(i), proxies.get(randomIndexPRoxy), listKeyWord.get(i));
            executor.execute(worker);
        }

        while (!executor.isTerminated()) {
        }
        System.out.println("Scan Done");

    }

    @Override
    public void run() {

        String threadName = Thread.currentThread().getName();
        String uidUser = "";
        String cookieUser = "";
        String userAgent = "";
        ArrayList<String> dataNameGroups = new ArrayList<>();
        MongoDatabase database = mongoClient.getDatabase("VanPhuFB");
        MongoCollection<UID> collection = database.getCollection("UIDGroups", UID.class);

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

        try {
            System.out.println(this.getListKeyWord());
            for (String key : this.getListKeyWord()) {

                until.randomSleep(ContainsVariable.minDelayScanUID, ContainsVariable.maxDelayScanUID);
                Set<String> setUIDGroups = getUIDGroups(httpClient, cookieUser, key, userAgent, uidUser);
                System.out.println(
                        threadName + " " + uidUser + " receive " + setUIDGroups.size() + " UID + KEYWORD:" + key);

                synchronized (fileLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(
                                            "./DataUIDKeyWords.txt", true),
                                    StandardCharsets.UTF_8))) {
                        for (String UID : setUIDGroups) {
                            // Thêm vào trong db base
                            try {
                                UID uidGroup = new UID(UID, "NAN", 99, 9999, ContainsVariable.locations,
                                        "NAN");
                                collection.insertOne(uidGroup);
                            } catch (Exception e) {
                                System.out.println(UID + "  Exist");
                            }

                            // Thêm vào trong db base
                            writer.println(UID);
                            writer.flush();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (ParseException | IOException | InterruptedException e) {
            e.printStackTrace();
        }

    }

    public static String getUrl(String keyWord, boolean isPublic) {
        String keyWordEnCoded = "";
        try {
            keyWordEnCoded = URLEncoder.encode(keyWord, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        // String url =
        // "https://mbasic.facebook.com/search/groups/?q=keyword&source=filter&isTrending=0&paipv=0&eav=Afap1LprYGhHGDK3hyEbjZoS4CmwB-12_qNLxxzsYNIXY4OFxvbQgzlohyHT47K2QXI&cursor=AbqM9PlCmeRXv-wQELcCWj9v9QM3CnpR7uulYYi7guFiLoKfhmaAlvo3v62GjGd_IkY3pd39TKbFRMG3PBJfL7xAwkBcy3MbcJI7TxWAR8hqPgG50s36-xYejghIlVhfVw5zqqIe0RUKq9RsUU7l3A2iSH-rEhzN8epoE2fcH_F2X31CIeo8Y_TCRADEmNOvhjfZYWVpp1e-egkFY3Of4u5QqkKLrjR-DxwdI9_f_QGt_O1tiLkewWfu8GFfuJwJlpiAnX9Id1T5pG3SZfziFtfzYme4DrcPQFibQ0nSg3rGMRSr7ZQdzCxQhA8k7fQLdRmJOtgtPUw5n6IcWoAKejhOOaFMNtvX1bmPmSpFf4DOwozscjqqVMnLaKrh0tZ7Ak6ONgnid9Fhdxm82b2J84IWMIke7NwyQmNSaF9U6BHLMQvAJKq3PKYlmWwczq5GKrLF_N8nhDO9nrYg5jCwErAPp_fTQDpfFT4b7-wePsBmxUN3HEadD1CM0e6mNx6GD3kklkI9m6EvW3DEkDw9Rm4IRCIZcRpWL7haxvmKIwp4q4oHOKGSwoAkV1XUgsTgmmxOL0lJn43-A3hUyDWmj1RuE1-CsZBXMsAv809f_knTEvkFQ-Ah_tenScO30l_DG5ioln41LWMAsW86Cgo5Q6FlU6bAKIGad_pxeDaOCikuK7ET8UQuE5ATOC7NF_lhsYDlp7KR9XlLR2q33Q0Bx7GKHJUuSpjbkAJIsJf1TJtYkBThl8izVKmVEDtIED8NLmt7b0aWylflGn3k-7MwDogaVNrsG0WAhYXDyJI19BogP1KmUi29RAjPlbvg_5213ttqN3tDD81OFrgCaYCDVDz4xhMref82fmyFxGGjK9EytFm5JItCTwrLXqyHnOkZgINcf35_0pX2WT1pO--kue9I9JS8PIVtu6rVgNkoLaAtvmSC0i8CVjov2p1wOJh-iWoALgUqC51eOD8lNjZ5-GWJ-t8xhm8EGNPaBKfVX8oIXuqc7BLZ8vV19hTqkdZD788GGgn4jN5b2Ce4dnUbCIVnQqLjlDalIfohnPOZ0wZYLFaMgfzLx3etI6r2BmD1o6KryA9C4J4prbt_NUhdstMIY3jjZdbp5KiSHxmOQdKVKd8kOoxHtXA5jk7-ktW9a0P_a8PxsQ938zxlqpWEX4eRc4Oi7nGqgiDx4B0wNB9w37tHf54zH4FhRBgUjKSO1u5z0IZvcl45jMdNajCQAylMV05kXo5GMZlxfGGUqhCzBtZGm6WPTSNsiR9LaBqHR7xs-4FCwwQPmLv5l8bjWynkNTDo8XKuc2uamswb6qc3zOGTjhBovzhMh9eTgDFuYqKKcCsC80v8uIR3fAGZgUec5GOxSr4GROCgW4ziz1C_4iLAfmE7HTI9IuF3o5pb7IvaiQVNaLUuHDGBUr_9SwnPLgljR-H4Dm9l_C9vZDXZm8y3fj-609e2eQp17VTHS3cRmig9q5RY_ED43SB1bhHv3Uu-c-FkGPlugA0zFYhXnptbOmvRfXSAtVnx5ZT2aLptUgiAMBzEpVl9wfQsJ3ZdPPRy9d9J8WxlyKRzLUSBR75C4RCVEyW69EejodcdMrNjKplNbq5CLejVkw-QSlteX12b9wldw6PT7ecGvfYd-t-xoBFZ5Niqc6BmuvfOOvPDJIeo8A6OwBglzeUaN1_O&pn=2&usid=156d3ce0e2e8b83c30f56b9eb8265714&tsid&refid=46";

        String url = "https://mbasic.facebook.com/search/groups/?q=keyword&source=filter&isTrending=0";
        String filterPublicGroups = "&filters=eyJwdWJsaWNfZ3JvdXBzOjAiOiJ7XCJuYW1lXCI6XCJwdWJsaWNfZ3JvdXBzXCIsXCJhcmdzXCI6XCJcIn0ifQ%3D%3D";
        if (isPublic) {
            url += filterPublicGroups;
        }
        url = url.replace("keyword", keyWordEnCoded);
        return url;
    }

    public static HttpGet getConfigGetCheckLiveCookie(String cookie) {
        HttpGet httpGet = new HttpGet("https://mbasic.facebook.com");
        Header cookieHeader = new BasicHeader("Cookie", cookie);
        httpGet.setHeader(cookieHeader);
        httpGet.setHeader("Accept-Language", "en-US,en;q=0.9");
        httpGet.setHeader("Referer", "https://google.com");
        httpGet.setHeader("Accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
        return httpGet;
    }

    public static String checkStatusCookie(Document document) {
        // 282 //956 //cookie sai //ket tim //live
        return "";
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
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay; // Tạo thời gian chờ ngẫu nhiên trong khoảng //
        Thread.sleep(delay);
    }

    public static Set<String> getUIDGroups(HttpClient httpClient, String cookie, String keyWord, String userAgent,
            String uidUser) throws ParseException, IOException, InterruptedException {
        int currentPage = 0;
        String url = "";
        Set<String> setUIDGroups = new HashSet<>();
        for (int page = 0; page <= ContainsVariable.numberPageGetUID; page++) {
            if (page == 0) {
                url = getUrl(keyWord, ContainsVariable.isPublic);
            }
            HttpGet httpGet = new HttpGet(url);
            Header cookieHeader = new BasicHeader("Cookie", cookie);
            httpGet.setHeader(cookieHeader);
            httpGet.setHeader("Referer", "https://mbasic.facebook.com/");
            httpGet.setHeader("Accept",
                    "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
            httpGet.setHeader("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
            httpGet.setHeader("Dpr", "1");
            httpGet.setHeader("Sec-Ch-Prefers-Color-", "light");

            httpGet.setHeader("Sec-Ch-Ua", "Chromium;v=116, \"Not)A;Brand\";v=24, \"Google Chrome\";v=116");
            httpGet.addHeader("Sec-Ch-Ua-Full-Version-List",
                    "\"Chromium\";v=\"116.0.5845.111\", \"Not)A;Brand\";v=\"24.0.0.0\", \"Google Chrome\";v=\"116.0.5845.111\"");

            httpGet.setHeader("Sec-Ch-Ua-Mobile", "?0");
            httpGet.setHeader("Sec-Ch-Ua-Model", "");
            httpGet.setHeader("Sec-Ch-Ua-Platform", "Windows");
            httpGet.setHeader("Sec-Ch-Ua-Platform-Version", "10.0.0");
            httpGet.setHeader("Sec-Fetch-Dest", "document");
            httpGet.setHeader("Sec-Fetch-Mode", "navigate");
            httpGet.setHeader("Sec-Fetch-Site", "none");
            httpGet.setHeader("Sec-Fetch-User", "?1");
            httpGet.setHeader("Upgrade-Insecure-Requests", "1");
            httpGet.addHeader("User-Agent",
                    userAgent);
            httpGet.setHeader("Viewport-Width", "811");
            until.randomSleep(ContainsVariable.minDelayScanUID, ContainsVariable.maxDelayScanUID);
            HttpResponse response = httpClient.execute(httpGet);
            StatusLine statusLine = response.getStatusLine();
            int statusCode = statusLine.getStatusCode();

            if (statusCode != 200) {
                System.out.println(uidUser + " Check Point ");
                return setUIDGroups;
            }

            String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
            Document document = Jsoup.parse(htmlContent);
            Elements anchorTagsWithKeyword = document.select("a[href*=group_id]");
            for (Element anchorTag : anchorTagsWithKeyword) {
                String tagUrl = anchorTag.toString();
                String uid = tagUrl.substring(tagUrl.indexOf("group_id=") + 9,
                        tagUrl.indexOf("&amp;is_inline"));
                setUIDGroups.add(uid);
            }

            // tìm see more page
            Element divSeeMorePaper = document.getElementById("see_more_pager");
            if (divSeeMorePaper != null) {
                Elements links = divSeeMorePaper.select("a");
                for (Element link : links) {
                    url = link.attr("href");
                }
                currentPage++;
            } else {
                System.out.println(uidUser + " searching limited " + currentPage + " page");
                until.logger(uidUser + "Khong tim thay see more perpage \n" + document);
                break;
            }
            System.out.println(uidUser + " Tim thay" + setUIDGroups.size());

        }

        return setUIDGroups;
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

    public class UID {
        private String UID;
        private String Name;
        private int Members;
        private int Admins;
        private String Location;
        private String PostStatus;

        // Constructors, getters, and setters
        public UID(String UID, String name, int membersCount, int admins, String location, String postStatus) {
            this.UID = UID;
            this.Name = name;
            this.Members = membersCount;
            this.Admins = admins;
            this.Location = location;
            this.PostStatus = postStatus;
        }

        // Getters and setters (omitted for brevity)
    }

}
