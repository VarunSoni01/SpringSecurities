package com.example.SpringSecurities.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

    private String SECRET_KEY = "mysecretkeymysecretkeymysecretkeymysecretkey"; // should be at least 256 bits for HS256 algorithm
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return Jwts.builder()// this will create a JWT token
                .claims()
                .add(claims) // adding claims to the token
                .subject(username) // setting the subject of the token as the username
                .issuedAt(new Date(System.currentTimeMillis())) // setting the issued at time of the token
                .expiration(new Date(System.currentTimeMillis() + (60 *60 * 10))) // setting the expiration time of the token to 10 hours
                .and() // finalizing the builder
                .signWith(getKey())// signing the token with a secret key
                .compact(); // building the token
    }

    public Key getKey(){
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

}
