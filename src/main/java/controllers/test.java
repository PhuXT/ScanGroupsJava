package controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class test {
    public static void main(String[] args) {
        int numThreads = 5; // Số lượng luồng bạn muốn chạy

        List<Integer> resultList = new ArrayList<>(); // ArrayList để tổng hợp kết quả

        // Tạo và khởi chạy các luồng
        Thread[] threads = new Thread[numThreads];
        for (int i = 0; i < numThreads; i++) {
            Thread thread = new Thread(new MyRunnable(resultList));
            thread.start();
            threads[i] = thread;
        }

        // Đợi cho tất cả các luồng kết thúc
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // In ra màn hình ArrayList sau khi các luồng đã kết thúc
        System.out.println("Result ArrayList: " + resultList);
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
