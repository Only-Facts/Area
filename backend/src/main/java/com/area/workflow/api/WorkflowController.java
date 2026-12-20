package com.area.workflow.api;

import com.area.shared.api.ApiPaths;
import com.area.shared.security.JwtService;
import com.area.workflow.api.dto.EnabledRequest;
import com.area.workflow.api.dto.WorkflowRequest;
import com.area.workflow.api.dto.WorkflowResponse;
import com.area.workflow.application.WorkflowService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.V1 + "/workflows")
@SecurityRequirement(name = "bearerAuth")
class WorkflowController {
  private final WorkflowService workflows;

  WorkflowController(WorkflowService workflows) {
    this.workflows = workflows;
  }

  @GetMapping
  List<WorkflowResponse> list(@AuthenticationPrincipal Jwt jwt) {
    return workflows.list(JwtService.userId(jwt)).stream().map(WorkflowResponse::from).toList();
  }

  @GetMapping("/{id}")
  WorkflowResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
    return WorkflowResponse.from(workflows.get(JwtService.userId(jwt), id));
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  WorkflowResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody WorkflowRequest request) {
    return WorkflowResponse.from(workflows.create(JwtService.userId(jwt), request.name(), request.enabled(),
      request.definition()));
  }

  @PutMapping("/{id}")
  WorkflowResponse update(
    @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
    @Valid @RequestBody WorkflowRequest request
  ) {
    return WorkflowResponse.from(workflows.update(JwtService.userId(jwt), id, request.name(), request.enabled(),
      request.definition()));
  }

  @PatchMapping("/{id}/enabled")
  WorkflowResponse changeEnabled(
    @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
    @Valid @RequestBody EnabledRequest request
  ) {
    return WorkflowResponse.from(workflows.changeEnabled(JwtService.userId(jwt), id, request.enabled()));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
    workflows.delete(JwtService.userId(jwt), id);
  }
}
