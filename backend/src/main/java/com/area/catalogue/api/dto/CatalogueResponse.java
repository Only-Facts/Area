package com.area.catalogue.api.dto;

import com.area.integration.domain.ServiceDefinition;
import java.util.List;

public record CatalogueResponse(int version, List<ServiceDefinition> services) {
}
