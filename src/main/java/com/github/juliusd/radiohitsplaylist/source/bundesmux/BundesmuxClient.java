package com.github.juliusd.radiohitsplaylist.source.bundesmux;

import feign.Headers;
import feign.QueryMap;
import feign.RequestLine;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Client for the public Payload CMS REST API (metadata-history collection). */
interface BundesmuxClient {

  DateTimeFormatter START_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

  @RequestLine("GET /api/metadata-history")
  @Headers({
    "User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:133.0) Gecko/20100101 Firefox/133.0",
    "Accept: application/json",
    "Accept-Language: de,en-US;q=0.7,en;q=0.3"
  })
  String queryMetadataHistory(@QueryMap Map<String, Object> query);

  /** Returns one page of entries that started at or before {@code start}, newest first. */
  default String getMetadataHistory(String channelIdentifier, Instant start, int page, int limit) {
    Map<String, Object> query = new LinkedHashMap<>();
    query.put("where[channel.identifier][equals]", channelIdentifier);
    query.put("where[startDate][less_than_equal]", START_FORMAT.format(start));
    query.put("sort", "-startDate");
    query.put("depth", 0);
    query.put("page", page);
    query.put("limit", limit);
    query.put("select[title]", true);
    query.put("select[artist]", true);
    query.put("select[startDate]", true);
    query.put("select[endDate]", true);
    return queryMetadataHistory(query);
  }
}
