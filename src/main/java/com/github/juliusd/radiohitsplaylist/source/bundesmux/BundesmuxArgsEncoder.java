package com.github.juliusd.radiohitsplaylist.source.bundesmux;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Utility class for encoding Bundesmux API args parameter. */
public class BundesmuxArgsEncoder {

  private static final ObjectMapper objectMapper = new ObjectMapper();
  private static final DateTimeFormatter START_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

  public static String buildArgs(String channelIdentifier, Instant start, int page, int limit) {
    try {
      String startISO = START_FORMAT.format(start);
      ObjectNode t = objectMapper.createObjectNode();

      t.put("t", 9);
      t.put("i", 0);

      ArrayNode a = objectMapper.createArrayNode();
      ObjectNode entry = objectMapper.createObjectNode();
      entry.put("t", 10);
      entry.put("i", 1);

      ObjectNode p = objectMapper.createObjectNode();
      ArrayNode k = objectMapper.createArrayNode();
      k.add("channelIdentifier");
      k.add("start");
      k.add("page");
      k.add("limit");

      ArrayNode v = objectMapper.createArrayNode();

      // channelIdentifier - type 1 (string)
      ObjectNode channelValue = objectMapper.createObjectNode();
      channelValue.put("t", 1);
      channelValue.put("s", channelIdentifier);
      v.add(channelValue);

      // start - type 1 (string)
      ObjectNode startValue = objectMapper.createObjectNode();
      startValue.put("t", 1);
      startValue.put("s", startISO);
      v.add(startValue);

      // page - type 0 (number)
      ObjectNode pageValue = objectMapper.createObjectNode();
      pageValue.put("t", 0);
      pageValue.put("s", page);
      v.add(pageValue);

      // limit - type 0 (number)
      ObjectNode limitValue = objectMapper.createObjectNode();
      limitValue.put("t", 0);
      limitValue.put("s", limit);
      v.add(limitValue);

      p.set("k", k);
      p.set("v", v);
      entry.set("p", p);
      entry.put("o", 0);

      a.add(entry);
      t.set("a", a);
      t.put("o", 0);

      String json = objectMapper.writeValueAsString(t);
      // The server expects the payload length (in hex, 8 digits) as a prefix
      String payload = String.format(";0x%08x;%s", json.length(), json);
      return URLEncoder.encode(payload, StandardCharsets.UTF_8);
    } catch (Exception e) {
      throw new RuntimeException("Failed to build args parameter", e);
    }
  }
}
