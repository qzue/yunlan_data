package com.yunlan.common.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.InetAddress;

/**
 * 统一解析客户端 IP。只有部署明确声明入口代理可信时，才读取代理覆盖后的
 * X-Forwarded-For；本地直连默认忽略该请求头，避免客户端伪造审计与限流来源。
 */
@Component
public class ClientIpResolver {

    private final boolean trustForwardedHeaders;

    public ClientIpResolver(
            @Value("${yunlan.security.trust-forwarded-headers:false}") boolean trustForwardedHeaders) {
        this.trustForwardedHeaders = trustForwardedHeaders;
    }

    public String resolve(HttpServletRequest request) {
        String remoteAddress = request.getRemoteAddr();
        if (!trustForwardedHeaders) {
            return remoteAddress;
        }
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor == null || forwardedFor.isBlank()) {
            return remoteAddress;
        }
        String candidate = forwardedFor.split(",", 2)[0].trim();
        if (candidate.length() < 2 || candidate.length() > 45
                || !candidate.matches("[0-9A-Fa-f:.]+")) {
            return remoteAddress;
        }
        try {
            return InetAddress.getByName(candidate).getHostAddress();
        } catch (Exception ignored) {
            return remoteAddress;
        }
    }
}
