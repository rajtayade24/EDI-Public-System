package com.projects.complaintManagementSystem.security;

import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AuthProviderType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
// import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthUtil {

    @Value("${jwt.secretkey}")
    private String jwtSecretKey;

    @Value("${jwt.expirationMs}")
    private long expirationMs;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(User user) {
        String subject = String.valueOf(user.getId());

        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .setSubject(subject)
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public AuthProviderType getProviderTypeFromRegistrationId(String registrationId) {
        return switch (registrationId.toLowerCase()) {
            case "google" -> AuthProviderType.GOOGLE;
            case "twitter" -> AuthProviderType.TWITTER;
            case "facebook" -> AuthProviderType.FACEBOOK;
//            case "github" -> AuthProviderType.GITHUB;
            default -> throw new IllegalArgumentException("Unsupported OAuth2 provider: " + registrationId);
        };
    }

    public String determineProviderIdFromOAuth2User(
            OAuth2User oAuth2User,
            String registrationId
    ) {

        String providerId = switch (registrationId.toLowerCase()) {

            case "google" -> oAuth2User.getAttribute("sub");

            case "facebook" -> oAuth2User.getAttribute("id");
            case "github" -> oAuth2User.getAttribute("id");
            case "twitter" -> {
                Map<String, Object> data =
                        oAuth2User.getAttribute("data");
                if (data == null) {
                    throw new IllegalArgumentException(
                            "Twitter user data not found"
                    );
                }

                yield String.valueOf(data.get("id"));
            }


            default -> {
                log.error("Unsupported OAuth2 provider: {}", registrationId);

                throw new IllegalArgumentException(
                        "Unsupported OAuth2 provider: " + registrationId
                );
            }
        };

        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Unable to determine provider id for OAuth2 login"
            );
        }

        return providerId;
    }

}
