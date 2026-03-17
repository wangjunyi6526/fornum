package com.bite.forum.utils;

import java.util.UUID;

public class UUIDUtil {
    /**
     * 生成一个UUID(36位)
     * @return
     */
    public static String UUID_36() {
        return UUID.randomUUID().toString();
    }

    /**
     * 生成一个32位的UUID
     * @return
     */
    public static String UUID_32() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
