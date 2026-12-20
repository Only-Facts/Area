package com.area.execution.api;

import com.area.execution.api.dto.ExecutionResponse;
import com.area.execution.application.ExecutionService;
import com.area.shared.api.ApiPaths;
import com.area.shared.security.JwtService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
class ExecutionController {
  private final ExecutionService executions;

  ExecutionController(ExecutionService executions) {
    this.executions = executions;
  }

  @GetMapping(ApiPaths.V1 + "/workflows/{id}/executions")
  List<ExecutionResponse> history(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
    return executions.history(JwtService.userId(jwt), id).stream().map(ExecutionResponse::from).toList();
  }
}
