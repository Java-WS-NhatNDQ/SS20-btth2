package com.re.btth2.service;

import com.re.btth2.dto.LoginRequest;
import com.re.btth2.dto.LoginResponse;
import com.re.btth2.entity.Account;
import com.re.btth2.entity.TokenSession;
import com.re.btth2.repository.AccountRepository;
import com.re.btth2.repository.TokenSessionRepository;
import com.re.btth2.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       AccountRepository accountRepository,
                       TokenSessionRepository tokenSessionRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.accountRepository = accountRepository;
        this.tokenSessionRepository = tokenSessionRepository;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        Account account = accountRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        String accessToken = jwtTokenProvider.generateAccessToken(account);
        String refreshToken = jwtTokenProvider.generateRefreshToken();

        TokenSession session = new TokenSession();
        session.setRefreshTokenValue(refreshToken);
        session.setIsRevoked(false);
        session.setIsExpired(false);
        session.setAccount(account);
        tokenSessionRepository.save(session);

        return new LoginResponse(accessToken, refreshToken);
    }

    public LoginResponse refresh(String refreshTokenValue) {
        TokenSession session = tokenSessionRepository.findByRefreshTokenValue(refreshTokenValue)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (session.getIsRevoked() || session.getIsExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        Account account = session.getAccount();

        session.setIsExpired(true);
        tokenSessionRepository.save(session);

        String newAccessToken = jwtTokenProvider.generateAccessToken(account);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken();

        TokenSession newSession = new TokenSession();
        newSession.setRefreshTokenValue(newRefreshToken);
        newSession.setIsRevoked(false);
        newSession.setIsExpired(false);
        newSession.setAccount(account);
        tokenSessionRepository.save(newSession);

        return new LoginResponse(newAccessToken, newRefreshToken);
    }

    public void logout(String refreshTokenValue) {
        Account account = accountRepository.findByUsername(
                SecurityContextHolder.getContext().getAuthentication().getName()
        ).orElseThrow(() -> new RuntimeException("Account not found"));

        List<TokenSession> sessions = tokenSessionRepository
                .findByAccountAndIsRevokedFalseAndIsExpiredFalse(account);

        sessions.stream()
                .forEach(session -> {
                    session.setIsRevoked(true);
                    tokenSessionRepository.save(session);
                });
    }
}
