package com.leif.streamapi;

import java.util.*;
import java.util.stream.Stream;

public class ParallelStreamExample {
    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // 顺序流
        long startTime = System.currentTimeMillis();
        int sum =numbers.stream()
                .reduce(0, Integer::sum);
        long sequentialTime = System.currentTimeMillis() - startTime;
        System.out.println("总和: " + sum);

        // 并行流
        startTime = System.currentTimeMillis();
        sum = numbers.parallelStream()
                .reduce(0, Integer::sum);
        long parallelTime = System.currentTimeMillis() - startTime;
        System.out.println("总和: " + sum);

        System.out.println("顺序流耗时: " + sequentialTime + "ms");
        System.out.println("并行流耗时: " + parallelTime + "ms");

        // 创建并行流
        List<String> names = Arrays.asList("张三", "李四", "王五", "赵六");
        names.parallelStream()
                .forEach(name -> System.out.println(
                        Thread.currentThread().getName() + ": " + name));
    }
}

