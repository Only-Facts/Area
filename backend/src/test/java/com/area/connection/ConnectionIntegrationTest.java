package com.area.connection;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.area.connection.application.ConnectionService;
import com.area.connection.persistence.ConnectionRepository;
import com.area.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ConnectionIntegrationTest extends PostgresIntegrationTest {
  @Autowired
  ConnectionRepository repository;
  @Autowired
  ConnectionService connections;

  @Test
  void connectsListsAndDisconnectsWithEncryptedStorage() throws Exception {
    mvc.perform(put("/api/v1/connections/secure").header("Authorization", token)
      .contentType("application/json").content("{\"secret\":\" s3cret-token \"}"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.service").value("secure"))
      .andExpect(jsonPath("$.secret").doesNotExist());
    var stored = repository.findByOwnerIdAndService(owner.getId(), "secure").orElseThrow();
    assertFalse(stored.getEncryptedSecret().contains("s3cret"));
    assertTrue(connections.credential(owner.getId(), "secure").orElseThrow().equals("s3cret-token"));

    mvc.perform(get("/api/v1/connections").header("Authorization", token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[0].service").value("secure"));
    var other = bearer(createUser("other@example.com"));
    mvc.perform(get("/api/v1/connections").header("Authorization", other))
      .andExpect(jsonPath("$.length()").value(0));
    mvc.perform(delete("/api/v1/connections/secure").header("Authorization", other))
      .andExpect(status().isNotFound());

    mvc.perform(delete("/api/v1/connections/secure").header("Authorization", token))
      .andExpect(status().isNoContent());
    mvc.perform(delete("/api/v1/connections/secure").header("Authorization", token))
      .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CONNECTION_NOT_FOUND"));
  }

  @Test
  void rejectsBadCredentialsAndServicesWithoutConnections() throws Exception {
    mvc.perform(put("/api/v1/connections/secure").header("Authorization", token)
      .contentType("application/json").content("{\"secret\":\"bad\"}"))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("CREDENTIAL_REJECTED"));
    mvc.perform(put("/api/v1/connections/timer").header("Authorization", token)
      .contentType("application/json").content("{\"secret\":\"x\"}"))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("CONNECTION_NOT_SUPPORTED"));
    mvc.perform(put("/api/v1/connections/unknown").header("Authorization", token)
      .contentType("application/json").content("{\"secret\":\"x\"}"))
      .andExpect(status().isBadRequest());
    mvc.perform(get("/api/v1/connections")).andExpect(status().isUnauthorized());
  }
}
