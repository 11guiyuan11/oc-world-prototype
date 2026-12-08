package com.ocreate.common.util;

import com.ocreate.common.exception.BusinessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public final class UserContext {

    private UserContext() {
    }

    public static Long getUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException(401, "AUTH_1004", "登录已过期，请重新登录");
        }
        Object userId = attributes.getRequest().getAttribute("userId");
        if (!(userId instanceof Long id)) {
            throw new BusinessException(401, "AUTH_1004", "登录已过期，请重新登录");
        }
        return id;
    }

    public static String getRole() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        Object role = attributes.getRequest().getAttribute("role");
        return role instanceof String value ? value : null;
    }
}
