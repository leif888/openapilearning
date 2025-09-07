package com.leif.streamapi;

import java.util.*;
import java.util.stream.Collectors;

public class TerminalOperationsExample {
    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<String> names = Arrays.asList("张三", "李四", "王五", "赵六");

        // 1. forEach - 遍历
        numbers.stream().forEach(System.out::println);

        // 2. collect - 收集到集合
        List<Integer> evenNumbers = numbers.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
        System.out.println("偶数: " + evenNumbers);

        // 3. reduce - 归约
        Optional<Integer> sum = numbers.stream()
                .reduce((a, b) -> a + b);
        System.out.println("总和: " + sum.orElse(0));

        // 4. count - 计数
        long count = numbers.stream()
                .filter(n -> n > 5)
                .count();
        System.out.println("大于5的数字个数: " + count);

        // 5. anyMatch - 任意匹配
        boolean hasLongName = names.stream()
                .anyMatch(name -> name.length() > 2);
        System.out.println("是否有长名字: " + hasLongName);

        // 6. allMatch - 全部匹配
        boolean allStartWithZhang = names.stream()
                .allMatch(name -> name.startsWith("张"));
        System.out.println("是否都以张开头: " + allStartWithZhang);

        // 7. noneMatch - 都不匹配
        boolean noneStartWithWang = names.stream()
                .noneMatch(name -> name.startsWith("王"));
        System.out.println("是否都不以王开头: " + noneStartWithWang);

        // 8. findFirst - 查找第一个
        Optional<String> firstName = names.stream()
                .filter(name -> name.length() > 2)
                .findFirst();
        System.out.println("第一个长名字: " + firstName.orElse("未找到"));
    }
}

