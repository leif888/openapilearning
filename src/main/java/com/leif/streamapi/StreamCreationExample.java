package com.leif.streamapi;

import java.util.*;
import java.util.stream.Stream;
import java.util.stream.IntStream;

public class StreamCreationExample {
    public static void main(String[] args) {
        // 1. 从集合创建Stream
        List<String> list = Arrays.asList("a", "b", "c");
        Stream<String> stream1 = list.stream();

        // 2. 从数组创建Stream
        String[] arr = {"a", "b", "c"};
        Stream<String> stream2 = Arrays.stream(arr);

        // 3. 直接创建Stream
        Stream<String> stream3 = Stream.of("a", "b", "c");

        // 4. 创建空Stream
        Stream<String> emptyStream = Stream.empty();

        // 5. 创建无限Stream
        Stream<Integer> infiniteStream = Stream.iterate(0, n -> n + 2);
        infiniteStream.limit(10).forEach(System.out::println); // 输出前10个偶数

        // 6. 创建基本类型Stream
        IntStream intStream = IntStream.range(1, 5); // 1, 2, 3, 4
        intStream.forEach(System.out::println);
    }
}

