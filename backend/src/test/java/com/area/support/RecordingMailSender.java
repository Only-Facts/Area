package com.area.support;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

public class RecordingMailSender extends JavaMailSenderImpl {
  private static final Pattern TOKEN = Pattern.compile("token=([\\w-]+)");
  public final List<SimpleMailMessage> sent = new CopyOnWriteArrayList<>();

  @Override
  public void send(SimpleMailMessage... messages) {
    sent.addAll(List.of(messages));
  }

  @Override
  public void testConnection() {
  }

  public String lastToken() {
    var matcher = TOKEN.matcher(sent.getLast().getText());
    if (!matcher.find()) {
      throw new AssertionError("No token in the last email");
    }
    return matcher.group(1);
  }
}
