package com.y.gui.common.utils;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class CompletableFutureTest {
    private ThreadPoolExecutor executor = new ThreadPoolExecutor(4, 10, 1000L, TimeUnit.MINUTES, new LinkedBlockingDeque<>(100), new ThreadPoolExecutor.CallerRunsPolicy());

    public void test() {
        CompletableFuture<String> futureStr = CompletableFuture.supplyAsync(() -> {
            String str = "123";
            try {
                TimeUnit.SECONDS.sleep(2L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return str;
        }, executor);

        CompletableFuture<Integer> futureInteger = CompletableFuture.supplyAsync(() -> {
            Integer itr = 200;
            try {
                TimeUnit.SECONDS.sleep(1L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return itr;
        });

        CompletableFuture<Void> allof = CompletableFuture.allOf(futureInteger.thenRun(() -> System.out.println("futureInteger执行完毕")), (futureStr).thenRun(() -> {
            System.out.println("futureStr执行完毕");
        })).thenRun(() -> System.out.println("allOf执行完毕"));
        allof.join();

        // 获取执行结果
        System.out.println(futureStr.join());

        // 取最快的消费类
        CompletableFuture.supplyAsync(() -> {
            String str = "s1";
            try {
                TimeUnit.SECONDS.sleep(2L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return str;
        }).acceptEither(CompletableFuture.supplyAsync(() -> {
            String str = "s2";
            try {
                TimeUnit.SECONDS.sleep(1L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return str;
        }), System.out::println);

        // 取最快的转换类
        String result = CompletableFuture.supplyAsync(() -> {
            try {
                TimeUnit.SECONDS.sleep(2L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return "convert1";
        }).applyToEither(CompletableFuture.supplyAsync(() -> {
            try {
                TimeUnit.SECONDS.sleep(1L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return "convert2";
        }), s -> s).join();
        System.out.println(result);

        // 异常补偿处理
        String exceptionResult = CompletableFuture.supplyAsync(() -> {
            try {
                TimeUnit.SECONDS.sleep(1L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (1 == 1)
                throw new RuntimeException("异常");
            String str = "正常";
            return str;
        }).exceptionally(e -> {
            System.out.println(e.getMessage());
            String str = "兜底";
            return str;
        }).join();
        System.out.println(exceptionResult);

        // 运行后执行类
        CompletableFuture.supplyAsync(() -> {
            try {
                TimeUnit.SECONDS.sleep(2L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            String str = "运行1";
            System.out.println(str);
            return str;
        }).runAfterBothAsync(CompletableFuture.supplyAsync(() -> {
            String str = "运行2";
            System.out.println(str);
            return str;
        }), () -> System.out.println("结束"));
    }

    public static void main(String[] args) {
        new CompletableFutureTest().test();
    }
}
