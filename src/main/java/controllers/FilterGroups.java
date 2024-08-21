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
            List<String> lines = Files.readAllLines(Paths.get("./InforGroups.txt"),
                    StandardCharsets.UTF_8);

            // Hiển thị dữ liệu đọc đượcư
            int i = 0;
            for (String line : lines) {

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

                if (line.contains("Admins: 0")) {
                    try {
                        int members = Integer.parseInt(infosGr[infosGr.length -
                                2].split("\\:")[1].trim());
                        int adminCount = Integer.parseInt(infosGr[infosGr.length -
                                1].split("\\:")[1].trim());
                        String name = infosGr[1];
                        if (isVietnamese(name) && adminCount == 0 && members > 200000
                                &&
                                members < 1000000000) {
                            data.add(line.split("\\|")[0]);

                            // data.add(line + " GRVIET");
                            // data.add(line);

                            continue;
                        } else if (isThaiLanguage(name) && adminCount == 0 && members > 9999) {
                            data.add(line.split("\\|")[0]);
                            // data.add(line);

                        } else if (adminCount == 0 && members >= 500000) {
                            data.add(line.split("\\|")[0]);
                            // data.add(line);

                        }
                    } catch (Exception e) {
                        continue;
                    }

                }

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

    public static boolean isThaiLanguage(String paragraphs) {
        Pattern thaiPattern = Pattern.compile("[\\u0E00-\\u0E7F]+");
        if (thaiPattern.matcher(paragraphs).find()) {
            return true;
        }
        return false;
    }
}
