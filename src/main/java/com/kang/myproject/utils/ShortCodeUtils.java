package com.kang.myproject.utils;

import java.util.Random;

public class ShortCodeUtils {
    // 1. 定义你说的字符集：0-9 + 大小写字母
    private static final String CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    // 2. 短码长度：行业标准 6 位
    private static final int LENGTH = 6;
    private static final Random RANDOM = new Random();

    // 核心方法：生成随机短码
    public static String generateShortCode() {
        // 引导：这里写逻辑，循环 6 次，随机取字符
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            // TODO: 你自己写：从 CHARS 中随机取一个字符，拼接到 sb
            int index = RANDOM.nextInt(CHARS.length());
            char c = CHARS.charAt(index);
            sb.append(c);
        }
        return sb.toString();
    }
}
