package com.lin.bountygateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 全局身份认证过滤器
 * 阶段一：简单校验 Header 中的 userId
 * 后续阶段会升级为 JWT 校验
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {
    
    /**
     * 白名单路径（不需要认证的接口）
     */
    private static final List<String> WHITE_LIST = List.of(
            "/users/login",
            "/users/register"
    );
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        
        // 白名单路径直接放行
        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }
        
        // 获取 Header 中的 userId（阶段一使用简单的 userId 校验）
        List<String> userIdHeaders = request.getHeaders().get("userId");
        
        if (userIdHeaders == null || userIdHeaders.isEmpty()) {
            // 没有 userId，拦截请求
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        
        String userId = userIdHeaders.get(0);
        if (userId == null || userId.trim().isEmpty()) {
            // userId 为空，拦截请求
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        
        // 校验通过，继续请求（可以将 userId 传递给下游服务）
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", userId)
                .build();
        
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }
    
    /**
     * 判断路径是否在白名单中
     */
    private boolean isWhiteList(String path) {
        return WHITE_LIST.stream().anyMatch(path::startsWith);
    }
    
    /**
     * 过滤器优先级（数值越小优先级越高）
     */
    @Override
    public int getOrder() {
        return -100;
    }
}
