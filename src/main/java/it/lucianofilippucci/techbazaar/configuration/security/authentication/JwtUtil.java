package it.lucianofilippucci.techbazaar.configuration.security.authentication;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import it.lucianofilippucci.techbazaar.entities.RolesEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
    @Value("${techbazaar.auth.access-token-secret}")
    private String accessTokenSecret;
    @Value("${techbazaar.auth.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${techbazaar.auth.refresh-token-expiration}")
    private long refreshTokenExpiration;
    @Value("${techbazaar.auth.refresh-token-secret}")
    private String refreshTokenSecret;

    @Value("${techbazaar.auth.pwd-reset-secret}")
    private String pwdResetSecret;
    @Value("${techbazaar.auth.pwd-reset-token-expiration}")
    private long pwdResetTokenExpiration;
    @Value("${techbazaar.auth.pwd-reset-endpoint}")
    private String pwdResetEndpoint;

    private SecretKey accessKey;
    private SecretKey refreshKey;
    private SecretKey pwdResetKey;

    @PostConstruct
    public void init() {
        this.accessKey = Keys.hmacShaKeyFor(accessTokenSecret.getBytes(StandardCharsets.UTF_8));
        this.refreshKey = Keys.hmacShaKeyFor(refreshTokenSecret.getBytes(StandardCharsets.UTF_8));
        this.pwdResetKey = Keys.hmacShaKeyFor(pwdResetSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(UserEntity user, Long sessionId) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .claim("email", user.getEmail())
                .claim("sessionId", sessionId)
                .claim("sessionId", sessionId)
                .claim("cart_id", user.getCartId())
                .claim("roles", this.getRolesFromEntity(user))
                .setExpiration(new Date((new Date()).getTime() + this.accessTokenExpiration))
                .signWith(this.accessKey, SignatureAlgorithm.HS256)
                .compact();
    }

    private List<String> getRolesFromEntity(UserEntity user) {
        return user.getRoles()
                .stream()
                .map(RolesEntity::getName)
                .toList();
    }

    public String getUsernameFromAccessToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(this.accessKey).build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String getUserIdFromAccessToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(this.accessKey).build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateJwtToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(accessKey).build().parseClaimsJws(token);
            return true;
        } catch (SecurityException e) {
            System.out.println("Invalid JWT Signture: " + e.getMessage());
        } catch(MalformedJwtException e) {
            System.out.println("Invalid JWT Token: " + e.getMessage());
        } catch (ExpiredJwtException e) {
            System.out.println("Expired JWT Token: " + e.getMessage());
        } catch (UnsupportedJwtException e) {
            System.out.println("Unsupported JWT Token: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("JWT claims string is empty: " + e.getMessage());
        }
        return false;
    }

    public String generateRefreshToken(UserEntity user, Long sessionId) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + this.refreshTokenExpiration))
                .claim("email", user.getEmail())
                .claim("sessionId", sessionId)
                .claim("cartId", user.getCartId())
                .claim("roles", this.getRolesFromEntity(user))
                .signWith(this.refreshKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateRefreshToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(refreshKey).build().parseClaimsJws(token);
            return true;
        } catch (SecurityException e) {
            System.out.println("Invalid Refresh Token Signature: " + e.getMessage());
        } catch (MalformedJwtException e) {
            System.out.println("Invalid Refresh Token: " + e.getMessage());
        } catch (ExpiredJwtException e) {
            System.out.println("Refresh token is expired: " + e.getMessage());
        } catch (UnsupportedJwtException e) {
            System.out.println("Refresh token is unsupported: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Refresh claims string is empty: " + e.getMessage());
        }
        return false;
    }

    public Long getSessionIdFromRefreshToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(refreshKey).build()
                .parseClaimsJws(token)
                .getBody()
                .get("sessionId", Long.class);
    }

    public String getRefreshTokenSubject(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(refreshKey).build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
