package com.utils;

import com.entity.BusinessException;
import javax.servlet.http.HttpServletRequest;

public final class AuthUtil {
    private AuthUtil() {
    }

    public static Long userId(HttpServletRequest request) {
        Object value = request.getSession().getAttribute("userId");
        if (value == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Long.valueOf(String.valueOf(value));
    }

    public static String role(HttpServletRequest request) {
        Object value = request.getSession().getAttribute("role");
        return value == null ? "" : String.valueOf(value);
    }

    public static String tableName(HttpServletRequest request) {
        Object value = request.getSession().getAttribute("tableName");
        return value == null ? "" : String.valueOf(value);
    }

    public static String username(HttpServletRequest request) {
        Object value = request.getSession().getAttribute("username");
        return value == null ? "" : String.valueOf(value);
    }

    public static boolean isAdmin(HttpServletRequest request) {
        return "users".equals(tableName(request)) || "管理员".equals(role(request));
    }

    public static boolean isLandlord(HttpServletRequest request) {
        return "fangdong".equals(tableName(request)) || "房东".equals(role(request));
    }

    public static boolean isUser(HttpServletRequest request) {
        return "yonghu".equals(tableName(request)) || "用户".equals(role(request));
    }

    public static void requireAdmin(HttpServletRequest request) {
        if (!isAdmin(request)) {
            throw new BusinessException(403, "仅管理员可执行此操作");
        }
    }

    public static void requireLandlord(HttpServletRequest request) {
        if (!isLandlord(request)) {
            throw new BusinessException(403, "仅房东可执行此操作");
        }
    }

    public static void requireUser(HttpServletRequest request) {
        if (!isUser(request)) {
            throw new BusinessException(403, "仅租客用户可执行此操作");
        }
    }

    public static void requireOwner(String currentAccount, String expectedAccount) {
        if (expectedAccount == null || !expectedAccount.equals(currentAccount)) {
            throw new BusinessException(403, "无权操作他人数据");
        }
    }
}
