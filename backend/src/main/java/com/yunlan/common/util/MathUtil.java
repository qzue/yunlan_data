package com.yunlan.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 全系统比率/金额计算唯一入口，保证口径一致：除数为 0 一律返回 0
 */
public final class MathUtil {

    private MathUtil() {
    }

    /** 比率，4 位小数（0.1234 = 12.34%） */
    public static BigDecimal rate(BigDecimal numerator, BigDecimal denominator) {
        if (numerator == null || denominator == null || denominator.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return numerator.divide(denominator, 4, RoundingMode.HALF_UP);
    }

    /** 均值金额，2 位小数 */
    public static BigDecimal avg(BigDecimal total, long count) {
        if (total == null || count == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    /** 环比/同比增长率：本期/上期 - 1，4 位小数 */
    public static BigDecimal growthRate(BigDecimal current, BigDecimal previous) {
        if (current == null || previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return current.divide(previous, 4, RoundingMode.HALF_UP).subtract(BigDecimal.ONE);
    }

    public static BigDecimal nvl(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
