package com.mzt.shortlink.util;

/**
 * Base62 编码工具：把自增数字 ID 转换为更短的字符串（0-9a-zA-Z）
 */
public class Base62Util {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length();

    private Base62Util() {
    }

    public static String encode(long num) {
        if (num <= 0) {
            throw new IllegalArgumentException("待编码数字必须大于 0");
        }
        StringBuilder sb = new StringBuilder();
        while (num > 0) {
            sb.append(ALPHABET.charAt((int) (num % BASE)));
            num /= BASE;
        }
        return sb.reverse().toString();
    }

    public static long decode(String code) {
        long num = 0;
        for (int i = 0; i < code.length(); i++) {
            int index = ALPHABET.indexOf(code.charAt(i));
            if (index < 0) {
                throw new IllegalArgumentException("非法的 Base62 字符串：" + code);
            }
            num = num * BASE + index;
        }
        return num;
    }
}
