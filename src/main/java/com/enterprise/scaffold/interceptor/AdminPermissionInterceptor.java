package com.enterprise.scaffold.interceptor;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.strategy.SaStrategy;
import com.enterprise.scaffold.common.annotation.NoCheckPermission;
import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.security.data.CurrentUserData;
import com.enterprise.scaffold.security.model.dto.LoginUserInfo;
import com.enterprise.scaffold.service.IPermissionService;
import com.enterprise.scaffold.service.ISysUserService;
import com.enterprise.scaffold.utils.JacksonUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.PathContainer;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;

import static cn.hutool.core.util.CharsetUtil.UTF_8;

/**
 * @author hu
 * @version 1.0
 * @description 后台权限校验拦截器
 * @date 2025/10/20 22:15:03
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminPermissionInterceptor implements HandlerInterceptor {

    private final ISysUserService sysUserService;

    private final IPermissionService permissionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 探针请求直接返回
        if (HttpMethod.OPTIONS.toString().equals(request.getMethod())) {
            response.setStatus(HttpStatus.NO_CONTENT.value());
            return false;
        }
        // 只处理 HandlerMethod
        boolean isHandler = handler instanceof HandlerMethod;
        if (!isHandler) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;

        Method method = handlerMethod.getMethod();
        // 是否有 SaIgnore 注解
        Boolean saIgnore = SaStrategy.instance.isAnnotationPresent.apply(method, SaIgnore.class);

        // 1. 获取登录信息，放入 CurrentUserData
        String loginUserNo = StpUtil.getLoginId("");

        if (StringUtils.isBlank(loginUserNo) && !saIgnore) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            write(response, Result.error("您还未登录或登录失效，请重新登录！"));
            return false;
        }
        LoginUserInfo loginUserInfo = sysUserService.queryLoginInfoByUserNo(loginUserNo);
        CurrentUserData.setLoginUserInfo(loginUserInfo);

        if (saIgnore) {
            checkAndUpdateActiveTimeout(loginUserInfo);
            return true;
        }

        boolean annotationPresent = method.isAnnotationPresent(NoCheckPermission.class);
        if (annotationPresent) {
            checkAndUpdateActiveTimeout(loginUserInfo);
            return true;
        }

        if (loginUserInfo == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            write(response, Result.error("当前登录信息不存在"));
            return false;
        }

        if (loginUserInfo.isSuperAdmin()) {
            checkAndUpdateActiveTimeout(loginUserInfo);
            return true;
        }

        // 2. 校验接口权限
        List<String> permissionURIList = permissionService.currentUserPermissionURIList();
        PathContainer requestURIContainer = PathContainer.parsePath(request.getRequestURI());
        boolean hashPermission = false;
        for (String permissionURI : permissionURIList) {
            PathPattern pathPattern = PathPatternParser.defaultInstance.parse(permissionURI);
            if (pathPattern.matches(requestURIContainer)) {
                log.debug("[AdminPermissionInterceptor] 请求 uri:{} 已匹配到授权 apiUri = {}", request.getRequestURI(), permissionURI);
                hashPermission = true;
                break;
            }
        }
        if (!hashPermission) {
            write(response, Result.error(ResultCode.PERMISSION_DENIED));
            log.debug("[AdminPermissionInterceptor] 请求 uri:{} 没有访问权限", request.getRequestURI());
            return false;
        }

        checkAndUpdateActiveTimeout(loginUserInfo);

        // 3. SaToken 注解鉴权
        SaStrategy.instance.checkMethodAnnotation.accept(method);

        return true;
    }

    /**
     * 检测并刷新token 活跃时间：token 最低活跃频率（单位：秒），如果 token 超过此时间没有访问系统就会被冻结
     */
    private void checkAndUpdateActiveTimeout(LoginUserInfo loginUserInfo) {
        if (loginUserInfo == null) {
            return;
        }
        StpUtil.checkActiveTimeout();
        StpUtil.updateLastActiveToNow();
    }

    /**
     * @param response
     * @param result
     * @throws IOException
     */
    public static void write(HttpServletResponse response, Result<?> result) throws IOException {
        // 重置response
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(UTF_8);

        try {
            response.getWriter().write(JacksonUtils.toJson(result));
            response.flushBuffer();
        } catch (IOException ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        // 清除CurrentUserData 防止内存泄漏
        CurrentUserData.remove();
    }

}
