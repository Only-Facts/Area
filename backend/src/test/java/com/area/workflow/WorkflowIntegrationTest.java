package com.area.workflow;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.area.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

class WorkflowIntegrationTest extends PostgresIntegrationTest {
  static final String VALID = """
    {"name":" Mail me ","enabled":true,
    "action":{"service":"timer","operation":"interval","params":{"minutes":"10"}},
    "reactions":[{"id":"mail","service":"email","operation":"send_email",
      "params":{"subject":"Tick","body":"At {{time}}"}}]}
    """;
  static final String CONDITIONAL = """
    {"name":"Triage","enabled":true,
    "action":{"service":"test","operation":"event","params":{"value":"x"}},
    "reactions":[{"id":"notify","service":"test","operation":"record","params":{"message":"New {{title}}"}}],
    "condition":{"left":"{{title}}","operator":"CONTAINS","right":"URGENT",
      "whenTrue":[{"id":"escalate","service":"test","operation":"record",
        "params":{"message":"Escalate {{notify.id}}"}}],
      "whenFalse":[{"id":"standard","service":"test","operation":"record",
        "params":{"message":"Later {{title}}"}}]}}
    """;

  @Test
  void createsListsUpdatesAndDeletesOwnedWorkflows() throws Exception {
    var created = post(VALID)
      .andExpect(status().isCreated())
      .andExpect(jsonPath("$.name").value("Mail me"))
      .andExpect(jsonPath("$.action.params.minutes").value("10"))
      .andExpect(jsonPath("$.reactions[0].params.body").value("At {{time}}"))
      .andExpect(jsonPath("$.condition").doesNotExist())
      .andReturn().getResponse().getContentAsString();
    var id = json.readTree(created).get("id").asString();

    mvc.perform(get("/api/v1/workflows").header("Authorization", token))
      .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
    mvc.perform(put("/api/v1/workflows/" + id).header("Authorization", token)
      .contentType("application/json").content(VALID.replace("\"enabled\":true", "\"enabled\":false")))
      .andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(false));
    mvc.perform(patch("/api/v1/workflows/" + id + "/enabled").header("Authorization", token)
      .contentType("application/json").content("{\"enabled\":true}"))
      .andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(true));

    var other = bearer(createUser("other@example.com"));
    mvc.perform(get("/api/v1/workflows/" + id).header("Authorization", other))
      .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("WORKFLOW_NOT_FOUND"));
    mvc.perform(patch("/api/v1/workflows/" + id + "/enabled").header("Authorization", other)
      .contentType("application/json").content("{\"enabled\":false}"))
      .andExpect(status().isNotFound());
    mvc.perform(delete("/api/v1/workflows/" + id).header("Authorization", other)).andExpect(status().isNotFound());
    mvc.perform(get("/api/v1/workflows").header("Authorization", other)).andExpect(jsonPath("$.length()").value(0));

    mvc.perform(delete("/api/v1/workflows/" + id).header("Authorization", token)).andExpect(status().isNoContent());
    mvc.perform(get("/api/v1/workflows/" + id).header("Authorization", token)).andExpect(status().isNotFound());
  }

  @Test
  void savesConditionalWorkflowsWithBranches() throws Exception {
    post(CONDITIONAL)
      .andExpect(status().isCreated())
      .andExpect(jsonPath("$.condition.operator").value("CONTAINS"))
      .andExpect(jsonPath("$.condition.whenTrue[0].id").value("escalate"))
      .andExpect(jsonPath("$.condition.whenFalse[0].id").value("standard"));
    post(CONDITIONAL.replace("\"reactions\":[{\"id\":\"notify\",\"service\":\"test\",\"operation\":\"record\","
      + "\"params\":{\"message\":\"New {{title}}\"}}]", "\"reactions\":[]")
      .replace("Escalate {{notify.id}}", "Escalate"))
      .andExpect(status().isCreated());
  }

  @Test
  void rejectsInvalidConditions() throws Exception {
    expectInvalid(CONDITIONAL.replace("\"left\":\"{{title}}\"", "\"left\":\"title\""));
    expectInvalid(CONDITIONAL.replace("\"left\":\"{{title}}\"", "\"left\":\"{{unknown}}\""));
    expectInvalid(CONDITIONAL.replace("\"operator\":\"CONTAINS\"", "\"operator\":\"GREATER_THAN\""));
    expectInvalid(CONDITIONAL.replace("\"operator\":\"CONTAINS\"", "\"operator\":\"EXISTS\""));
    expectInvalid(CONDITIONAL.replace("\"right\":\"URGENT\"", "\"right\":\"{{title}}\""));
    expectInvalid(CONDITIONAL.replaceAll("(?s)\"whenFalse\":\\[.*]}}", "\"whenFalse\":[]}}"));
    expectInvalid(CONDITIONAL.replace("\"id\":\"standard\"", "\"id\":\"escalate\""));
    post(CONDITIONAL.replace("\"operator\":\"CONTAINS\"", "\"operator\":\"SHELL\""))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
  }

  @Test
  void rejectsUnknownForwardAndCrossBranchVariables() throws Exception {
    expectInvalid(VALID.replace("At {{time}}", "At {{missing}}"));
    expectInvalid(VALID.replace("At {{time}}", "At {{time"));
    expectInvalid(VALID.replace("At {{time}}", "At {{ System.exit(0) }}"));
    expectInvalid(CONDITIONAL.replace("New {{title}}", "New {{notify.id}}"));
    expectInvalid(CONDITIONAL.replace("Later {{title}}", "Later {{escalate.id}}"));
    expectInvalid(CONDITIONAL.replace("Escalate {{notify.id}}", "Escalate {{notify.unknown}}"));
    expectInvalid(VALID.replace("\"id\":\"mail\",", ""));
    expectInvalid(VALID.replace("\"id\":\"mail\"", "\"id\":\"Bad Id\""));
  }

  @Test
  void rejectsInvalidStepsAndMissingConnections() throws Exception {
    post(VALID.replace("\"10\"", "\"0\""))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_STEP"));
    post(VALID.replace("\"interval\"", "\"send_email\""))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_STEP"));
    String locked = "\"reactions\":[{\"id\":\"lock\",\"service\":\"secure\",\"operation\":\"noop\"},";
    post(VALID.replace("\"reactions\":[", locked))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("CONNECTION_REQUIRED"));
    expectInvalid(VALID.replaceAll("(?s)\"reactions\":\\[.*]", "\"reactions\":[]"));
    post(VALID.replace("\"body\":\"At {{time}}\"", "\"body\":null"))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    mvc.perform(MockMvcRequestBuilders.post("/api/v1/workflows")
      .contentType("application/json").content(VALID))
      .andExpect(status().isUnauthorized());
  }

  private void expectInvalid(String body) throws Exception {
    post(body).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_WORKFLOW"));
  }

  private ResultActions post(String body) throws Exception {
    return mvc.perform(MockMvcRequestBuilders.post("/api/v1/workflows")
      .header("Authorization", token).contentType("application/json").content(body));
  }
}
