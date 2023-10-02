package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import com.google.common.base.Utf8;

public class concatUID {
    public static void main(String[] args) throws IOException {
        PrintWriter witer = new PrintWriter(
                new FileWriter("C:\\Users\\Phamp\\eclipse-workspace\\Swing\\DataUID.txt", true));
        ArrayList<String> arrUID = new ArrayList<>();
        for (int i = 1; i <= 152; i++) {
            String linkFileUID = "D:\\TEMPPPPPPPPPPPPPPPPPPPPP\\nameFile.txt";

            linkFileUID = linkFileUID.replace("nameFile", i + "");
            System.out.println(linkFileUID);
            BufferedReader reader = new BufferedReader(new FileReader(linkFileUID));
            String line;
            while ((line = reader.readLine()) != null) {
                arrUID.add(line);
            }
            reader.close();

        }
        System.out.println(arrUID.size());
        Set<String> setUID = new HashSet<>(arrUID);

        System.out.println(setUID.size());
        witer.println();

        for (String uid : setUID) {
            witer.println(uid);
        }
        witer.close();

    }
}
