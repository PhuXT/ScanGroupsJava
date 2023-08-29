package controllers;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class test {
    public static void main(String[] args) {
        String input = "Tamil comedy memes \u1F602\u1F602\u1F602";
        try {
            String encoded = URLEncoder.encode(input, "UTF-8");
            System.out.println("Encoded: " + encoded);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }
}
