package com.area.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(name = "password_hash")
  private String passwordHash;

  @Column(name = "email_verified_at")
  private Instant emailVerifiedAt;

  @Column(name = "google_subject", unique = true)
  private String googleSubject;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected User() {
  }

  public User(String email, String passwordHash) {
    this.email = email;
    this.passwordHash = passwordHash;
    this.createdAt = Instant.now();
  }

  public static User fromGoogle(String email, String googleSubject) {
    User user = new User(email, null);
    user.linkGoogle(googleSubject);
    return user;
  }

  public void verifyEmail() {
    if (emailVerifiedAt == null) {
      emailVerifiedAt = Instant.now();
    }
  }

  public void linkGoogle(String subject) {
    if (!isEmailVerified()) {
      passwordHash = null;
    }
    this.googleSubject = subject;
    verifyEmail();
  }

  public boolean isEmailVerified() {
    return emailVerifiedAt != null;
  }

  public UUID getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public String getGoogleSubject() {
    return googleSubject;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
