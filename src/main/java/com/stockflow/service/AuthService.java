package com.stockflow.service;

import com.stockflow.dto.LoginRequest;
import com.stockflow.dto.LoginResponse;
import com.stockflow.dto.RefreshRequest;
import com.stockflow.entity.RefreshToken;
import com.stockflow.entity.User;
import com.stockflow.repository.RefreshTokenRepository;
import com.stockflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

import static org.hibernate.annotations.UuidGenerator.Style.RANDOM;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Value("${jwt.expiration-minutes}")
    private long expirationMinutes;

    @Value("${jwt.refresh-expiration-days}")
    private long refreshExpirationDays;

    @Transactional
    public LoginResponse login(LoginRequest loginRequest){
        User user = userRepository.findByEmail(loginRequest.getEmail().trim().toLowerCase())
                .filter(User::isActive)
                .filter(u -> passwordEncoder.matches(loginRequest.getPassword(), u.getPasswordHash()))
                .orElseThrow(()-> new BadCredentialsException("Invalid email or password"));

        log.info("User {} logged in", user.getEmail());
        return issueTokens(user);
    }

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public LoginResponse refresh(RefreshRequest request){
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash(request.getRefreshToken()))
                .orElseThrow(()-> new BadCredentialsException("Invalid refresh token"));

        if(stored.getRevokedAt() != null){
            refreshTokenRepository.revokeAllForUser(stored.getUser().getId(), Instant.now());
            log.warn("Refused refresh token for user {} - all session revoked",stored.getUser().getEmail());
            throw new BadCredentialsException("Invalid refresh token");
        }
        if(stored.getExpiresAt().isBefore(Instant.now()) || !stored.getUser().isActive()){
            throw new BadCredentialsException("Invalid refresh token");
        }

        stored.setRevokedAt(Instant.now());
        return issueTokens(stored.getUser());
    }

    @Transactional
    public void logout(RefreshRequest request){
        refreshTokenRepository.findByTokenHash(hash(request.getRefreshToken()))
                .filter(t -> t.getRevokedAt() == null)
                .ifPresent(t-> t.setRevokedAt(Instant.now()));
    }

    private LoginResponse issueTokens(User user){
        Instant now = Instant.now();
        Instant expiresAt = now.plus(expirationMinutes, ChronoUnit.MINUTES);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("stockflow")
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("role",user.getRole().name())
                .claim("userId",user.getId().toString())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(hash(refreshToken));
        entity.setExpiresAt(now.plus(refreshExpirationDays, ChronoUnit.DAYS));
        refreshTokenRepository.save(entity);

        return new LoginResponse(accessToken,refreshToken,expiresAt,user.getRole());
    }

    private static String hash(String token){
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        }catch (NoSuchAlgorithmException e){
            throw new IllegalStateException(e);
        }
    }


}
