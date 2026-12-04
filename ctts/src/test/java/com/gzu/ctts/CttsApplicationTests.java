package com.gzu.ctts;

import com.gzu.ctts.common.jwt.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class CttsApplicationTests {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void encode() {

        System.out.println(passwordEncoder.encode("123456"));
    }

    //$2a$10$hiwJOBndXKaPPYaliXQnbupP2TP/q.P00V5SH6HjZfBvgSLRt1zTe

    @Test
    void decode() {
        System.out.println(passwordEncoder.matches("123456", "$2a$10$hiwJOBndXKaPPYaliXQnbupP2TP/q.P00V5SH6HjZfBvgSLRt1zTe"));
    }

    @Test
    void generateToken() {
        System.out.println(jwtUtil.generateToken(12L, "test", "admin"));
    }

    @Test
    void validateToken() {
        System.out.println(jwtUtil.validateToken("eyJhbGciOiJIUzM4NCJ9.eyJyb2xlIjoi5Li05pe26KeS6ImyIiwidXNlcklkIjoxNCwidXNlcm5hbWUiOiLlvKDkuIkiLCJzdWIiOiLlvKDkuIkiLCJpYXQiOjE3OTYwODc4MjcsImV4cCI6MTc5NjA5NTAyN31.YYC1WZKGQU3FQ75gydgctXCcNjndLWDPp2xK3jlp0XDEuGvBbH_BBfXz6HNvSAsK"));
    }
}
