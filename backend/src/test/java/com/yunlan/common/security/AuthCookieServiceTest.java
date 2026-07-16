package com.yunlan.common.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthCookieServiceTest {

    @Test
    void writesHardenedHttpOnlyCookie() {
        AuthCookieService service = new AuthCookieService(true, 2);
        MockHttpServletResponse response = new MockHttpServletResponse();

        service.write(response, "signed-token");

        String cookie = response.getHeader("Set-Cookie");
        assertTrue(cookie.contains("YUNLAN_SESSION=signed-token"));
        assertTrue(cookie.contains("HttpOnly"));
        assertTrue(cookie.contains("Secure"));
        assertTrue(cookie.contains("SameSite=Lax"));
        assertEquals("no-store", response.getHeader("Cache-Control"));
    }

    @Test
    void readsSessionCookie() {
        AuthCookieService service = new AuthCookieService(false, 2);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new jakarta.servlet.http.Cookie(AuthCookieService.COOKIE_NAME, "token"));

        assertEquals("token", service.read(request));
    }
}
