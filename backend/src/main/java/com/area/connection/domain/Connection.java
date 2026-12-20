package com.area.connection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "connections")
public class Connection {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "owner_id", nullable = false)
  private UUID ownerId;

  @Column(nullable = false)
  private String service;

  @Column(name = "encrypted_secret", nullable = false)
  private String encryptedSecret;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected Connection() {
  }

  public Connection(UUID ownerId, String service, String encryptedSecret) {
    this.ownerId = ownerId;
    this.service = service;
    this.encryptedSecret = encryptedSecret;
    this.createdAt = Instant.now();
  }

  public void replaceSecret(String encryptedSecret) {
    this.encryptedSecret = encryptedSecret;
    this.createdAt = Instant.now();
  }

  public String getService() {
    return service;
  }

  public String getEncryptedSecret() {
    return encryptedSecret;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
