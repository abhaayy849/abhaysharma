package com.transaction.report.export.util;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;


@Service
public class TokenGetAndDecrept {

	public String obtainToken(HttpServletRequest request) {
		String authorizationHeader = request.getHeader("Authentication");

		if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
			String jwt = authorizationHeader.substring(7); 
			
		//	Claims claims = decodeToken(jwt,"jwttoken");
			return jwt;
		}

		return null; 
	}

	//public String decryptToken(String jwt, String encryptionKey) {
	  public Claims decodeToken(String token, String secret) {
	        try {
	            Claims claims = Jwts.parser()
	                .setSigningKey(secret)
	                .parseClaimsJws(token)
	                .getBody();
	            return claims;
	        } catch (Exception e) {
	            return null;
	        }
	    }
	  
	  public String extractMidfromToken(String token, String secret) {
		    if (token == null || token.isBlank()) {
		        throw new RuntimeException("Token is missing");
		    }

		    // remove Bearer prefix
		    if (token.startsWith("Bearer ")) {
		        token = token.substring(7);
		    }

		    Claims claims = decodeToken(token, secret);

		    if (claims == null) {
		        throw new RuntimeException("Invalid or expired JWT token");
		    }

		    String mid = claims.get("mid", String.class);

		    if (mid == null || mid.isBlank()) {
		        throw new RuntimeException("MID not found in token");
		    }

		    return mid;
		}	  
	}
