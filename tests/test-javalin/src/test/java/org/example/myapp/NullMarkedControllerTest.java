package org.example.myapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.myapp.web.NullMarkedClassDTO;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NullMarkedControllerTest {
  @Test
  public void testClass() throws IOException {
    ObjectMapper mapper = new ObjectMapper();
    try (InputStream openapiFile = NullMarkedClassDTO.class.getResourceAsStream("/public/openapi.json")) {
      JsonNode root = mapper.readTree(openapiFile);

      JsonNode schemas = root.path("components").path("schemas");

      JsonNode nullMarkedClassDTO = schemas.get("NullMarkedClassDTO");
      assertEquals("[\"enum1\",\"map1\",\"map2\",\"map3\",\"set1\",\"set2\",\"string1\",\"stringArray1\",\"stringArray2\"]", nullMarkedClassDTO.get("required").toString());

      JsonNode properties = nullMarkedClassDTO.get("properties");
      assertType(properties.get("string1"), "string");
      assertType(properties.get("string2"), "string", "null");

      assertType(properties.get("stringArray1"), "array");
      assertType(properties.get("stringArray1").get("items"), "string");
      assertType(properties.get("stringArray2"), "array");
      assertType(properties.get("stringArray2").get("items"), "string", "null");

      assertType(properties.get("set1"), "array");
      assertType(properties.get("set1").get("items"), "string");
      assertType(properties.get("set2"), "array");
      assertType(properties.get("set2").get("items"), "string", "null");
      assertType(properties.get("set3"), "array", "null");
      assertType(properties.get("set3").get("items"), "string");

      assertType(properties.get("map1"), "object");
      assertType(properties.get("map1").get("additionalProperties"), "string");
      assertType(properties.get("map2"), "object");
      assertType(properties.get("map2").get("additionalProperties"), "string");
      assertType(properties.get("map3"), "object");
      assertType(properties.get("map3").get("additionalProperties"), "string", "null");
      assertType(properties.get("map4"), "object", "null");
      assertType(properties.get("map4").get("additionalProperties"), "string");

      assertObject(properties.get("enum1"), "#/components/schemas/EnumExample", false);
      assertObject(properties.get("enum2"), "#/components/schemas/EnumExample", true);
    }
  }

  @Test
  public void testRecord() throws IOException {
    ObjectMapper mapper = new ObjectMapper();
    try (InputStream openapiFile = NullMarkedClassDTO.class.getResourceAsStream("/public/openapi.json")) {
      JsonNode root = mapper.readTree(openapiFile);

      JsonNode schemas = root.path("components").path("schemas");

      JsonNode nullMarkedRecordDTO = schemas.get("NullMarkedRecordDTO");
      assertEquals("[\"notNullable\"]", nullMarkedRecordDTO.get("required").toString());
      assertType(nullMarkedRecordDTO.get("properties").get("notNullable"), "string");
      assertType(nullMarkedRecordDTO.get("properties").get("nullable"), "string", "null");
    }
  }

  @Test
  public void testNullableReturn() throws IOException {
    ObjectMapper mapper = new ObjectMapper();
    try (InputStream openapiFile = NullMarkedClassDTO.class.getResourceAsStream("/public/openapi.json")) {
      JsonNode paths = mapper.readTree(openapiFile).path("paths");

      JsonNode responses = paths.path("/nullmarked/nullable").path("get").path("responses");
      assertNonNullDTOContent(responses.get("200"));
      assertEquals("No content", responses.get("204").get("description").asText());
      assertTrue(responses.get("204").path("content").isMissingNode());

      JsonNode responses204 = paths.path("/nullmarked/nullable204").path("get").path("responses");
      assertNonNullDTOContent(responses204.get("200"));
      assertEquals("if no data is found", responses204.get("204").get("description").asText());
      assertTrue(responses204.get("204").path("content").isMissingNode());
    }
  }

  private static void assertNonNullDTOContent(JsonNode response) {
    assertNotNull(response);
    JsonNode schema = response.path("content").path("application/json").path("schema");
    assertEquals("#/components/schemas/NonNullDTO", schema.path("$ref").asText());
    assertTrue(schema.path("anyOf").isMissingNode());
  }

  private static void assertType(JsonNode schema, String... expectedTypes) {
    JsonNode type = schema.get("type");
    if (expectedTypes.length == 1) {
      assertEquals(expectedTypes[0], type.asText());
      return;
    }
    List<String> actualTypes = new ArrayList<>();
    type.forEach(typeNode -> actualTypes.add(typeNode.asText()));
    assertEquals(Arrays.asList(expectedTypes), actualTypes);
  }

  private static void assertObject(JsonNode schema, String object, boolean nullable) {
    if (nullable) {
      var anyOf = schema.get("anyOf");

      JsonNode firstItem = anyOf.get(0);
      assertEquals(object,firstItem.get("$ref").asText());

      JsonNode secondItem = anyOf.get(1);
      assertEquals("null", secondItem.get("type").asText());
    }
    else {
      assertEquals(object, schema.get("$ref").asText());
    }
  }
}
