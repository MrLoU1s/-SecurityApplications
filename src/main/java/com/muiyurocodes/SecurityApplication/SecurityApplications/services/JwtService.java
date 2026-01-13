package com.muiyurocodes.SecurityApplication.SecurityApplications.services;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;

//JwtService creates tokens, verifies them and parses them
@Service

//Note: Errors may arise due to what you import
public class JwtService {

    @Value("${jwt.secretKey}")
    private String jwtSecretKey;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    //access token should have the credentials of the user since it has no sessions
    //do not include passwords or sensitive credentials because it is base64-encoded not encrypted
    public String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(user.getId().toString())// the userId that is the PK
                .claim("email", user.getEmail())
                .claim("roles", user.getRoles())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000*60*10))
                .signWith(getSecretKey())
                .compact();
    }

    // refresh token will be used to generate  an access token
    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000L *60*60*24*30*6))
                .signWith(getSecretKey())
                .compact();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims =
                //starts a new parser builder
                Jwts.parser()
                        //attach the HMAC secret key the token was assigned with
                .verifyWith(getSecretKey())
                        //finalize the parser
                .build()
                        //splits header, payload and signature, Base64URL decodes header and payload, recomputes signature with my key and header's algorithm, throws payLoad in case of any issue
                .parseSignedClaims(token)
                        //return a Claim, so you can read registered claims(decoded JSON payload)
                .getPayload();
        //the Long.valueOF() converts the string subject into a Long for the domain
        //the claims.getSubject() reads the subject claim. Your code expects sub to be the user's id
        return Long.valueOf(claims.getSubject());
    }

}
