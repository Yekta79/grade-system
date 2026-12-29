package com.jxust.grade.security;

import com.jxust.grade.common.BusinessException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * 密码加密工具：PBKDF2WithHmacSHA256 + 随机盐，数据库中不保存明文密码
 * 存储格式：pbkdf2$迭代次数$盐(Base64)$密文(Base64)
 */
public final class PasswordUtil {

    private static final int ITERATIONS = 10000;
    private static final int KEY_LENGTH = 256;

    private PasswordUtil() {
    }

    public static String encode(String raw, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(raw.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return "pbkdf2$" + ITERATIONS + "$" + saltBase64 + "$"
                    + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new BusinessException("密码加密失败");
        }
    }

    public static boolean matches(String raw, String stored) {
        if (stored == null || stored.isBlank()) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4) {
            return false;
        }
        String calc = encode(raw, parts[2]);
        return MessageDigest.isEqual(calc.getBytes(StandardCharsets.UTF_8),
                stored.getBytes(StandardCharsets.UTF_8));
    }
}
