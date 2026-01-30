package com.pms.config;

import com.pms.pojo.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.websocket.HandshakeResponse;
import javax.websocket.server.HandshakeRequest;
import javax.websocket.server.ServerEndpointConfig;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 适配Redis Session的WebSocket握手配置
 * 核心：从Redis Session中提取登录用户（键名：USER_LOGIN_STATE）
 */
public class GetHttpSessionConfig extends ServerEndpointConfig.Configurator {

    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
        HttpSession httpSession = (HttpSession) request.getHttpSession();
        if(httpSession == null){
            throw new RuntimeException("no session");
        }
        config.getUserProperties().put(HttpSession.class.getName(),httpSession);
    }
}