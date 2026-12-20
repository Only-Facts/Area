package com.area.catalogue.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AboutResponse(int version, Client client, Server server) {
  public record Client(String host) {
  }

  public record Server(@JsonProperty("current_time") long currentTime, List<Service> services) {
  }

  public record Service(String name, List<Operation> actions, List<Operation> reactions) {
  }

  public record Operation(String name, String description) {
  }
}
