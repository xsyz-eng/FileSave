package com.xsyz.modules.generator.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class HmacSha256Utils {
    
    private static final String ALGORITHM = "HmacSHA256";
    
    /**
     * 生成 HMAC-SHA256 签名
     * @param key 密钥
     * @param data 待签名的数据
     * @return 十六进制签名字符串
     */
    public static String calculate(String key, String data) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                key.getBytes(StandardCharsets.UTF_8), 
                ALGORITHM
            );
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(secretKeySpec);
            byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hmacBytes);
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256 计算失败", e);
        }
    }
}
