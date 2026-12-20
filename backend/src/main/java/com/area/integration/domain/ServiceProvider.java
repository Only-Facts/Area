package com.area.integration.domain;

import com.area.integration.domain.exception.IntegrationException;
import java.util.Map;

public interface ServiceProvider {
  ServiceDefinition definition();

  default void verifyCredential(String credential) {
  }

  default PollResult poll(String action, Map<String, String> params, String state, String credential) {
    throw new IntegrationException("Unsupported action " + action);
  }

  default Map<String, String> react(String reaction, Map<String, String> params, ReactionContext context) {
    throw new IntegrationException("Unsupported reaction " + reaction);
  }
}
