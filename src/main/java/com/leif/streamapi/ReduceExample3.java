package com.leif.streamapi;

import java.util.*;

public class ReduceExample3 {
    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // 在并行流中计算总和
        Integer sum = numbers.parallelStream()
                .reduce(0,                           // 初始值
                        (acc, item) -> acc + item,    // 累加器：如何将元素累加到累加器
                        (acc1, acc2) -> acc1 + acc2); // 合并器：如何合并两个累加器的结果

        System.out.println("并行计算总和: " + sum); // 输出: 55

        // 字符串连接的例子
        List<String> words = Arrays.asList("A", "B", "C", "D", "E");
        String result = words.parallelStream()
                .reduce("",
                        (acc, item) -> acc + item,
                        (acc1, acc2) -> acc1 + acc2);

        System.out.println("并行连接结果: " + result); // 输出: ABCDE (顺序可能不同)
    }
}
