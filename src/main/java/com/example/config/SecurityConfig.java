package com.example.config;

import com.example.security.SessionFilterChain;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final SessionFilterChain sessionFilterChain;

    public SecurityConfig(SessionFilterChain sessionFilterChain) {
        this.sessionFilterChain = sessionFilterChain;
    }

    // Bean PasswordEncoder để mã hóa mật khẩu
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cấu hình Security
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Tắt CSRF
                .csrf(csrf -> csrf.disable())

                // Cấu hình phân quyền
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll() // cho phép public
                        .anyRequest().hasRole("ADMIN") // các API khác cần ADMIN
                )

                // Dùng session để lưu user (hợp với SessionFilterChain)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                // Tắt form login, basic auth, logout mặc định
                .formLogin(login -> login.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable());

        // Thêm custom filter vào trước UsernamePasswordAuthenticationFilter
        http.addFilterBefore(sessionFilterChain, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // AuthenticationManager (cần để xác thực user trong login)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
