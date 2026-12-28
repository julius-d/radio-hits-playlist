package com.github.juliusd.radiohitsplaylist.source.bundesmux;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/** Utility class for extracting JSON from JavaScript-wrapped Bundesmux API responses. */
public class BundesmuxResponseExtractor {

  private static final Pattern SUCCESS_OBJECT_PATTERN =
      Pattern.compile("\\$R\\[0\\]=\\{success:.*");

  private static final Pattern LENGTH_PREFIX_PATTERN = Pattern.compile("^;0x[0-9a-fA-F]+;");
  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  // Constants of the serializer: 0=null, 1=undefined, 2=true, 3=false
  private static JsonNode convertNode(JsonNode node) {
    JsonNodeFactory f = JsonNodeFactory.instance;
    int type = node.path("t").asInt(-1);
    JsonNode s = node.get("s");
    switch (type) {
      case 0, 1:
        return s;
      case 2:
        return switch (s.asInt()) {
          case 0, 1 -> f.nullNode();
          case 2 -> f.booleanNode(true);
          case 3 -> f.booleanNode(false);
          default -> throw new IllegalArgumentException("Unsupported constant: " + s);
        };
      case 9:
        ArrayNode array = f.arrayNode();
        for (JsonNode element : node.path("a")) {
          array.add(convertNode(element));
        }
        return array;
      case 10:
        ObjectNode object = f.objectNode();
        JsonNode keys = node.path("p").path("k");
        JsonNode values = node.path("p").path("v");
        for (int i = 0; i < keys.size(); i++) {
          object.set(keys.get(i).asString(), convertNode(values.get(i)));
        }
        return object;
      default:
        throw new IllegalArgumentException("Unsupported node type: " + type);
    }
  }

  private static String convertSerializedTree(String payload) {
    return OBJECT_MAPPER.writeValueAsString(convertNode(OBJECT_MAPPER.readTree(payload)));
  }

  /**
   * Extracts JSON from a JavaScript-wrapped response. Handles JavaScript object notation by
   * converting unquoted field names to quoted JSON format. Also handles JavaScript boolean syntax
   * (!0 = true, !1 = false) and removes $R[n]= assignments.
   *
   * @param jsResponse the JavaScript response string
   * @return the extracted JSON string
   * @throws IllegalArgumentException if JSON cannot be extracted
   */
  public static String extractJson(String jsResponse) {
    if (jsResponse == null || jsResponse.isEmpty()) {
      throw new IllegalArgumentException("Response is null or empty");
    }

    String payload = LENGTH_PREFIX_PATTERN.matcher(jsResponse).replaceFirst("");
    if (payload.startsWith("{\"t\":")) {
      return convertSerializedTree(payload);
    }

    // Legacy format: find the $R[0]={success:... part
    Matcher objectMatcher = SUCCESS_OBJECT_PATTERN.matcher(jsResponse);
    if (!objectMatcher.find()) {
      throw new IllegalArgumentException("Could not find JSON in response");
    }

    String extracted = objectMatcher.group(0);

    // Remove the $R[0]= prefix
    if (extracted.startsWith("$R[0]=")) {
      extracted = extracted.substring(6);
    }

    // Find the last closing brace and trim everything after it
    int lastBraceIndex = extracted.lastIndexOf('}');
    if (lastBraceIndex > 0) {
      extracted = extracted.substring(0, lastBraceIndex + 1);
    }

    // Remove all remaining $R[n]= assignments
    extracted = extracted.replaceAll("\\$R\\[\\d+\\]=", "");

    // Replace JavaScript booleans with JSON booleans
    extracted = extracted.replace(":!0", ":true");
    extracted = extracted.replace(":!1", ":false");
    extracted = extracted.replace(",!0", ",true");
    extracted = extracted.replace(",!1", ",false");

    // Quote unquoted field names
    // We need to be careful not to quote things inside string values
    StringBuilder result = new StringBuilder();
    boolean inString = false;
    boolean escapeNext = false;

    for (int i = 0; i < extracted.length(); i++) {
      char c = extracted.charAt(i);

      if (escapeNext) {
        result.append(c);
        escapeNext = false;
        continue;
      }

      if (c == '\\') {
        result.append(c);
        escapeNext = true;
        continue;
      }

      if (c == '"') {
        inString = !inString;
        result.append(c);
        continue;
      }

      if (!inString && Character.isLetter(c)) {
        // Start of a potential field name
        int j = i;
        while (j < extracted.length()
            && (Character.isLetterOrDigit(extracted.charAt(j)) || extracted.charAt(j) == '_')) {
          j++;
        }

        if (j < extracted.length() && extracted.charAt(j) == ':') {
          // This is a field name
          String fieldName = extracted.substring(i, j);
          if (!fieldName.equals("true")
              && !fieldName.equals("false")
              && !fieldName.equals("null")) {
            result.append('"').append(fieldName).append('"');
            i = j - 1; // -1 because loop will increment
            continue;
          }
        }
      }

      result.append(c);
    }

    return result.toString();
  }
}
