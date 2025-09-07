package com.leif.streamapi;

import java.util.*;
import java.util.stream.Collectors;

public class CollectorsExample {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("张三", "李四", "王五", "张三丰", "李小龙");
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6);

        // 1. toList, toSet
        List<String> nameList = names.stream().collect(Collectors.toList());
        Set<String> nameSet = names.stream().collect(Collectors.toSet());

        // 2. toMap
        Map<String, Integer> nameLengthMap = names.stream()
                .collect(Collectors.toMap(
                        name -> name,           // key
                        name -> name.length()   // value
                ));

        // 3. groupingBy - 分组
        Map<Integer, List<String>> groupedByLength = names.stream()
                .collect(Collectors.groupingBy(String::length));
        System.out.println("按长度分组: " + groupedByLength);

        // 4. partitioningBy - 分区
        Map<Boolean, List<String>> partitioned = names.stream()
                .collect(Collectors.partitioningBy(name -> name.length() > 2));
        System.out.println("按长度分区: " + partitioned);

        // 5. joining - 连接
        String joined = names.stream()
                .collect(Collectors.joining(", ", "[", "]"));
        System.out.println("连接结果: " + joined);

        // 6. summarizing - 统计
        IntSummaryStatistics stats = numbers.stream()
                .collect(Collectors.summarizingInt(Integer::intValue));
        System.out.println("统计信息: " + stats);
    }
}

