package com.example.demoEcomm.jwttokens;

import java.util.Date;

public class JwtTokenGeneration {
    public String generateToken(String username) {

        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(
                        new Date(
                                System.currentTimeMillis()
                                        + 86400000))
                .signWith(secretKey)
                .compact();
    }
}
