package com.example.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 口令工具：PBKDF2WithHmacSHA1 加盐哈希，JDK 8 自带实现，不存明文。
 */
public class PasswordUtil {

    private static final int ITERATIONS = 20000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;

    private PasswordUtil() {
    }

    /** 生成 16 字节随机盐（Base64） */
    public static String randomSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /** 用给定盐计算哈希（Base64） */
    public static String hash(String password, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("口令哈希失败", e);
        }
    }

    /** 恒定时间比较，避免时序侧信道 */
    public static boolean matches(String password, String saltBase64, String expectedHash) {
        if (password == null || saltBase64 == null || expectedHash == null) {
            return false;
        }
        byte[] actual = hash(password, saltBase64).getBytes();
        return MessageDigest.isEqual(actual, expectedHash.getBytes());
    }
}
