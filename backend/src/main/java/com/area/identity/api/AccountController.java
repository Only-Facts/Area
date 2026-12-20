package com.area.identity.api;

import com.area.identity.api.dto.UserResponse;
import com.area.identity.application.UserService;
import com.area.shared.api.ApiPaths;
import com.area.shared.security.JwtService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.V1 + "/account")
@SecurityRequirement(name = "bearerAuth")
class AccountController {
  private final UserService users;

  AccountController(UserService users) {
    this.users = users;
  }

  @GetMapping("/me")
  UserResponse me(@AuthenticationPrincipal Jwt jwt) {
    return UserResponse.from(users.get(JwtService.userId(jwt)));
  }
}
