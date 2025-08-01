package com.example.ecommerceordermanagementsystem.security;

import com.example.ecommerceordermanagementsystem.entities.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public record JwtService(
        @Value("${app.jwt.access.secretKey}") String accessSecretKey,
        @Value("${app.jwt.access.expirationAt}") long accessExpirationAt
) {


    public String generateAccessToken(User user) {
        return generateToken(user, accessExpirationAt, accessSecretKey);
    }

    private String generateToken(User user, Long expirationTime, String secretKey) {
        return Jwts
                .builder()
                .setSubject(user.getEmail())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSignInKey(secretKey))
                .compact();
    }

    private SecretKey getSignInKey(String secretKey) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }


    public String getIdFromAccessToken(String token) {
        return getEmailFromToken(token, accessSecretKey);
    }

    private String getEmailFromToken(String token, String secretKey) {
        return Jwts
                .parser()
                .verifyWith(getSignInKey(secretKey))
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

}
