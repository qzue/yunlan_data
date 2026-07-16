package com.yunlan.common.security;

import com.yunlan.system.service.LoginUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final LoginUserService loginUserService;
    private final TokenRevocationService tokenRevocationService;
    private final AuthCookieService authCookieService;

    public JwtAuthFilter(JwtUtil jwtUtil, LoginUserService loginUserService,
                         TokenRevocationService tokenRevocationService,
                         AuthCookieService authCookieService) {
        this.jwtUtil = jwtUtil;
        this.loginUserService = loginUserService;
        this.tokenRevocationService = tokenRevocationService;
        this.authCookieService = authCookieService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        String cookieToken = authCookieService.read(request);
        if (StringUtils.hasText(header) || StringUtils.hasText(cookieToken)) {
            // 兼容 "Bearer xxx" 与裸 token（Art Design Pro 模板默认不带 Bearer 前缀）
            String token = StringUtils.hasText(cookieToken) ? cookieToken
                    : (header.startsWith("Bearer ") ? header.substring(7) : header);
            JwtUtil.ParsedToken parsed = jwtUtil.parseToken(token);
            if (parsed != null && !tokenRevocationService.isRevoked(parsed.tokenId())
                    && SecurityContextHolder.getContext().getAuthentication() == null) {
                LoginUser user = loginUserService.loadByUserId(parsed.userId());
                if (user != null && parsed.tokenVersion() == (user.getTokenVersion() == null
                        ? 0 : user.getTokenVersion())) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            user, null,
                            user.getRoles().stream()
                                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                                    .collect(Collectors.toList()));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
