package com.area.support;

import com.area.integration.domain.Field;
import com.area.integration.domain.Operation;
import com.area.integration.domain.PollResult;
import com.area.integration.domain.ReactionContext;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import com.area.integration.domain.TriggerEvent;
import com.area.integration.domain.exception.IntegrationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class FakeProviders {
  @Bean
  RecordingMailSender mailSender() {
    return new RecordingMailSender();
  }

  @Bean
  Fake fakeProvider() {
    return new Fake();
  }

  @Bean
  ServiceProvider secureProvider() {
    return new ServiceProvider() {
      @Override
      public ServiceDefinition definition() {
        return new ServiceDefinition("secure", "Secure", "Needs a credential", "Token", List.of(),
          List.of(new Operation("noop", "Do nothing", List.of(), List.of())));
      }

      @Override
      public void verifyCredential(String credential) {
        if (credential.equals("bad")) {
          throw new IntegrationException("rejected");
        }
      }

      @Override
      public Map<String, String> react(String reaction, Map<String, String> params, ReactionContext context) {
        return Map.of();
      }
    };
  }

  public static class Fake implements ServiceProvider {
    public final List<TriggerEvent> pending = new CopyOnWriteArrayList<>();
    public final List<String> messages = new CopyOnWriteArrayList<>();
    public volatile CountDownLatch reactionGate;

    @Override
    public ServiceDefinition definition() {
      return new ServiceDefinition("test", "Test", "Test service", null,
        List.of(new Operation("event", "Test event", List.of(Field.text("value", "Value")),
          List.of("title", "count"))),
        List.of(new Operation("record", "Record a message", List.of(Field.text("message", "Message")),
          List.of("id"))));
    }

    @Override
    public PollResult poll(String action, Map<String, String> params, String state, String credential) {
      var events = new ArrayList<>(pending);
      return new PollResult("polled", events);
    }

    @Override
    public Map<String, String> react(String reaction, Map<String, String> params, ReactionContext context) {
      awaitGate();
      String message = params.get("message");
      if (message.equals("fail")) {
        throw new IntegrationException("refused");
      }
      if (message.equals("timeout")) {
        throw new IntegrationException("Test did not respond", null, true);
      }
      messages.add(message + " -> " + context.ownerEmail());
      return Map.of("id", "result-" + messages.size());
    }

    public void reset() {
      pending.clear();
      messages.clear();
      reactionGate = null;
    }

    private void awaitGate() {
      var gate = reactionGate;
      if (gate == null) {
        return;
      }
      try {
        gate.await();
      } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();
      }
    }
  }
}
