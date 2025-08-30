package com.example.service;

import com.example.entity.Role;
import com.example.entity.User;
import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // đăng ký user mới
    public User registerUser(User user) {
        // kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username đã tồn tại!");
        }

        // mã hóa mật khẩu
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // mặc định role là USER
        if (user.getRole() == null) {
            user.setRole(Role.USER);
        }

        return userRepository.save(user);
    }

    // Đăng nhập
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Sai username hoặc password"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Sai username hoặc password");
        }
        return user;
    }
}
