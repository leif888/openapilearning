package com.leif.streamapi;

import java.util.*;
import java.util.stream.Collectors;

public class IntermediateOperationsExample {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("张三", "李四", "王五", "张三丰", "李小龙", "王大锤");

        // 1. filter - 过滤
        List<String> longNames = names.stream()
                .filter(name -> name.length() > 2)
                .collect(Collectors.toList());
        System.out.println("长名字: " + longNames);

        // 2. map - 映射
        List<Integer> nameLengths = names.stream()
                .map(String::length)
                .collect(Collectors.toList());
        System.out.println("名字长度: " + nameLengths);

        // 3. sorted - 排序
        List<String> sortedNames = names.stream()
                .sorted()
                .collect(Collectors.toList());
        System.out.println("排序后: " + sortedNames);

        // 4. distinct - 去重
        List<String> uniqueNames = names.stream()
                .distinct()
                .collect(Collectors.toList());
        System.out.println("去重后: " + uniqueNames);

        // 5. limit - 限制数量
        List<String> firstThree = names.stream()
                .limit(3)
                .collect(Collectors.toList());
        System.out.println("前三个: " + firstThree);

        // 6. skip - 跳过元素
        List<String> skipTwo = names.stream()
                .skip(2)
                .collect(Collectors.toList());
        System.out.println("跳过前两个: " + skipTwo);

        // 链式操作示例
        List<String> result = names.stream()
                .filter(name -> name.startsWith("张"))
                .map(String::toUpperCase)
                .sorted()
                .limit(2)
                .collect(Collectors.toList());
        System.out.println("链式操作结果: " + result);
    }
}

