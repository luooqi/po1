package org.example.zufangzi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.beans.factory.annotation.Autowired;

import org.example.zufangzi.repository.UserRepository;

@Configuration
public class SecurityConfig {

    @Autowired
    private UserRepository userRepository;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 关闭 CSRF（开发环境临时关闭，避免影响）
                .csrf(csrf -> csrf.disable())
                // 配置路径权限 - 暂时允许所有路径访问进行测试
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**", "/wechat/**", "/", "/home", "/index", "/houses/**", "/uploads/**", "/images/**", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                // 配置登录页
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login")
                        .successHandler(authenticationSuccessHandler())
                        .permitAll()
                )
                // 配置退出登录
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")  // 退出登录的URL
                        .logoutSuccessUrl("/")  // 退出成功后跳转到首页
                        .invalidateHttpSession(true)  // 使session失效
                        .deleteCookies("JSESSIONID")  // 删除cookies
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            Authentication auth = authentication;
            boolean isAdmin = AuthorityUtils.authorityListToSet(auth.getAuthorities()).contains("ROLE_ADMIN");
            String username = auth.getName();
            userRepository.findByUsername(username).ifPresent(u -> {
                request.getSession().setAttribute("userId", u.getId());
                request.getSession().setAttribute("user", u);
            });
            if (isAdmin) {
                response.sendRedirect(request.getContextPath() + "/admin");
            } else {
                response.sendRedirect(request.getContextPath() + "/");
            }
        };
    }
}
