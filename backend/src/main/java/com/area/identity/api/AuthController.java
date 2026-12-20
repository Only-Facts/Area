package com.area.identity.api;

import com.area.identity.api.dto.AuthProvidersResponse;
import com.area.identity.api.dto.CredentialsRequest;
import com.area.identity.api.dto.CsrfResponse;
import com.area.identity.api.dto.EmailRequest;
import com.area.identity.api.dto.LoginResponse;
import com.area.identity.api.dto.TokenRequest;
import com.area.identity.api.dto.UserResponse;
import com.area.identity.application.UserService;
import com.area.shared.api.ApiPaths;
import com.area.shared.security.JwtService;
import com.area.shared.security.SessionCookies;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.V1 + "/auth")
class AuthController {
  private final UserService users;
  private final JwtService jwtService;
  private final SessionCookies sessionCookies;
  private final AuthProvidersResponse providers;

  AuthController(
    UserService users,
    JwtService jwtService,
    SessionCookies sessionCookies,
    ObjectProvider<ClientRegistrationRepository> googleRegistrations,
    @Value("${security.github.client-id:}") String githubClientId
  ) {
    this.users = users;
    this.jwtService = jwtService;
    this.sessionCookies = sessionCookies;
    this.providers = new AuthProvidersResponse(googleRegistrations.getIfAvailable() != null, !githubClientId.isBlank());
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  UserResponse register(@Valid @RequestBody CredentialsRequest request) {
    return UserResponse.from(users.register(request.email(), request.password()));
  }

  @PostMapping("/verification-email")
  @ResponseStatus(HttpStatus.ACCEPTED)
  void resendVerification(@Valid @RequestBody EmailRequest request) {
    users.resendVerification(request.email());
  }

  @PostMapping("/verify-email")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void verifyEmail(@Valid @RequestBody TokenRequest request) {
    users.verifyEmail(request.token());
  }

  @PostMapping("/login")
  LoginResponse login(@Valid @RequestBody CredentialsRequest request) {
    var user = users.login(request.email(), request.password());
    return LoginResponse.bearer(jwtService.generateAccessToken(user.getId()));
  }

  @PostMapping("/session")
  UserResponse openSession(@Valid @RequestBody CredentialsRequest request, HttpServletResponse response) {
    var user = users.login(request.email(), request.password());
    sessionCookies.write(response, jwtService.generateAccessToken(user.getId()));
    return UserResponse.from(user);
  }

  @PostMapping("/session/oauth")
  UserResponse openOAuthSession(@Valid @RequestBody TokenRequest request, HttpServletResponse response) {
    var user = users.redeemLoginCode(request.token());
    sessionCookies.write(response, jwtService.generateAccessToken(user.getId()));
    return UserResponse.from(user);
  }

  @DeleteMapping("/session")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void closeSession(HttpServletResponse response) {
    sessionCookies.clear(response);
  }

  @GetMapping("/csrf")
  CsrfResponse csrf(CsrfToken token) {
    return new CsrfResponse(token.getHeaderName(), token.getToken());
  }

  @GetMapping("/providers")
  AuthProvidersResponse providers() {
    return providers;
  }
}
