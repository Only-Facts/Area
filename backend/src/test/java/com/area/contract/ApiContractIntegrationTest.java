package com.area.contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.area.support.PostgresIntegrationTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ApiContractIntegrationTest extends PostgresIntegrationTest {
  private static final Pattern CLIENT_CALL = Pattern.compile("(?:api|request)(?:<[^>]*>)?\\(\\s*[`'](/[^`']+)[`']");
  private static final Pattern PARAMETER = Pattern.compile("\\$\\{[^}]+}|\\{[^}]+}");

  @Test
  void openApiDocumentsEveryEndpointUsedByWebAndMobile() throws Exception {
    var spec = json.readTree(mvc.perform(get("/api/v1/openapi")).andReturn().getResponse().getContentAsString());
    Set<String> documented = spec.get("paths").properties().stream()
      .map(Map.Entry::getKey)
      .map(ApiContractIntegrationTest::normalize)
      .collect(Collectors.toSet());

    Set<String> used = new TreeSet<>();
    used.addAll(clientPaths(Path.of("..", "web", "src", "api")));
    used.addAll(clientPaths(Path.of("..", "mobile", "src", "api")));

    assertTrue(used.size() > 10, "Client API modules were not found");
    assertEquals(Set.of(), used.stream().filter(path -> !documented.contains(path))
      .collect(Collectors.toCollection(TreeSet::new)));
  }

  private static Set<String> clientPaths(Path directory) throws IOException {
    assertTrue(Files.isDirectory(directory), directory + " is missing");
    try (Stream<Path> files = Files.list(directory)) {
      return files.filter(file -> file.toString().endsWith(".ts"))
        .flatMap(ApiContractIntegrationTest::calls)
        .map(path -> normalize("/api/v1" + path))
        .collect(Collectors.toSet());
    }
  }

  private static Stream<String> calls(Path file) {
    try {
      return CLIENT_CALL.matcher(Files.readString(file)).results().map(match -> match.group(1));
    } catch (IOException exception) {
      throw new IllegalStateException(exception);
    }
  }

  private static String normalize(String path) {
    return PARAMETER.matcher(path).replaceAll("{}");
  }
}
