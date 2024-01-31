package controllers;

import java.util.regex.*;

public class tempp {
    public static void main(String[] args) {
        String chuoi = "\"facepile_admin_profiles\":{\"count\":12.3,\"edges\":[]},\"facepile_moderator_profiles\":";

        String patternString = "\\b\\d+(\\.\\d+)?\\b";
        Pattern pattern = Pattern.compile(patternString);
        Matcher matcher = pattern.matcher(chuoi);

        // Lặp qua tất cả các kết quả tìm kiếm và in ra màn hình
        while (matcher.find()) {
            String soStr = matcher.group();
            soStr = soStr.replace(",", "");
            soStr = soStr.replace(".", "");

            // Chuyển đổi số từ dạng chuỗi sang dạng số thực và in ra màn hình
            try {
                int soThuc = Integer.parseInt(soStr);
                System.out.println("Số từ chuỗi: " + soThuc);
            } catch (NumberFormatException e) {
                System.out.println("Không thể chuyển đổi số từ chuỗi thành dạng số.");
            }
        }
    }
}
