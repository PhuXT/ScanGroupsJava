package controllers;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class DownloadFaceUnlock282 {

    public static void main(String[] args) {
        String imageUrl = "URL_CUA_ANH"; // Thay thế URL_CUA_ANH bằng URL thực tế của ảnh bạn muốn tải về.

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            for (int i = 0; i <= 20000; i++) {
                // HttpGet httpGet = new HttpGet(
                // "https://this-person-does-not-exist.com/new?time=1699073374041&gender=male&age=26-35&etnic=black");
                HttpGet httpGet = new HttpGet("https://thispersondoesnotexist.com/");
                HttpResponse response = httpClient.execute(httpGet);
                HttpEntity entity = response.getEntity();
                // Phần này thêm vào cho web khác
                // String htmlContent = EntityUtils.toString(response.getEntity(), "UTF-8");
                // JSONObject json = new JSONObject(htmlContent);
                // String url = json.getString("src");
                // String fullURL = "https://this-person-does-not-exist.com";
                // fullURL = fullURL.replace("TEPP", url);
                // httpGet = new HttpGet(fullURL);
                // response = httpClient.execute(httpGet);
                // entity = response.getEntity();
                // Phần này thêm vào cho web khác

                if (entity != null) {
                    // Lấy dữ liệu của ảnh từ response
                    byte[] imageBytes = EntityUtils.toByteArray(entity);

                    // Tạo tên tệp duy nhất dựa trên thời gian và UUID
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
                    String timestamp = sdf.format(new Date());
                    String randomId = UUID.randomUUID().toString();
                    String fileName = "D:\\TEMPPPPPPPPPPPPPPPPPPPPP\\Anh2\\image_" + timestamp + "_" + randomId
                            + ".jpg";

                    // Định đường dẫn lưu ảnh
                    File imageFile = new File(fileName);

                    // Ghi dữ liệu ảnh vào tệp
                    try (FileOutputStream fos = new FileOutputStream(imageFile)) {
                        fos.write(imageBytes);
                    }

                    System.out.println("Đã tải ảnh thành công và lưu vào: " + imageFile.getAbsolutePath());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
