package controllers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.nio.file.Files;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class FilterGroups {
    public static void main(String[] args) throws IOException {

        // Set<String> data = new HashSet<>();
        ArrayList<String> data = new ArrayList<>();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream("./NameGroups.txt",
                        true),
                "UTF-8"));

        try {
            // Đọc dữ liệu từ file với mã hóa UTF-8
            // InforGroups3OnlyAdmin
            // InforGroups
            // InforGroupsTongHopAll
            // InforGroups2
            // DataUID
            // InforGroupsAll
            // InforGroupsUSAll
            // InforGroupsProFile7000All
            // /InforGroupsViet
            // InforGroupsViet2
            List<String> lines = Files.readAllLines(Paths.get("./InforGroups.txt"),
                    StandardCharsets.UTF_8);

            // Hiển thị dữ liệu đọc đượcư
            int i = 0;
            for (String line : lines) {

                // ----------Loc 0 Admin Tu Only Admin------------------------------------

                // if (line.contains("Admins: 0")) {
                // data.add(line.split("\\|")[0]);
                // System.out.println(data.size());

                // }

                // -------- End Loc 0 Admin Tu Only Admin-------------------------------------

                i++;
                String[] infosGr = line.split("\\|");
                int membersLocName = 0;

                // System.out.println(i);
                String nameGroups = "";
                if (infosGr.length == 4) {
                    try {
                        nameGroups = infosGr[1];
                        if (nameGroups.contains(":")) {
                            nameGroups = nameGroups.split(":")[1];
                        }
                        membersLocName = Integer.parseInt(infosGr[2].split("\\:")[1].trim());

                    } catch (Exception e) {
                        continue;
                    }
                }
                if (infosGr.length == 3) {
                    try {
                        nameGroups = "";

                        membersLocName = Integer.parseInt(infosGr[1].split("\\:")[1].trim());

                    } catch (Exception e) {
                        continue;
                    }
                }

                // Loc Name
                // if (membersLocName > 5000) {
                // String name = infosGr[1];
                // if (hasVietnameseCharacter(name)) {
                // data.add(nameGroups.trim());

                // }
                // }
                // End Loc Name

                // ------------------------LOC UID NO ADMIN

                if (line.contains("Admins: 0")) {
                    try {
                        int members = Integer.parseInt(infosGr[infosGr.length -
                                2].split("\\:")[1].trim());
                        int adminCount = Integer.parseInt(infosGr[infosGr.length -
                                1].split("\\:")[1].trim());
                        String name = infosGr[1];
                        if (isVietnamese(name) && adminCount == 0 && members > 10000
                                &&
                                members < 1000000000) {
                            data.add(line.split("\\|")[0]);
                            // data.add(line + " GRVIET");
                            // data.add(line);

                            continue;
                        } else if (adminCount == 0 && members >= 10000) {
                            data.add(line.split("\\|")[0]);
                            // data.add(line);

                        }
                    } catch (Exception e) {
                        continue;
                    }

                }
                // End Loc Groups no admins----

                // Loc UID Good trong All-------------------------

                // try {
                // int adminCount = Integer.parseInt(infosGr[infosGr.length -
                // 1].split("\\:")[1].trim());
                // String name = infosGr[1];
                // if (membersLocName >= 10000 && membersLocName <= 50000000 && adminCount != 0)
                // {
                // data.add(line.split("\\|")[0]);
                // // data.add(line);
                // if (data.size() >= 50) {
                // writer = new PrintWriter(new OutputStreamWriter(
                // new FileOutputStream("./NameGroups.txt",
                // true),
                // "UTF-8"));
                // for (String dat : data) {
                // writer.println(dat);
                // }
                // writer.close();
                // data.clear();

                // }

                // }
                // } catch (Exception e) {
                // continue;
                // } finally {
                // writer.close();
                // }
                // ----------------------- End loc good -----------------

                // --------------------End loc UID trong ALL-----------------------------------

                // Loc NoAdmin khong co Thong tin chi tiet----------------------
                // if (line.contains("Admins: 0")) {
                // String uid = line.split("\\|")[0];
                // data.add(uid);

                // }
                // END Loc NoAdmin khong co Thong tin chi tiet---------------------

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        Set<String> setData = new HashSet<>(data);

        System.out.println(setData.size());
        for (String dat : setData) {
            writer.println(dat);

        }
        writer.close();
    }

    private static boolean hasVietnameseCharacter(String input) {
        // Biểu thức chính quy kiểm tra xem chuỗi có chứa ký tự tiếng Việt không
        // String regex =
        // ".*[\\p{InLatin-1Supplement}\\p{InLatinExtended-A}&&[^0-9]].*";
        // Pattern pattern = Pattern.compile(regex);
        // Matcher matcher = pattern.matcher(input);

        // return matcher.matches();
        Pattern pattern = Pattern.compile("\"[ăâêôơưđĩũỹắằẳẵặấầẩẫậếềểễệốồổỗộớờởỡợứừửữự]\"");
        return pattern.matcher(input).find();

    }

    private static final Pattern VIETNAMESE_CHARACTERS = Pattern.compile(
            "[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ" +
                    "ÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]");

    // Các ký tự đặc trưng của tiếng Tây Ban Nha
    private static final Pattern SPANISH_CHARACTERS = Pattern.compile(
            "[áéíóúüñÁÉÍÓÚÜÑ]");

    // Phương thức kiểm tra chuỗi có phải là tiếng Việt hay không
    public static boolean isVietnamese(String text) {
        return VIETNAMESE_CHARACTERS.matcher(text).find() && !SPANISH_CHARACTERS.matcher(text).find();
    }
}
