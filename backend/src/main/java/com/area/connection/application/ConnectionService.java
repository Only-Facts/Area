package com.area.connection.application;

import com.area.catalogue.application.ServiceCatalogue;
import com.area.connection.domain.Connection;
import com.area.connection.domain.exception.ConnectionNotFoundException;
import com.area.connection.domain.exception.CredentialRejectedException;
import com.area.connection.domain.exception.UnsupportedConnectionException;
import com.area.connection.persistence.ConnectionRepository;
import com.area.integration.domain.exception.IntegrationException;
import com.area.shared.security.SecretCipher;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ConnectionService {
  private final ConnectionRepository connections;
  private final ServiceCatalogue catalogue;
  private final SecretCipher cipher;

  public ConnectionService(ConnectionRepository connections, ServiceCatalogue catalogue, SecretCipher cipher) {
    this.connections = connections;
    this.catalogue = catalogue;
    this.cipher = cipher;
  }

  public List<Connection> list(UUID ownerId) {
    return connections.findByOwnerIdOrderByService(ownerId);
  }

  public Connection connect(UUID ownerId, String service, String secret) {
    var provider = catalogue.provider(service)
      .filter(candidate -> candidate.definition().requiresConnection())
      .orElseThrow(() -> new UnsupportedConnectionException(service));
    String credential = secret.trim();
    try {
      provider.verifyCredential(credential);
    } catch (IntegrationException exception) {
      throw new CredentialRejectedException(provider.definition().displayName() + " rejected the credential");
    }
    String encrypted = cipher.encrypt(credential);
    var connection = connections.findByOwnerIdAndService(ownerId, service)
      .map(existing -> {
        existing.replaceSecret(encrypted);
        return existing;
      })
      .orElseGet(() -> new Connection(ownerId, service, encrypted));
    return connections.save(connection);
  }

  public void disconnect(UUID ownerId, String service) {
    if (connections.deleteByOwnerIdAndService(ownerId, service) == 0) {
      throw new ConnectionNotFoundException();
    }
  }

  public boolean isConnected(UUID ownerId, String service) {
    return connections.existsByOwnerIdAndService(ownerId, service);
  }

  public Optional<String> credential(UUID ownerId, String service) {
    return connections.findByOwnerIdAndService(ownerId, service)
      .map(connection -> cipher.decrypt(connection.getEncryptedSecret()));
  }
}
