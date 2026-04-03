package com.example.web.tools;

import java.util.UUID;

/**
 * UUID工具类（生成分布式锁的requestId）
 */
public class Uuid {
    public static String generate() {
        // 去除UUID中的横线，缩短长度
        return UUID.randomUUID().toString().replaceAll("-", "");
    }
}