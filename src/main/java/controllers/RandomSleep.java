package controllers;

import java.util.Random;

public class RandomSleep {
    public class randomSleep {

    }

    public static void randomSleep() throws InterruptedException {
        Random rand = new Random();
        int minDelay = 10000; // Thời gian chờ tối thiểu (ms)
        int maxDelay = 30000; // Thời gian chờ tối đa (ms)

        int delay = rand.nextInt(maxDelay - minDelay + 1) + minDelay; // Tạo thời gian chờ ngẫu nhiên trong khoảng
                                                                      // [minDelay, maxDelay]
        Thread.sleep(delay);
    }

    public static void sleep(int timeDelay) throws InterruptedException {
        Thread.sleep(timeDelay);
    }
}
