package com.yunlan.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MaskUtilTest {

    @Test
    void masksAllSupportedSensitiveValuesInFreeText() {
        String source = "手机号=12812345678, email=alice@example.com, "
                + "身份证=44010219900101123X, 微信号=wx_alice88, "
                + "客户姓名=张三, password=OpenSecret1, token=jwt-value";

        String masked = MaskUtil.maskSensitive(source);

        assertEquals("手机号=128****5678, email=a***@example.com, "
                + "身份证=440102********123X, 微信号=w***8, "
                + "客户姓名=***, password=***, token=***", masked);
        assertFalse(masked.contains("OpenSecret1"));
        assertFalse(masked.contains("jwt-value"));
    }

    @Test
    void masksQuotedJsonSecrets() {
        assertEquals("{\"password\":\"***\",\"api_key\":\"***\"}",
                MaskUtil.maskSensitive("{\"password\":\"secret123\",\"api_key\":\"key123\"}"));
    }

    @Test
    void masksIndividualPhoneAndEmailFields() {
        assertEquals("138****5678", MaskUtil.maskPhone("13812345678"));
        assertEquals("a***@example.com", MaskUtil.maskEmail("alice@example.com"));
    }
}
