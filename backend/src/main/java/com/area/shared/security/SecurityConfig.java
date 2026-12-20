package com.area.shared.security;

import com.area.identity.api.GoogleLoginHandler;
import com.area.shared.api.ApiPaths;
import com.area.shared.exception.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
  private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

  @Bean
  public SecurityFilterChain securityFilterChain(
    HttpSecurity http,
    ObjectMapper json,
    SessionCookies sessionCookies,
    GoogleLoginHandler googleLoginHandler,
    ObjectProvider<ClientRegistrationRepository> googleRegistrations
  ) throws Exception {
    AuthenticationEntryPoint unauthorized = (request, response, exception) -> {
      response.setHeader("WWW-Authenticate", "Bearer");
      var error = ApiError.of("UNAUTHORIZED", "Authentication required");
      writeError(response, json, HttpServletResponse.SC_UNAUTHORIZED, error);
    };
    AccessDeniedHandler forbidden = (request, response, exception) -> writeError(response, json,
      HttpServletResponse.SC_FORBIDDEN, ApiError.of("FORBIDDEN", "Access denied"));
    var csrfTokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
    csrfTokens.setCookieCustomizer(cookie -> cookie.secure(sessionCookies.isSecure()).sameSite("Lax"));

    http
      .cors(Customizer.withDefaults())
      .csrf(csrf -> csrf
        .csrfTokenRepository(csrfTokens)
        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
        .requireCsrfProtectionMatcher(SecurityConfig::requiresCsrf))
      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/auth/register", ApiPaths.V1 + "/auth/login",
          ApiPaths.V1 + "/auth/session", ApiPaths.V1 + "/auth/session/oauth", ApiPaths.V1 + "/auth/verify-email",
          ApiPaths.V1 + "/auth/verification-email")
        .permitAll()
        .requestMatchers(HttpMethod.DELETE, ApiPaths.V1 + "/auth/session").permitAll()
        .requestMatchers(HttpMethod.GET, "/actuator/health", "/about.json", ApiPaths.V1 + "/services",
          ApiPaths.V1 + "/auth/csrf", ApiPaths.V1 + "/auth/providers",
          ApiPaths.V1 + "/connections/github/oauth/callback", "/oauth2/authorization/**", "/login/oauth2/code/**",
          ApiPaths.V1 + "/openapi", ApiPaths.V1 + "/openapi.yaml", ApiPaths.V1 + "/openapi/swagger-config",
          "/swagger-ui.html", "/swagger-ui/**")
        .permitAll()
        .anyRequest().authenticated())
      .addFilterAfter(new SessionCookieFilter(), CsrfFilter.class)
      .exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized).accessDeniedHandler(forbidden))
      .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults())
        .authenticationEntryPoint(unauthorized).accessDeniedHandler(forbidden));
    if (googleRegistrations.getIfAvailable() != null) {
      http.oauth2Login(login -> login.successHandler(googleLoginHandler).failureHandler(googleLoginHandler));
    }
    return http.build();
  }

  @Bean
  public UrlBasedCorsConfigurationSource corsConfigurationSource(
    @Value("${security.cors.allowed-origins:}") List<String> allowedOrigins
  ) {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(allowedOrigins);
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-XSRF-TOKEN"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", configuration);
    source.registerCorsConfiguration("/about.json", configuration);
    return source;
  }

  private static boolean requiresCsrf(HttpServletRequest request) {
    if (SAFE_METHODS.contains(request.getMethod())) {
      return false;
    }
    return SessionCookies.hasSession(request) || request.getRequestURI().startsWith(ApiPaths.V1 + "/auth/session");
  }

  private static void writeError(HttpServletResponse response, ObjectMapper json, int status, ApiError error)
    throws IOException {
    response.setStatus(status);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    json.writeValue(response.getOutputStream(), error);
  }
}
