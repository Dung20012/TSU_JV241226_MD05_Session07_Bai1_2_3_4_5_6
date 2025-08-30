package com.example.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SessionFilterChain extends OncePerRequestFilter {
    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Lấy session hiện tại (nếu có)
        HttpSession session = request.getSession(false);

        if (session != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 2. Lấy username từ session (lúc login bạn đã lưu "user" vào session)
            Object userObj = session.getAttribute("user");

            if (userObj != null) {
                String username = null;

                if (userObj instanceof String) {
                    username = (String) userObj;
                } else if (userObj instanceof com.example.entity.User) {
                    username = ((com.example.entity.User) userObj).getUsername();
                }

                if (username != null) {
                    // 3. Lấy thông tin UserDetails từ DB
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                    // 4. Tạo Authentication và lưu vào SecurityContextHolder
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        // 5. Cho request đi tiếp
        filterChain.doFilter(request, response);
    }
}
