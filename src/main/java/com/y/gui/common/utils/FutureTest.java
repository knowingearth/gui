package com.y.gui.common.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class FutureTest {
    private ThreadPoolExecutor executor = new ThreadPoolExecutor(4, 10, 1000L, TimeUnit.MINUTES, new LinkedBlockingDeque<>(100), new ThreadPoolExecutor.CallerRunsPolicy());
    public void test() {
        List<Future<String>> list = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            int finalI = i;
            list.add(executor.submit(() -> domain(finalI)));
        }

        for (Future<String> future : list) {
            try {
                System.out.println(future.get());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } catch (ExecutionException e) {
                throw new RuntimeException(e);
            }
        }
        executor.shutdown();
    }

    public String domain(Integer i) {
        System.out.println(i);
        return "任务已执行，ThreadName:" + Thread.currentThread().getName() + ", i:" + i;
    }

    public static void main(String[] args) throws Exception {
        new FutureTest().test();
        Thread.sleep(10000);
        System.out.println("下一批次");
        new FutureTest().test();
    }
}
