package com.yunlan.common.log;

import com.yunlan.common.security.LoginUser;
import com.yunlan.common.security.ClientIpResolver;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.result.Result;
import com.yunlan.common.util.MaskUtil;
import com.yunlan.system.entity.SysOperationLog;
import com.yunlan.system.mapper.SysOperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    private final SysOperationLogMapper logMapper;
    private final ClientIpResolver clientIpResolver;

    public OperationLogAspect(SysOperationLogMapper logMapper, ClientIpResolver clientIpResolver) {
        this.logMapper = logMapper;
        this.clientIpResolver = clientIpResolver;
    }

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint pjp, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        SysOperationLog entity = new SysOperationLog();
        entity.setModuleName(operationLog.module());
        entity.setOperationType(operationLog.type());
        entity.setOperationName(operationLog.name());
        fillRequest(entity, pjp, operationLog.includeParameters());
        try {
            Object result = pjp.proceed();
            entity.setStatus(1);
            entity.setResponseCode(Result.SUCCESS);
            return result;
        } catch (Throwable t) {
            entity.setStatus(0);
            entity.setResponseCode(t instanceof BusinessException business ? business.getCode() : 500);
            entity.setErrorMessage(truncate(MaskUtil.maskSensitive(t.getMessage()), 1000));
            throw t;
        } finally {
            entity.setCostTime(System.currentTimeMillis() - start);
            saveQuietly(entity);
        }
    }

    private void fillRequest(SysOperationLog entity, ProceedingJoinPoint pjp, boolean includeParameters) {
        try {
            LoginUser user = SecurityUtil.getLoginUser();
            entity.setOperatorId(user.getUserId());
            entity.setOperatorName(user.getRealName());
        } catch (Exception ignored) {
            // 登录接口执行时尚无用户上下文
        }
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            entity.setRequestMethod(request.getMethod());
            entity.setRequestUri(request.getRequestURI());
            entity.setOperatorIp(clientIpResolver.resolve(request));
        }
        if (includeParameters) {
            String params = Arrays.stream(pjp.getArgs())
                    .filter(a -> a != null && !(a instanceof jakarta.servlet.ServletRequest)
                            && !(a instanceof jakarta.servlet.ServletResponse)
                            && !(a instanceof org.springframework.web.multipart.MultipartFile))
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));
            entity.setRequestParams(truncate(MaskUtil.maskSensitive(params), 2000));
        }
    }

    private String truncate(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max);
    }

    private void saveQuietly(SysOperationLog entity) {
        try {
            logMapper.insert(entity);
        } catch (Exception e) {
            log.warn("操作日志写入失败: {}", MaskUtil.maskSensitive(e.getMessage()));
        }
    }
}
