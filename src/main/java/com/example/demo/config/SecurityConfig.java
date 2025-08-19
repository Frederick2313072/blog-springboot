package com.example.demo.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security配置
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    /**
     * 密码编码器
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * 安全过滤器链配置
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF（因为使用JWT）
            .csrf(AbstractHttpConfigurer::disable)
            
            // 启用CORS支持
            .cors(cors -> cors.and())
            
            // 设置session管理为无状态
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 配置请求授权
            .authorizeHttpRequests(auth -> auth
                // 允许认证相关接口无需认证
                .requestMatchers("/api/auth/**").permitAll()
                
                // 允许公开的文章接口（只读）
                .requestMatchers("/api/articles").permitAll()
                .requestMatchers("/api/articles/*").permitAll()
                .requestMatchers("/api/articles/popular").permitAll()
                .requestMatchers("/api/articles/latest").permitAll()
                .requestMatchers("/api/articles/category/*").permitAll()
                .requestMatchers("/api/articles/search").permitAll()
                
                // 允许公开的分类和标签接口（只读）
                .requestMatchers("/api/categories").permitAll()
                .requestMatchers("/api/categories/*").permitAll()
                .requestMatchers("/api/tags").permitAll()
                .requestMatchers("/api/tags/*").permitAll()
                
                // 允许文件访问
                .requestMatchers("/files/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                
                // 允许根路径和健康检查
                .requestMatchers("/", "/health", "/actuator/health").permitAll()
                
                // 其他需要写操作的接口需要认证
                .anyRequest().authenticated()
            )
            
            // 添加JWT过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}