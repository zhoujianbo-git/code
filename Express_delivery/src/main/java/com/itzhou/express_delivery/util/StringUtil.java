package com.itzhou.express_delivery.util;

import org.springframework.util.StringUtils;

import java.util.Random;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 字符串工具类
 */
public class StringUtil {
    
    private static final String NUMBERS = "0123456789";
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALPHANUMERIC = NUMBERS + LETTERS;
    
    private static final Random RANDOM = new Random();
    
    /**
     * 判断字符串是否为空或空白
     */
    public static boolean isBlank(String str) {
        return !StringUtils.hasText(str);
    }
    
    /**
     * 判断字符串是否不为空且不为空白
     */
    public static boolean isNotBlank(String str) {
        return StringUtils.hasText(str);
    }
    
    /**
     * 生成随机字符串
     */
    public static String randomString(int length) {
        return randomString(length, ALPHANUMERIC);
    }
    
    /**
     * 生成随机数字字符串
     */
    public static String randomNumeric(int length) {
        return randomString(length, NUMBERS);
    }
    
    /**
     * 生成随机字母字符串
     */
    public static String randomAlphabetic(int length) {
        return randomString(length, LETTERS);
    }
    
    /**
     * 从指定字符集生成随机字符串
     */
    public static String randomString(int length, String chars) {
        if (length <= 0 || isBlank(chars)) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 生成UUID（去掉横线）
     */
    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 生成订单号
     */
    public static String generateOrderNo() {
        return System.currentTimeMillis() + randomNumeric(6);
    }
    
    /**
     * 生成支付单号
     */
    public static String generatePaymentNo() {
        return "PAY" + System.currentTimeMillis() + randomNumeric(4);
    }
    
    /**
     * 隐藏手机号中间4位
     */
    public static String hidePhone(String phone) {
        if (isBlank(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
    
    /**
     * 隐藏身份证号中间部分
     */
    public static String hideIdCard(String idCard) {
        if (isBlank(idCard) || idCard.length() < 8) {
            return idCard;
        }
        return idCard.substring(0, 4) + "**********" + idCard.substring(idCard.length() - 4);
    }
    
    /**
     * 隐藏姓名（保留第一个字符）
     */
    public static String hideName(String name) {
        if (isBlank(name)) {
            return name;
        }
        if (name.length() == 1) {
            return name;
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }
    
    /**
     * 驼峰转下划线
     */
    public static String camelToUnderscore(String camelCase) {
        if (isBlank(camelCase)) {
            return camelCase;
        }
        return camelCase.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
    
    /**
     * 下划线转驼峰
     */
    public static String underscoreToCamel(String underscore) {
        if (isBlank(underscore)) {
            return underscore;
        }
        
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = false;
        
        for (char c : underscore.toCharArray()) {
            if (c == '_') {
                capitalizeNext = true;
            } else {
                if (capitalizeNext) {
                    result.append(Character.toUpperCase(c));
                    capitalizeNext = false;
                } else {
                    result.append(Character.toLowerCase(c));
                }
            }
        }
        
        return result.toString();
    }
    
    /**
     * 验证邮箱格式
     */
    public static boolean isValidEmail(String email) {
        if (isBlank(email)) {
            return false;
        }
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return Pattern.matches(emailRegex, email);
    }
    
    /**
     * 截取字符串，超出部分用省略号表示
     */
    public static String truncate(String str, int maxLength) {
        if (isBlank(str) || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * 首字母大写
     */
    public static String capitalize(String str) {
        if (isBlank(str)) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
    
    /**
     * 首字母小写
     */
    public static String uncapitalize(String str) {
        if (isBlank(str)) {
            return str;
        }
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }
}