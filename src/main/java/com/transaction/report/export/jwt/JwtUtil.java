package com.transaction.report.export.jwt;
import java.util.Base64;
import java.security.Key;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    @Value("${Merchant.jwt.secret}")
    private String secret;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Long extractMasterMerchantId(String token) {
        return extractClaim(token, claims -> claims.get("masterId", Long.class));
    }

    public String extractPrefix(String token) {
        return extractClaim(token, claims -> claims.get("prefix", String.class));
    }

    public String extractUserType(String token) {
        return extractClaim(token, claims -> claims.get("userType", String.class));
    }
    
    private Claims extractAllClaims(String token) {
        Key key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        Jws<Claims> jws = Jwts.parserBuilder()
                              .setSigningKey(key)
                              .build()
                              .parseClaimsJws(token);
        return jws.getBody();
    }

    private <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
        return claimsResolver.apply(extractAllClaims(token));
    }
}

