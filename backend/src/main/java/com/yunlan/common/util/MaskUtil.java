package com.yunlan.common.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 敏感数据脱敏工具（后端统一脱敏，前端不做安全脱敏）
 */
public final class MaskUtil {

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("(?<!\\d)(\\d{3})\\d{4}(\\d{4})(?!\\d)");
    private static final Pattern ID_CARD_PATTERN =
            Pattern.compile("(?<!\\d)(\\d{6})\\d{8}(\\d{3}[0-9Xx])(?![0-9Xx])");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "(?i)(?<![A-Z0-9._%+-])([A-Z0-9._%+-]+)@([A-Z0-9.-]+\\.[A-Z]{2,})(?![A-Z0-9._%+-])");
    private static final Pattern SECRET_VALUE_PATTERN = Pattern.compile(
            "(?i)((?:password|passwd|pwd|token|secret|api[_-]?key|access[_-]?key)[\\\"']?\\s*[=:：]\\s*[\\\"']?)([^,\\\"'\\s)}]+)");
    private static final Pattern WECHAT_VALUE_PATTERN = Pattern.compile(
            "(?i)((?:wechat|weixin|微信号)[\\\"']?\\s*[=:：]\\s*[\\\"']?)([^,\\\"'\\s)}]+)");
    private static final Pattern NAME_VALUE_PATTERN = Pattern.compile(
            "(?i)((?:customerName|leadName|realName|客户姓名|姓名)[\\\"']?\\s*[=:：]\\s*[\\\"']?)([^,\\\"'\\s)}]+)");

    private MaskUtil() {
    }

    /** 13812345678 -> 138****5678 */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return email;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return email;
        }
        return email.substring(0, 1) + "***" + email.substring(at);
    }

    /** 对可能进入接口响应、日志或错误表的自由文本做统一兜底脱敏。 */
    public static String maskSensitive(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String masked = ID_CARD_PATTERN.matcher(text).replaceAll("$1********$2");
        masked = PHONE_PATTERN.matcher(masked).replaceAll("$1****$2");
        masked = replaceEmails(masked);
        masked = SECRET_VALUE_PATTERN.matcher(masked).replaceAll("$1***");
        masked = replaceLabeledValues(masked, WECHAT_VALUE_PATTERN);
        return replaceLabeledValues(masked, NAME_VALUE_PATTERN);
    }

    private static String replaceEmails(String text) {
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String local = matcher.group(1);
            String replacement = local.substring(0, 1) + "***@" + matcher.group(2);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String replaceLabeledValues(String text, Pattern pattern) {
        Matcher matcher = pattern.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String value = matcher.group(2);
            String maskedValue = value.length() <= 2 ? "***"
                    : value.substring(0, 1) + "***" + value.substring(value.length() - 1);
            matcher.appendReplacement(result,
                    Matcher.quoteReplacement(matcher.group(1) + maskedValue));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
