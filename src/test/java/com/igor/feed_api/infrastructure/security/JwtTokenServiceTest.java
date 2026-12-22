package com.igor.feed_api.infrastructure.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.igor.feed_api.authorization.domain.entities.User;
import com.igor.feed_api.authorization.domain.enums.UserRole;
import com.igor.feed_api.authorization.infrastructure.security.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private JwtTokenService jwtTokenService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtTokenService = new JwtTokenService();

        ReflectionTestUtils.setField(jwtTokenService, "accessSecret", "minha-chave-secreta-access-teste-123");
        ReflectionTestUtils.setField(jwtTokenService, "refreshSecret", "minha-chave-secreta-refresh-teste-456");

        user = User.builder()
                .id(1L)
                .active(true)
                .userRole(UserRole.USER)
                .build();
    }

    @Test
    @DisplayName("Should Generate And Validate Access Token Successfully")
    void shouldGenerateAndValidateAccessTokenSuccessfully(){
        String accessToken = jwtTokenService.generateJwtAccessToken(user);

        String subject = jwtTokenService.validateJwtAccessToken(accessToken);

        assertNotNull(accessToken);
        assertEquals(user.getId().toString(), subject);
    }

    @Test
    @DisplayName("Should Generate And Validate Refresh Token Successfully")
    void shouldGenerateAndValidateRefreshTokenSuccessfully(){
        String refreshToken = jwtTokenService.generateJwtRefreshToken(user);

        String subject = jwtTokenService.validateJwtRefreshToken(refreshToken);

        assertNotNull(refreshToken);
        assertEquals(user.getId().toString(), subject);
    }

    @Test
    @DisplayName("Should Throw JwtVerificationException When AccessToken Is Invalid")
    void shouldThrowJwtVerificationExceptionWhenAccessTokenIsInvalid(){

        JWTVerificationException exception = assertThrows(JWTVerificationException.class,
                () -> jwtTokenService.validateJwtAccessToken("INVALID-ACCESS-TOKEN")
        );

        assertEquals("ACCESS TOKEN INVALID OR EXPIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should Throw JwtVerificationException When RefreshToken Is Invalid")
    void shouldThrowJwtVerificationExceptionWhenRefreshTokenIsInvalid(){
        JWTVerificationException exception = assertThrows(JWTVerificationException.class,
                () -> jwtTokenService.validateJwtRefreshToken("INVALID-REFRESH-TOKEN"));

        assertEquals("REFRESH TOKEN INVALID OR EXPIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should Throw JwtVerificationException When AccessToken Is Expired")
    void shouldThrowJwtVerificationExceptionWhenAccessTokenIsExpired() {
        String expiredToken = JWT.create()
                .withIssuer("Fish-Log")
                .withSubject(user.getId().toString())
                .withExpiresAt(Instant.now().minusSeconds(10))
                .sign(Algorithm.HMAC256("accessSecret"));

        JWTVerificationException exception = assertThrows(JWTVerificationException.class,
                () -> jwtTokenService.validateJwtAccessToken(expiredToken));

        assertEquals("ACCESS TOKEN INVALID OR EXPIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should Throw JwtVerificationException When RefreshToken Is Expired")
    void shouldThrowJwtVerificationExceptionWhenRefreshTokenIsExpired(){
        String expiredToken = JWT.create()
                .withIssuer("Fish-Log")
                .withSubject(user.getId().toString())
                .withExpiresAt(Instant.now().minusSeconds(10))
                .sign(Algorithm.HMAC256("refreshSecret"));

        JWTVerificationException exception = assertThrows(JWTVerificationException.class,
                () -> jwtTokenService.validateJwtRefreshToken(expiredToken));

        assertEquals("REFRESH TOKEN INVALID OR EXPIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should Throw JwtVerificationException When Using RefreshToken As AccessToken")
    void shouldThrowJwtVerificationExceptionWhenUsingRefreshTokenAsAccessToken() {
        String refreshToken = jwtTokenService.generateJwtRefreshToken(user);

        JWTVerificationException exception = assertThrows(JWTVerificationException.class,
                () -> jwtTokenService.validateJwtAccessToken(refreshToken));

        assertEquals("ACCESS TOKEN INVALID OR EXPIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should Throw JwtVerificationException When Using AccessToken As RefreshToken")
    void shouldThrowJwtVerificationExceptionWhenUsingAccessTokenAsRefreshToken() {
        String accessToken = jwtTokenService.generateJwtAccessToken(user);

        JWTVerificationException exception = assertThrows(JWTVerificationException.class,
                () -> jwtTokenService.validateJwtRefreshToken(accessToken));

        assertEquals("REFRESH TOKEN INVALID OR EXPIRED", exception.getMessage());
    }
}