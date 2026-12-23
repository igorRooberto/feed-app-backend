package com.igor.feed_api.authorization.infrastructure.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.igor.feed_api.authorization.domain.entities.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtTokenService {

    @Value("${SECRET_KEY_ACESS_TOKEN_JWT}")
    private String accessSecret;

    @Value("${SECRET_KEY_REFRESH_TOKEN_JWT}")
    private String refreshSecret;

    public String generateJwtAccessToken(User user){
        try{
            Algorithm algorithm = Algorithm.HMAC256(accessSecret);

            return JWT.create()
                    .withIssuer("Fish-Log")
                    .withSubject(user.getId().toString())
                    .withClaim("active", user.isActive())
                    .withClaim("role", user.getUserRole().getRole())
                    .withExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
                    .sign(algorithm);
        } catch (JWTCreationException ex) {
            throw new JWTCreationException("ERROR GENERATING ACCESS TOKEN",ex);
        }
    }

    public String generateJwtRefreshToken(User user){
        try{
            Algorithm algorithm = Algorithm.HMAC256(refreshSecret);

            return JWT.create()
                    .withIssuer("Fish-Log")
                    .withSubject(user.getId().toString())
                    .withClaim("active", user.isActive())
                    .withClaim("role", user.getUserRole().getRole())
                    .withExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
                    .sign(algorithm);
        } catch (JWTCreationException ex) {
            throw new JWTCreationException("ERROR GENERATING REFRESH TOKEN",ex);
        }
    }

    public String validateJwtAccessToken(String accessToken){
        try{
            Algorithm algorithm = Algorithm.HMAC256(accessSecret);

            return JWT.require(algorithm)
                    .withIssuer("Fish-Log")
                    .build()
                    .verify(accessToken)
                    .getSubject();

        }catch (JWTVerificationException ex){
            throw new JWTVerificationException("ACCESS TOKEN INVALID OR EXPIRED", ex);
        }
    }

    public String validateJwtRefreshToken(String refreshToken){
        try{
            Algorithm algorithm = Algorithm.HMAC256(refreshSecret);

            return JWT.require(algorithm)
                    .withIssuer("Fish-Log")
                    .build()
                    .verify(refreshToken)
                    .getSubject();

        }catch (JWTVerificationException ex){
            throw new JWTVerificationException("REFRESH TOKEN INVALID OR EXPIRED", ex);
        }
    }



}
