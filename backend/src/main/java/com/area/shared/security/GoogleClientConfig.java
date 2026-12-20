package com.area.shared.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;

@Configuration
@ConditionalOnExpression("!'${security.google.client-id:}'.isBlank()")
class GoogleClientConfig {
  @Bean
  ClientRegistrationRepository googleRegistrations(
    @Value("${security.google.client-id}") String clientId,
    @Value("${security.google.client-secret}") String clientSecret
  ) {
    return new InMemoryClientRegistrationRepository(CommonOAuth2Provider.GOOGLE.getBuilder("google")
      .clientId(clientId)
      .clientSecret(clientSecret)
      .scope("openid", "email")
      .build());
  }
}
