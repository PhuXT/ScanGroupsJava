package controllers;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Request {

	public static String getUID(String link) throws InterruptedException {
		CloseableHttpClient httpClient = HttpClients.createDefault();

		// Tạo yêu cầu POST
		HttpPost httpPost = new HttpPost("https://id.traodoisub.com/api.php");

		// Thêm các tham số vào yêu cầu POST
		List<NameValuePair> params = new ArrayList();
		params.add(new BasicNameValuePair("link", link));

		try {
			// Thiết lập tham số yêu cầu POST
			httpPost.setEntity(new UrlEncodedFormEntity(params));

			RandomSleep.sleep(1000);
			// Gửi yêu cầu POST và nhận phản hồi
			HttpResponse response = httpClient.execute(httpPost);
			System.out.println(response);

			// Lấy phản hồi từ server
			HttpEntity entity = response.getEntity();
			String responseString = EntityUtils.toString(entity);
			int start = responseString.indexOf("id:") + 22;
			int end = responseString.indexOf("\",\"code");
			String idValue = responseString.substring(start, end);
			httpClient.close();
			return idValue;

		} catch (IOException e) {
			e.printStackTrace();
		}
		return "";
	}

}
