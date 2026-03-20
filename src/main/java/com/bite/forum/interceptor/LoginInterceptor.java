package com.bite.forum.interceptor;

import com.bite.forum.config.AppConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 登录拦截器
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {
    /**
     * 前置处理(对请求的预处理)
     * @param request
     * @param response
     * @param handler
     * @return true：继续流程<br/>false：流程中断
     * @throws Exception
     */
    @Value("${zhike-forum.login.url}")
    private String defaultUrl;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //获取session对象
        HttpSession session = request.getSession(false);
        //判断session是否有效
        if(session != null && session.getAttribute(AppConfig.USER_SESSION_KEY) != null) {
            //用户为已登录状态，校验通过
            return true;
        }
        //校验url是否正确
        if(!defaultUrl.startsWith("/")) {
            defaultUrl = "/" + defaultUrl;
        }
        //校验不通过，返回用户登录页面
        response.sendRedirect(defaultUrl);
        //中断流程
        return false;
    }
}
