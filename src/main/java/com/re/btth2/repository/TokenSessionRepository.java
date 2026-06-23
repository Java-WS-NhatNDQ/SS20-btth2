package com.re.btth2.repository;

import com.re.btth2.entity.Account;
import com.re.btth2.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    List<TokenSession> findByAccountAndIsRevokedFalseAndIsExpiredFalse(Account account);
    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);
}
