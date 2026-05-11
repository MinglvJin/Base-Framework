package com.ander.baseframework.security.aspect;

import com.ander.baseframework.common.exception.BusinessException;
import com.ander.baseframework.common.exception.CommonErrorCode;
import com.ander.baseframework.security.annotation.RequirePermission;
import com.ander.baseframework.security.context.UserContext;
import com.ander.baseframework.security.jwt.UserPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class RequirePermissionAspect {

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint,
                                   RequirePermission requirePermission) throws Throwable {
        String required = requirePermission.value();
        UserPrincipal currentUser = UserContext.getCurrentUser();

        if (currentUser == null) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED, "No authenticated user");
        }

        if (!currentUser.permissions().contains(required)) {
            log.warn("Permission denied: user {} requires {}",
                    currentUser.username(), required);
            throw new BusinessException(CommonErrorCode.FORBIDDEN,
                    "Missing permission: " + required);
        }

        return joinPoint.proceed();
    }
}
