package com.yunlan.common.security;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClientIpResolverTest {

    @Test
    void ignoresForwardedHeaderUnlessProxyTrustIsEnabled() {
        HttpServletRequest request = request("172.18.0.4", "203.0.113.8");

        assertEquals("172.18.0.4", new ClientIpResolver(false).resolve(request));
    }

    @Test
    void usesFirstValidAddressFromTrustedProxy() {
        HttpServletRequest request = request("172.18.0.4", "203.0.113.8, 172.18.0.2");

        assertEquals("203.0.113.8", new ClientIpResolver(true).resolve(request));
    }

    @Test
    void rejectsMalformedForwardedAddress() {
        HttpServletRequest request = request("172.18.0.4", "attacker.example");

        assertEquals("172.18.0.4", new ClientIpResolver(true).resolve(request));
    }

    private HttpServletRequest request(String remoteAddress, String forwardedFor) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn(remoteAddress);
        when(request.getHeader("X-Forwarded-For")).thenReturn(forwardedFor);
        return request;
    }
}
