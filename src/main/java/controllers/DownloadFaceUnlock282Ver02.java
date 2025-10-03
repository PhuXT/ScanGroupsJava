package controllers;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Time;

public class DownloadFaceUnlock282Ver02 {

    public static void main(String[] args) {
        InputStream inputStream = null;
        FileOutputStream fileOutputStream = null;

        String imageUrl = "URL_CUA_ANH"; // Thay thế URL_CUA_ANH bằng URL thực tế của ảnh bạn muốn tải về.
        int count = 0;
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            for (int i = 0; i <= 20000; i++) {
                try {

                    HttpPost httppost = new HttpPost("https://thispersonnotexist.org/load-faces");
                    httppost.addHeader("accept", "*/*");
                    httppost.addHeader("accept-language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
                    httppost.addHeader("content-type", "application/json");
                    httppost.addHeader("origin", "https://thispersonnotexist.org");
                    httppost.addHeader("priority", "u=1, i");
                    httppost.addHeader("referer", "https://thispersonnotexist.org/");
                    httppost.addHeader("sec-ch-ua",
                            "\"Google Chrome\";v=\"129\", \"Not=A?Brand\";v=\"8\", \"Chromium\";v=\"129\"");
                    httppost.addHeader("sec-ch-ua-mobile", "?0");
                    httppost.addHeader("sec-ch-ua-platform", "\"Windows\"");
                    httppost.addHeader("sec-fetch-dest", "empty");
                    httppost.addHeader("sec-fetch-mode", "cors");
                    httppost.addHeader("sec-fetch-site", "same-origin");
                    httppost.addHeader("user-agent",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36");

                    // TODO
                    String requestBody = "{\"type\":\"M\"}";
                    HttpEntity entity = new StringEntity(requestBody);
                    httppost.setEntity(entity);

                    HttpResponse response = httpClient.execute(httppost);
                    // Phần này thêm vào cho web khác
                    String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");

                    JSONObject jsonObj = new JSONObject(htmlContent);
                    JSONArray listImg = jsonObj.getJSONArray("fc");
                    for (int a = 0; a < listImg.length(); a++) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
                        String timestamp = sdf.format(new Date());
                        String randomId = UUID.randomUUID().toString();

                        String url = "https://thispersonnotexist.org/downloadimage/TARGET";
                        url = url.replace("TARGET", listImg.getString(a));
                        HttpGet httpGet = new HttpGet(url);
                        httpGet.addHeader("accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8");
                        httpGet.addHeader("accept-language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
                        httpGet.addHeader("priority", "i");
                        httpGet.addHeader("referer", "https://thispersonnotexist.org/");
                        httpGet.addHeader("sec-ch-ua",
                                "\"Google Chrome\";v=\"129\", \"Not=A?Brand\";v=\"8\", \"Chromium\";v=\"129\"");
                        httpGet.addHeader("sec-ch-ua-mobile", "?0");
                        httpGet.addHeader("sec-ch-ua-platform", "\"Windows\"");
                        httpGet.addHeader("sec-fetch-dest", "image");
                        httpGet.addHeader("sec-fetch-mode", "no-cors");
                        httpGet.addHeader("sec-fetch-site", "same-origin");
                        httpGet.addHeader("user-agent",
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36");
                        // Kiểm tra phản hồi
                        response = httpClient.execute(httpGet);
                        if (response.getStatusLine().getStatusCode() == 200) {
                            entity = response.getEntity();
                            if (entity != null) {
                                try {
                                    inputStream = entity.getContent();
                                    // TODO
                                    fileOutputStream = new FileOutputStream(
                                            "C:\\Users\\Administrator\\Desktop\\Image\\MALE\\" + listImg.getString(a)
                                                    + timestamp + randomId
                                                    + ".jpeg");
                                    byte[] buffer = new byte[1024];
                                    int bytesRead;
                                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                                        fileOutputStream.write(buffer, 0, bytesRead);
                                    }

                                } catch (Exception e) {
                                    System.out.println("vao day");
                                    inputStream.close();
                                    fileOutputStream.close();
                                    e.printStackTrace();
                                    break;
                                }
                            }
                        }
                        inputStream.close();
                        fileOutputStream.close();
                        count++;
                        System.out.println("Tải Ok " + count);
                    }
                } catch (Exception e) {
                    continue;
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
