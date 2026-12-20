package com.area.connection.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConnectionRequest(@NotBlank @Size(max = 500) String secret) {
}
