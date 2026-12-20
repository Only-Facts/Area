package com.area.integration.application;

import com.area.integration.domain.Field;
import com.area.integration.domain.Operation;
import com.area.integration.domain.ReactionContext;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import com.area.integration.domain.exception.IntegrationException;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
class EmailProvider implements ServiceProvider {
  private static final ServiceDefinition DEFINITION = new ServiceDefinition(
    "email", "Email", "Send emails to your account address", null,
    List.of(),
    List.of(new Operation("send_email", "Send me an email",
      List.of(Field.text("subject", "Subject"), Field.textarea("body", "Body", true)), List.of())));

  private final JavaMailSender mailSender;
  private final String from;

  EmailProvider(JavaMailSender mailSender, @Value("${area.mail-from}") String from) {
    this.mailSender = mailSender;
    this.from = from;
  }

  @Override
  public ServiceDefinition definition() {
    return DEFINITION;
  }

  @Override
  public Map<String, String> react(String reaction, Map<String, String> params, ReactionContext context) {
    var message = new SimpleMailMessage();
    message.setFrom(from);
    message.setTo(context.ownerEmail());
    message.setSubject(params.get("subject").replaceAll("[\\r\\n]+", " "));
    message.setText(params.get("body"));
    try {
      mailSender.send(message);
      return Map.of();
    } catch (MailException exception) {
      throw new IntegrationException("Email could not be sent", exception);
    }
  }
}
