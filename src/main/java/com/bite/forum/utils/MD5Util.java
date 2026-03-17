package com.bite.forum.utils;


import org.apache.commons.codec.digest.DigestUtils;

/**
 * @Author 光学补偿
 * MD5加密的工具类
 */
public class MD5Util {
    /**
     * 对字符串进行MD5加密
     * @param str
     * @return
     */
    public static String md5(String str) {
        return DigestUtils.md5Hex(str);
    }

    /**
     * 对用户密码进行加密
     * @param str
     * @param salt
     * @return
     */
    public static String md5Salt(String str, String salt) {
        return md5(md5(str) + salt);
    }
}
