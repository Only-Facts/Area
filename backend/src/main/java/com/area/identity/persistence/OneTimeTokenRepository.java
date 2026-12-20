package com.area.identity.persistence;

import com.area.identity.domain.OneTimeToken;
import com.area.identity.domain.TokenPurpose;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface OneTimeTokenRepository extends JpaRepository<OneTimeToken, UUID> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<OneTimeToken> findForUpdateByTokenHashAndPurpose(String tokenHash, TokenPurpose purpose);
}
