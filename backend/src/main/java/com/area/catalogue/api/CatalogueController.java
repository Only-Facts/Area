package com.area.catalogue.api;

import com.area.catalogue.api.dto.AboutResponse;
import com.area.catalogue.api.dto.CatalogueResponse;
import com.area.catalogue.application.ServiceCatalogue;
import com.area.integration.domain.Operation;
import com.area.shared.api.ApiPaths;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CatalogueController {
  private static final int CATALOGUE_VERSION = 1;
  private final ServiceCatalogue catalogue;

  CatalogueController(ServiceCatalogue catalogue) {
    this.catalogue = catalogue;
  }

  @GetMapping("/about.json")
  ResponseEntity<AboutResponse> about(HttpServletRequest request) {
    var services = catalogue.definitions().stream()
      .map(service -> new AboutResponse.Service(
        service.name(), summary(service.actions()), summary(service.reactions())))
      .toList();
    var server = new AboutResponse.Server(Instant.now().getEpochSecond(), services);
    return ResponseEntity.ok().cacheControl(CacheControl.noStore())
      .body(new AboutResponse(CATALOGUE_VERSION, new AboutResponse.Client(request.getRemoteAddr()), server));
  }

  @GetMapping(ApiPaths.V1 + "/services")
  CatalogueResponse services() {
    return new CatalogueResponse(CATALOGUE_VERSION, catalogue.definitions());
  }

  private static List<AboutResponse.Operation> summary(List<Operation> operations) {
    return operations.stream()
      .map(operation -> new AboutResponse.Operation(operation.name(), operation.description()))
      .toList();
  }
}
