package com.example.Breathe.repository;

import com.example.Breathe.entity.RefreshToken;
import com.example.Breathe.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
//    Optional handles missing tokens safely without null crashes
    Optional<RefreshToken>findByToken(String Token);
    @Transactional
    void deleteByUser(User user);

}
