package com.example.article_management.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;

import javax.crypto.SecretKey;


public class GenerateJwtKey {
    public static void main(String[] args) {
        SecretKey key = Jwts.SIG.HS512.key().build();
        String secret = Encoders.BASE64.encode(
                key.getEncoded()
        );
        System.out.println(secret);
    }
}
