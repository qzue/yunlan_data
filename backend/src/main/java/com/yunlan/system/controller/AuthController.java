package com.yunlan.system.controller;

import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.system.service.AuthService;
import jakarta.validation.constraints.NotBlank;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import com.yunlan.common.security.AuthCookieService;
import com.yunlan.common.security.ClientIpResolver;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthCookieService authCookieService;
    private final ClientIpResolver clientIpResolver;

    public AuthController(AuthService authService, AuthCookieService authCookieService,
                          ClientIpResolver clientIpResolver) {
        this.authService = authService;
        this.authCookieService = authCookieService;
        this.clientIpResolver = clientIpResolver;
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;

        @Override
        public String toString() {
            return "LoginRequest(username=" + username + ", password=***)";
        }
    }

    @PostMapping("/login")
    @OperationLog(module = "认证", type = "LOGIN", name = "用户登录")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginRequest request,
                                             HttpServletRequest httpRequest,
                                             HttpServletResponse response) {
        String token = authService.login(request.getUsername(), request.getPassword(),
                clientIpResolver.resolve(httpRequest));
        authCookieService.write(response, token);
        return Result.ok(Map.of("authenticated", true));
    }

    @PostMapping("/logout")
    @OperationLog(module = "认证", type = "LOGOUT", name = "用户登出")
    public Result<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        String header = request.getHeader("Authorization");
        String token = authCookieService.read(request);
        if ((token == null || token.isBlank()) && header != null && !header.isBlank()) {
            token = header.startsWith("Bearer ") ? header.substring(7) : header;
        }
        if (token != null && !token.isBlank()) {
            authService.logout(token);
        }
        authCookieService.clear(response);
        return Result.ok();
    }

    @Data
    public static class VerifyPasswordRequest {
        @NotBlank(message = "密码不能为空")
        private String password;

        @Override
        public String toString() {
            return "VerifyPasswordRequest(password=***)";
        }
    }

    @PostMapping("/verify-password")
    public Result<Void> verifyPassword(@Validated @RequestBody VerifyPasswordRequest request,
                                       HttpServletRequest httpRequest) {
        authService.verifyPassword(SecurityUtil.getLoginUser().getUserId(), request.getPassword(),
                clientIpResolver.resolve(httpRequest));
        return Result.ok();
    }

    @Data
    public static class ChangePasswordRequest {
        @NotBlank(message = "当前密码不能为空")
        private String currentPassword;
        @NotBlank(message = "新密码不能为空")
        private String newPassword;

        @Override
        public String toString() {
            return "ChangePasswordRequest(currentPassword=***, newPassword=***)";
        }
    }

    @PostMapping("/change-password")
    @OperationLog(module = "认证", type = "UPDATE", name = "修改本人密码")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordRequest request,
                                       HttpServletRequest httpRequest,
                                       HttpServletResponse response) {
        authService.changePassword(SecurityUtil.getLoginUser().getUserId(), request.getCurrentPassword(),
                request.getNewPassword(), clientIpResolver.resolve(httpRequest));
        authCookieService.clear(response);
        return Result.ok();
    }

    /** SPA 在登录及其他写操作前获取双提交 CSRF Token。 */
    @GetMapping("/csrf")
    public Result<Map<String, String>> csrf(CsrfToken token) {
        return Result.ok(Map.of("headerName", token.getHeaderName(), "token", token.getToken()));
    }

    @GetMapping("/userinfo")
    public Result<Map<String, Object>> userinfo() {
        return Result.ok(authService.userinfo(SecurityUtil.getLoginUser()));
    }

    @Data
    public static class ProfileRequest {
        private String realName;
        private String phone;
        private String email;
        private String positionName;
    }

    @PutMapping("/profile")
    @OperationLog(module = "认证", type = "UPDATE", name = "修改个人资料")
    public Result<Map<String, Object>> updateProfile(@RequestBody ProfileRequest request) {
        authService.updateProfile(SecurityUtil.getLoginUser().getUserId(), request.getRealName(),
                request.getPhone(), request.getEmail(), request.getPositionName());
        return Result.ok(authService.userinfo(SecurityUtil.getLoginUser()));
    }

    /** 后端授权菜单是前端动态路由的唯一权限数据源。 */
    @GetMapping("/menus")
    public Result<List<Map<String, Object>>> menus() {
        return Result.ok(authService.menus(SecurityUtil.getLoginUser()));
    }
}
