package com.area.connection.persistence;

import com.area.connection.domain.Connection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface ConnectionRepository extends JpaRepository<Connection, UUID> {
  List<Connection> findByOwnerIdOrderByService(UUID ownerId);

  Optional<Connection> findByOwnerIdAndService(UUID ownerId, String service);

  boolean existsByOwnerIdAndService(UUID ownerId, String service);

  @Transactional
  long deleteByOwnerIdAndService(UUID ownerId, String service);
}
