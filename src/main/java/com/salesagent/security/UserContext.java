/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-13
 * Description:
 */
package com.salesagent.security;

public class UserContext {

    private static final ThreadLocal<UserInfo> HOLDER = new InheritableThreadLocal<>();

    public record UserInfo(Long userId, String username, String role, Long regionId, Long repId) {
    }

    public static void set(UserInfo info) {
        HOLDER.set(info);
    }

    public static UserInfo get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static boolean isDirector() {
        UserInfo u = get();
        return u != null && "SALES_DIRECTOR".equals(u.role());
    }

    public static boolean isManager() {
        UserInfo u = get();
        return u != null && "SALES_MANAGER".equals(u.role());
    }
}