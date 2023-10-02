package controllers;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;

public class RequestScanUID implements Runnable {
    private String cookie;
    private String proxy;
    private String keyWords;
    private int totalUID;
    private static final Object fileLock = new Object();
    private static final Object fileLockName = new Object();

    private String pathFileUID = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt";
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

    public String getProxy() {
        return this.proxy;
    }

    public RequestScanUID(String cookie, String proxy, String keyWords) throws IOException {
        this.cookie = cookie;
        this.proxy = proxy;
        this.keyWords = keyWords;
    }

    public static void main(String[] args) throws IOException {
        String fileCookie = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\CookieScanUID.txt";
        String fileKeyWords = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\KeyWords.txt";
        String fileProxies = "C:\\Users\\Phamp\\eclipse-workspace\\Swing\\Proxies.txt";
        ArrayList<String> listKeyWords = FileIO.ConverFileToList(fileKeyWords);
        ArrayList<String> proxies = FileIO.ConverFileToList(fileProxies);
        ArrayList<String> cookies = FileIO.ConverFileToList(fileCookie);

        ExecutorService executor = Executors.newFixedThreadPool(ContainsVariable.threadRequestScanUID);
        // int flagProxy = 0;

        for (int i = 0; i < listKeyWords.size(); i++) {
            // if (flagProxy >= proxies.size() - 1) {
            // System.out.println("Vao day");
            // System.out.println(flagProxy);
            // flagProxy = 0;
            // }
            Random random = new Random();

            int randomIndexPRoxy = random.nextInt(proxies.size()); // The argument specifies the upper bound (exclusive)

            Runnable worker = new RequestScanUID(cookies.get(i), proxies.get(randomIndexPRoxy), listKeyWords.get(i));
            executor.execute(worker);

            // flagProxy++;
        }

        executor.shutdown(); // Đánh dấu hoàn thành tất cả các công việc đã đưa vào ThreadPoolExecutor
        while (!executor.isTerminated()) {
            // System.out.println("Scan ...");
        }
        System.out.println("Scan Done");

    }

    @Override
    public void run() {
        ArrayList<String> dataUID = new ArrayList<>();
        ArrayList<String> dataNameGroups = new ArrayList<>();

        String threadName = Thread.currentThread().getName();
        // String uidUser = this.cookie.split(";")[1].split("=")[1];
        String uidUserArr[] = this.cookie.split(";");
        String uidUser = "";
        for (String uid : uidUserArr) {
            if (uid.contains("c_user")) {
                uidUser = uid.split("=")[1];
            }
        }

        int totalUID = 0;

        String[] infosProxy = proxy.split("\\:");
        String host = infosProxy[2];
        int port = Integer.parseInt(infosProxy[3]);
        String proxyUsername = infosProxy[0];
        String proxyPassword = infosProxy[1];
        String[] listKeyWords = this.getKeyWords().split("\\|");
        HttpHost proxy = new HttpHost(host, port);
        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(
                new AuthScope(host, port),
                new UsernamePasswordCredentials(proxyUsername, proxyPassword));
        // PrintWriter writer = null;
        // PrintWriter writerName = null;
        RequestConfig requestConfig = RequestConfig.custom()
                .setRedirectsEnabled(false) // Chặn tự động redirect
                .build();
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credentialsProvider)
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setSocketTimeout(5000)
                        .setConnectTimeout(5000)
                        .build())
                .setProxy(proxy)
                .setDefaultRequestConfig(requestConfig)
                // .setRedirectStrategy(new LaxRedirectStrategy())
                .build()) {

            String url = "";
            String userAgent = getRandomUserAgent();

            for (String key : listKeyWords) {
                int currentPage = 0;
                for (int page = 0; page <= ContainsVariable.numberPageGetUID; page++) {
                    // writer = new PrintWriter(
                    // new FileWriter(this.getPathFileUID(), true));
                    // writerName = new PrintWriter(
                    // new OutputStreamWriter(new FileOutputStream(pathNameGroups, true), "UTF-8"));
                    // Search
                    if (page == 0) {
                        url = getUrl(key, ContainsVariable.isPublic);
                    }
                    HttpGet httpGet = new HttpGet(url);
                    Header cookieHeader = new BasicHeader("Cookie", this.getCookie());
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

                    randomSleep(ContainsVariable.maxDelayScanUID, ContainsVariable.maxDelayScanUID);
                    HttpResponse response = httpClient.execute(httpGet);
                    StatusLine statusLine = response.getStatusLine();
                    int statusCode = statusLine.getStatusCode();
                    // System.out.println(statusCode);

                    if (statusCode != 200) {
                        // writer.close();
                        // writerName.close();
                        throw new Exception(uidUser + "Check Point");
                    }

                    String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
                    Document document = Jsoup.parse(htmlContent);
                    Elements anchorTagsWithKeyword = document.select("a[href*=group_id]");
                    for (Element anchorTag : anchorTagsWithKeyword) {
                        String tagUrl = anchorTag.toString();
                        String uid = tagUrl.substring(tagUrl.indexOf("group_id=") + 9,
                                tagUrl.indexOf("&amp;is_inline"));

                        // --------------
                        dataUID.add(uid);

                        // --------------
                        // writer.println(uid);
                        totalUID++;
                    }
                    // Tìm name
                    Elements nameGroupsDiv = document.select("div.cg");
                    for (Element nameDiv : nameGroupsDiv) {
                        // writerName.println(nameDiv.text());
                        // --------------
                        dataNameGroups.add(nameDiv.text());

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
                        // writer.close();
                        // writerName.close();
                        break;
                    }
                    // writer.close();
                    // writerName.close();
                    System.out.println(
                            threadName + " | " + uidUser + " looking " + totalUID + " UID" + " in page " + currentPage);
                }
                synchronized (fileLock) {
                    try (PrintWriter writer = new PrintWriter(
                            new FileWriter(this.getPathFileUID(), true))) {
                        for (String uid : dataUID) {
                            writer.println(uid);
                            writer.flush();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                dataUID.clear();
            }
            this.totalUID += totalUID;
            // synchronized (fileLock) {
            // try (PrintWriter writer = new PrintWriter(
            // new FileWriter(this.getPathFileUID(), true))) {
            // for (String uid : dataUID) {
            // writer.println(uid);
            // writer.flush();
            // }
            // // writer.println(uid);
            // // writer.flush(); // Đảm bảo dữ liệu được ghi ngay lập tức
            // } catch (IOException e) {
            // e.printStackTrace();
            // }
            // }
            synchronized (fileLockName) {
                try (PrintWriter writer = new PrintWriter(
                        new OutputStreamWriter(new FileOutputStream(pathNameGroups, true),
                                StandardCharsets.UTF_8))) {
                    for (String name : dataNameGroups) {
                        writer.println(name);
                        writer.flush();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("Thread " + threadName + " |UID:" + uidUser + " has found " + totalUID);

            return;

        } catch (

        Exception e) {
            System.out.println("Thread " + threadName + " |UID:" + uidUser + " has found " + totalUID);

            e.printStackTrace();
        } finally {
            System.out.println("Lỗi gì hả");
            // if (writer != null) {
            // writer.close();
            // }
            // if (writerName != null) {
            // writerName.close();
            // }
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

    public static void randomSleep(int minDelay, int maxDelay) throws InterruptedException {
        Random rand = new Random();
        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay; // Tạo thời gian chờ ngẫu nhiên trong khoảng //
        Thread.sleep(delay);
    }

}
