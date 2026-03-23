package com.xsyz.modules.generator.utils;

import java.security.SecureRandom;
import java.util.UUID;

public class KeyUtils {

    /**
     * 生成密钥
     * @return
     */
    public static String generateSecretKey() {
        String replace = UUID.randomUUID().toString().replace("-", "");
        return replace;
    }

    /**
     * 生成accesskey
     * @return
     */
    public static String generateAccessKey() {

        String prefix = "AKIA";
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"; // 大写字母+数字
        StringBuilder sb = new StringBuilder(prefix);
        SecureRandom secureRandom = new SecureRandom();

        for (int i = 0; i < 16; i++) {
            int index = secureRandom.nextInt(chars.length());
            sb.append(chars.charAt(index));
        }

        return sb.toString();
    }


}
