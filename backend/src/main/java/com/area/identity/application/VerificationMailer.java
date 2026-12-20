package com.area.identity.application;

import com.area.identity.domain.exception.MailUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class VerificationMailer {
  private final JavaMailSender mailSender;
  private final String from;
  private final String webUrl;

  public VerificationMailer(
    JavaMailSender mailSender,
    @Value("${area.mail-from}") String from,
    @Value("${area.web-url}") String webUrl
  ) {
    this.mailSender = mailSender;
    this.from = from;
    this.webUrl = webUrl;
  }

  public void sendVerification(String email, String token) {
    String link = UriComponentsBuilder.fromUriString(webUrl).path("/verify-email")
      .queryParam("token", token).build().toUriString();
    var message = new SimpleMailMessage();
    message.setFrom(from);
    message.setTo(email);
    message.setSubject("Confirm your AREA account");
    message.setText("Confirm your email address to start using AREA:\n\n" + link
      + "\n\nThis link expires in 24 hours and works once.");
    try {
      mailSender.send(message);
    } catch (MailException exception) {
      throw new MailUnavailableException();
    }
  }
}
