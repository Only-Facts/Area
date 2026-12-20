package com.area.catalogue;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.area.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;

class CatalogueIntegrationTest extends PostgresIntegrationTest {
  @Test
  void aboutJsonListsServicesInTheSubjectFormat() throws Exception {
    mvc.perform(get("/about.json").with(request -> {
      request.setRemoteAddr("192.0.2.1");
      return request;
    }))
      .andExpect(status().isOk())
      .andExpect(header().string("Cache-Control", containsString("no-store")))
      .andExpect(jsonPath("$.client.host").value("192.0.2.1"))
      .andExpect(jsonPath("$.server.current_time").isNumber())
      .andExpect(jsonPath("$.server.services[*].name")
        .value(hasItems("timer", "weather", "github", "discord", "email")))
      .andExpect(jsonPath("$.server.services[?(@.name == 'test')].actions[0].name").value("event"))
      .andExpect(jsonPath("$.server.services[?(@.name == 'test')].actions[0].fields").doesNotExist());
  }

  @Test
  void servicesEndpointExposesFieldsAndConnectionRequirements() throws Exception {
    mvc.perform(get("/api/v1/services"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.version").value(1))
      .andExpect(jsonPath("$.services[?(@.name == 'github')].credentialLabel").value("Personal access token"))
      .andExpect(jsonPath("$.services[?(@.name == 'timer')].actions[0].fields[0].type").value("NUMBER"));
  }

  @Test
  void swaggerDescribesPublicEndpointsAndBearerAuthentication() throws Exception {
    mvc.perform(get("/api/v1/openapi"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.info.version").value("v1"))
      .andExpect(jsonPath("$.paths['/about.json'].get").exists())
      .andExpect(jsonPath("$.paths['/api/v1/services'].get").exists())
      .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
      .andExpect(jsonPath("$.paths['/api/v1/account/me'].get.security[0].bearerAuth").isArray());
    mvc.perform(get("/swagger-ui.html"))
      .andExpect(status().is3xxRedirection())
      .andExpect(redirectedUrl("/swagger-ui/index.html"));
    mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
  }
}
