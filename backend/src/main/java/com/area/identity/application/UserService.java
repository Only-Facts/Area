package com.area.identity.application;

import com.area.identity.domain.TokenPurpose;
import com.area.identity.domain.User;
import com.area.identity.domain.exception.EmailAlreadyUsedException;
import com.area.identity.domain.exception.EmailNotVerifiedException;
import com.area.identity.domain.exception.InvalidCredentialsException;
import com.area.identity.domain.exception.InvalidPasswordException;
import com.area.identity.domain.exception.InvalidTokenException;
import com.area.identity.domain.exception.UserNotFoundException;
import com.area.identity.persistence.UserRepository;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
  private static final int BCRYPT_MAX_BYTES = 72;
  private static final Duration VERIFICATION_LIFETIME = Duration.ofHours(24);
  private static final Duration LOGIN_CODE_LIFETIME = Duration.ofMinutes(2);
  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;
  private final OneTimeTokenService tokens;
  private final VerificationMailer mailer;

  public UserService(
    UserRepository users,
    PasswordEncoder passwordEncoder,
    OneTimeTokenService tokens,
    VerificationMailer mailer
  ) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
    this.tokens = tokens;
    this.mailer = mailer;
  }

  @Transactional
  public User register(String email, String password) {
    if (tooLong(password)) {
      throw new InvalidPasswordException();
    }
    String normalizedEmail = normalize(email);
    if (users.existsByEmail(normalizedEmail)) {
      throw new EmailAlreadyUsedException();
    }
    User user = users.save(new User(normalizedEmail, passwordEncoder.encode(password)));
    sendVerification(user);
    return user;
  }

  @Transactional
  public void resendVerification(String email) {
    users.findByEmail(normalize(email))
      .filter(user -> !user.isEmailVerified())
      .ifPresent(this::sendVerification);
  }

  @Transactional
  public void verifyEmail(String token) {
    UUID userId = tokens.consume(token, TokenPurpose.EMAIL_VERIFICATION).orElseThrow(InvalidTokenException::new);
    get(userId).verifyEmail();
  }

  @Transactional(readOnly = true)
  public User login(String email, String password) {
    if (tooLong(password)) {
      throw new InvalidCredentialsException();
    }
    User user = users.findByEmail(normalize(email)).orElseThrow(InvalidCredentialsException::new);
    if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
      throw new InvalidCredentialsException();
    }
    if (!user.isEmailVerified()) {
      throw new EmailNotVerifiedException();
    }
    return user;
  }

  @Transactional
  public String loginWithGoogle(String subject, String email, boolean emailVerified) {
    if (!emailVerified) {
      throw new EmailNotVerifiedException();
    }
    String normalizedEmail = normalize(email);
    User user = users.findByGoogleSubject(subject)
      .or(() -> users.findByEmail(normalizedEmail).map(existing -> link(existing, subject)))
      .orElseGet(() -> users.save(User.fromGoogle(normalizedEmail, subject)));
    return tokens.issue(user.getId(), TokenPurpose.LOGIN_CODE, LOGIN_CODE_LIFETIME);
  }

  @Transactional
  public User redeemLoginCode(String code) {
    return get(tokens.consume(code, TokenPurpose.LOGIN_CODE).orElseThrow(InvalidTokenException::new));
  }

  @Transactional(readOnly = true)
  public User get(UUID id) {
    return users.findById(id).orElseThrow(UserNotFoundException::new);
  }

  private void sendVerification(User user) {
    mailer.sendVerification(user.getEmail(),
      tokens.issue(user.getId(), TokenPurpose.EMAIL_VERIFICATION, VERIFICATION_LIFETIME));
  }

  private static User link(User user, String subject) {
    user.linkGoogle(subject);
    return user;
  }

  private static boolean tooLong(String password) {
    return password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES;
  }

  private static String normalize(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }
}
