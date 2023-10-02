package controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.json.JSONArray;
import org.json.JSONObject;

public class test {
    public static void main(String[] args) {
        System.out.println("Xin chào");
    }

    static class MyRunnable implements Runnable {
        private List<Integer> resultList;

        public MyRunnable(List<Integer> resultList) {
            this.resultList = resultList;
        }

        @Override
        public void run() {
            // Tạo giá trị ngẫu nhiên và thêm vào ArrayList
            int randomValue = new Random().nextInt(100);
            resultList.add(randomValue);
        }
    }
}
