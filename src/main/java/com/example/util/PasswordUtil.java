package com.example.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * 口令加盐哈希：PBKDF2WithHmacSHA1（JDK 8 自带实现）+ 16 字节随机盐，
 * 数据库中只存 salt 与 hash，不存明文口令。
 */
public final class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final int ITERATIONS = 20000;
    private static final int KEY_LENGTH = 256;

    private PasswordUtil() {
    }

    public static String hash(String password, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] encoded = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(encoded);
        } catch (Exception e) {
            throw new IllegalStateException("口令哈希计算失败", e);
        }
    }

    /** 恒定时间比较，避免时序侧信道 */
    public static boolean verify(String password, String saltBase64, String expectedHash) {
        if (password == null || saltBase64 == null || expectedHash == null) {
            return false;
        }
        byte[] actual = hash(password, saltBase64).getBytes();
        return MessageDigest.isEqual(actual, expectedHash.getBytes());
    }
}
