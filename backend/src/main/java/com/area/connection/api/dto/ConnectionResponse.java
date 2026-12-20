package com.area.connection.api.dto;

import com.area.connection.domain.Connection;
import java.time.Instant;

public record ConnectionResponse(String service, Instant connectedAt) {
  public static ConnectionResponse from(Connection connection) {
    return new ConnectionResponse(connection.getService(), connection.getCreatedAt());
  }
}
