package com.lams.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cấu hình đăng nhập và phân quyền.
 * Quy tắc được xét từ trên xuống dưới, quy tắc nào khớp trước thì dùng.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Ai cũng vào được (người gửi báo cáo không cần đăng nhập)
                .requestMatchers("/login", "/report/**", "/css/**", "/webjars/**", "/error").permitAll()
                // Chỉ Quản trị viên
                .requestMatchers("/admin/**", "/api/statistics", "/api/devices/**").hasRole("ADMIN")
                // Chỉ Kỹ thuật viên
                .requestMatchers("/technician/**").hasRole("TECHNICIAN")
                .requestMatchers(HttpMethod.POST, "/incidents/*/accept", "/incidents/*/status",
                        "/incidents/*/notes").hasRole("TECHNICIAN")
                // Cả hai vai trò
                .requestMatchers("/dashboard", "/incidents/**", "/error-types/**", "/api/alerts")
                        .hasAnyRole("ADMIN", "TECHNICIAN")
                // Còn lại: phải đăng nhập
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureHandler((request, response, exception) -> {
                    // Tài khoản bị khóa thì báo riêng, còn lại báo chung (không tiết lộ sai tên hay sai mật khẩu)
                    String target = (exception instanceof DisabledException) ? "/login?locked" : "/login?error";
                    response.sendRedirect(request.getContextPath() + target);
                })
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }

    /** Mật khẩu được băm bằng BCrypt, không lưu mật khẩu thật. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
