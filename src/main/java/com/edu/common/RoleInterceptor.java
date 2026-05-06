package com.edu.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 角色权限拦截器
 * 检查请求头中的用户信息，验证是否有权限访问接口
 */
@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果不是映射到方法，直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiredRole requiredRole = handlerMethod.getMethodAnnotation(RequiredRole.class);

        // 方法上没有权限注解，去类上找
        if (requiredRole == null) {
            requiredRole = handlerMethod.getBeanType().getAnnotation(RequiredRole.class);
        }

        // 没有权限注解，直接放行
        if (requiredRole == null) {
            return true;
        }

        // 检查是否必须登录
        if (requiredRole.required()) {
            // 从请求头获取用户信息
            String userIdStr = request.getHeader("userId");
            String username = request.getHeader("username");
            String role = request.getHeader("role");

            if (userIdStr == null || role == null) {
                response.setContentType("application/json;charset=utf-8");
                response.getWriter().write("{\"code\":401,\"message\":\"未登录或token已过期\",\"data\":null}");
                return false;
            }

            // 设置用户上下文
            UserContext.set(new UserContext.UserInfo(Long.parseLong(userIdStr), username, role));

            // 检查角色权限
            String[] requiredRoles = requiredRole.value();
            if (requiredRoles.length > 0) {
                boolean hasRole = false;
                for (String required : requiredRoles) {
                    if (required.equals(role)) {
                        hasRole = true;
                        break;
                    }
                }
                if (!hasRole) {
                    response.setContentType("application/json;charset=utf-8");
                    response.getWriter().write("{\"code\":403,\"message\":\"权限不足\",\"data\":null}");
                    UserContext.clear();
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求完成后清除用户上下文
        UserContext.clear();
    }
}