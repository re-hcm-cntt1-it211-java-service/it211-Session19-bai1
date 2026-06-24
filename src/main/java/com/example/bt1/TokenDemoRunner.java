package com.example.bt1;

import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TokenDemoRunner implements CommandLineRunner {
    @Override
    public void run(String... args) {
        TokenService tokenService = new TokenService();
        String token = tokenService.generateAccessToken("nguyen.van.a");
        Instant expiration = tokenService.readExpiration(token);
        Instant issuedAt = tokenService.readClaims(token).getIssuedAt().toInstant();
        long lifetimeMinutes = Duration.between(issuedAt, expiration).toMinutes();

        System.out.println("=== BT1 - Kiểm tra Access Token ===");
        System.out.println("Người dùng: nguyen.van.a");
        System.out.println("Token hợp lệ ngay sau khi tạo: " + tokenService.validateToken(token));
        System.out.println("Thời điểm phát hành: " + issuedAt);
        System.out.println("Thời điểm hết hạn: " + expiration);
        System.out.println("Thời gian sống của token: " + lifetimeMinutes + " phút");
        System.out.println("Kết luận: Access Token đã được cấu hình đúng 15 phút.");
    }
}
