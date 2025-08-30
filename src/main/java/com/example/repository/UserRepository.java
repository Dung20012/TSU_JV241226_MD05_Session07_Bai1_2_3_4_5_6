package com.example.repository;

import com.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // tìm user theo username (phục vụ cho login)
    Optional<User> findByUsername(String username);

    // kiểm tra username có tồn tại không
    boolean existsByUsername(String username);
}
