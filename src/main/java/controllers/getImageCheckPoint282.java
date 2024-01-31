package controllers;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.http.HttpClient;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

public class getImageCheckPoint282 {
    public static void main(String[] args) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            for (int i = 0; i <= 20000; i++) {
                HttpGet httpGet = new HttpGet("https://api.unrealperson.com/person");
                httpGet.addHeader("Accept", "application/json, text/plain, */*");
                httpGet.addHeader("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
                httpGet.addHeader("Connection", "keep-alive");
                httpGet.addHeader("Origin", "https://www.unrealperson.com");
                httpGet.addHeader("Referer", "https://www.unrealperson.com/");
                httpGet.addHeader("Sec-Fetch-Dest", "empty");
                httpGet.addHeader("Sec-Fetch-Mode", "cors");
                httpGet.addHeader("Sec-Fetch-Site", "same-site");
                httpGet.addHeader("User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36");
                httpGet.addHeader("sec-ch-ua",
                        "\"Google Chrome\";v=\"119\", \"Chromium\";v=\"119\", \"Not?A_Brand\";v=\"24\"");
                httpGet.addHeader("sec-ch-ua-mobile", "?0");
                httpGet.addHeader("sec-ch-ua-platform", "\"Windows\"");

                HttpResponse response = httpClient.execute(httpGet);
                HttpEntity entity = response.getEntity();
                String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
                JSONObject obj = new JSONObject(htmlContent);
                String imgURL = obj.getString("image_url");
                System.out.println(imgURL);

                String urlAnh = "https://api.unrealperson.com/image?name=NAME&type=tpdne";
                urlAnh = urlAnh.replace("NAME", imgURL);
                httpGet = new HttpGet(urlAnh);
                httpGet.addHeader("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8");
                httpGet.addHeader("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7");
                httpGet.addHeader("Connection", "keep-alive");
                httpGet.addHeader("Cookie",
                        "_gid=GA1.2.938158836.1700508149; __gads=ID=8603d1c7132de704:T=1700556640:RT=1700556640:S=ALNI_MZqAHyh6fKee3V6IDM3zBmylGEeKQ; __gpi=UID=00000c91e1b9b5df:T=1700556640:RT=1700556640:S=ALNI_Mb6On_o7IjHAPHtXF4K2FVwZROp2A; _ga_N9K792625E=GS1.1.1700556639.33.1.1700556795.0.0.0; _ga=GA1.1.184492957.1693247273");
                httpGet.addHeader("Referer", "https://www.unrealperson.com/");
                httpGet.addHeader("Sec-Fetch-Dest", "image");
                httpGet.addHeader("Sec-Fetch-Mode", "no-cors");
                httpGet.addHeader("Sec-Fetch-Site", "same-site");
                httpGet.addHeader("User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36");
                httpGet.addHeader("sec-ch-ua",
                        "\"Google Chrome\";v=\"119\", \"Chromium\";v=\"119\", \"Not?A_Brand\";v=\"24\"");
                httpGet.addHeader("sec-ch-ua-mobile", "?0");
                httpGet.addHeader("sec-ch-ua-platform", "\"Windows\"");
                response = httpClient.execute(httpGet);
                entity = response.getEntity();
                if (entity != null) {
                    // Lấy dữ liệu của ảnh từ response
                    byte[] imageBytes = EntityUtils.toByteArray(entity);
                    // Tạo tên tệp duy nhất dựa trên thời gian và UUID
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
                    String timestamp = sdf.format(new Date());
                    String randomId = UUID.randomUUID().toString();
                    String fileName = "D:\\TEMPPPPPPPPPPPPPPPPPPPPP\\Anh\\image_" + timestamp +
                            "_" + randomId
                            + ".jpg";
                    // Định đường dẫn lưu ảnh
                    File imageFile = new File(fileName);
                    //
                    // Ghi dữ liệu ảnh vào tệp
                    try (FileOutputStream fos = new FileOutputStream(imageFile)) {
                        fos.write(imageBytes);
                    }
                    //
                    System.out.println("Đã tải ảnh thành công và lưu vào: " +
                            imageFile.getAbsolutePath());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
