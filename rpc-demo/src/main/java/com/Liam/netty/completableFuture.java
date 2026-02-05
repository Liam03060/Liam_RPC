package com.Liam.netty;

import javax.print.DocFlavor;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author: Liam
 * @date: 2026-02-05 13:34
 * @desc:
 */
public class completableFuture {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        //获取子线程中的返回过程中的结果 并可以再主线程中阻塞等待其完成
        CompletableFuture<Integer> completableFuture = new CompletableFuture<>();
        new Thread(()->{
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            int i = 8;

            completableFuture.complete(i);
        }).start();

        Integer integer = completableFuture.get();
        System.out.println(integer);
    }
}
