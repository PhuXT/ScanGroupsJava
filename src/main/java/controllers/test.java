package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class test {
    public static void main(String[] args) throws IOException {

        String h3Content = "Qu\u1EA3n tr\u1ECB vi\u00EAn v\u00E0 ng\u01B0\u1EDDi ki\u1EC3m duy\u1EC7t (6)";
        System.out.println(h3Content.length());
        String countAdmin = h3Content.substring(h3Content.indexOf('(') + 1, h3Content.indexOf(')'));
        System.out.println(countAdmin);
    }
}
