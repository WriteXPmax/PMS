package com.pms.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pms.pojo.User;
import com.pms.utils.Result;
import com.pms.utils.ResultCodeEnum;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AdminInterceptor implements HandlerInterceptor {
    private static final String USER_LOGIN_STATE = "userLoginState";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        User user = (User) request.getSession().getAttribute(USER_LOGIN_STATE);


        if (user!=null && user.getUserRole() == 1){
            return true;
        }

        Result result = Result.build(null, ResultCodeEnum.NOTLOGIN);
        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(result);
        response.getWriter().print(json);

        return false;
    }
}
