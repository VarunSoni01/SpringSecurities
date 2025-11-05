package com.example.SpringSecurities.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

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

    public SecretKey getKey(){
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
//        extract the username from jwt token
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimSolver) {
        final Claims claims = extractAllClaims(token);
        return claimSolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String userName = extractUsername(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
