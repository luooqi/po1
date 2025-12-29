package org.example.zufangzi.interceptor;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

public class WebSocketAuthInterceptor implements HandshakeInterceptor {
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        System.out.println("WebSocket拦截器: 开始握手检查...");
        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
            HttpSession session = servletRequest.getServletRequest().getSession(false);
            if (session != null) {
                System.out.println("WebSocket拦截器: Session存在, ID=" + session.getId());
                // 可以从session中获取用户信息等，存入attributes供后续WebSocketHandler使用
                Object userId = session.getAttribute("userId");
                System.out.println("WebSocket拦截器: Session userId=" + userId);
                
                if (userId != null) {
                    attributes.put("userId", userId);
                    System.out.println("WebSocket拦截器: 握手通过");
                    return true;
                } else {
                    System.out.println("WebSocket拦截器: Session中无userId，拒绝连接");
                }
            } else {
                System.out.println("WebSocket拦截器: Session不存在，拒绝连接");
            }
        }
        // 如果认证不通过，返回false，拒绝WebSocket连接
        System.out.println("WebSocket拦截器: 握手失败");
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        // 握手后的操作，可留空
    }
}