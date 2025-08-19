package com.example.demo.config;

import com.example.demo.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT认证过滤器
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        // 获取Authorization头
        String authHeader = request.getHeader("Authorization");
        
        // 检查是否包含Bearer令牌
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // 去掉"Bearer "前缀
            
            try {
                // 验证令牌
                if (JwtUtil.validateToken(token)) {
                    // 从令牌中提取用户信息
                    String username = JwtUtil.getUsernameFromToken(token);
                    String role = JwtUtil.getRoleFromToken(token);
                    
                    // 创建认证对象
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
                    UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(username, null, Collections.singletonList(authority));
                    
                    // 设置到SecurityContext中
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    log.debug("JWT认证成功，用户: {}, 角色: {}", username, role);
                }
            } catch (Exception e) {
                log.warn("JWT令牌验证失败: {}", e.getMessage());
                // 令牌无效，清除SecurityContext
                SecurityContextHolder.clearContext();
            }
        }
        
        // 继续过滤器链
        filterChain.doFilter(request, response);
    }
}

