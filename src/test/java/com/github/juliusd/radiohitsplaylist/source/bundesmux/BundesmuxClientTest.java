package com.github.juliusd.radiohitsplaylist.source.bundesmux;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.juliusd.radiohitsplaylist.config.Configuration;
import com.github.juliusd.radiohitsplaylist.config.NotifierConfiguration;
import com.github.juliusd.radiohitsplaylist.config.SpotifyConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@WireMockTest
class BundesmuxClientTest {

  private BundesmuxClient bundesmuxClient;

  @BeforeEach
  void setUp(WireMockRuntimeInfo wmRuntimeInfo) {
    Configuration configuration =
        new Configuration(
            new SpotifyConfiguration("myRefreshToken", "myClientId", "myClientSecret"),
            List.of(),
            List.of(),
            null,
            List.of(),
            List.of(),
            null,
            wmRuntimeInfo.getHttpBaseUrl(),
            List.of(),
            List.of(),
            new NotifierConfiguration(false, false, null, null));
    bundesmuxClient = new BundesmuxClientConfiguration(configuration).bundesmuxClient();
  }

  @Test
  void shouldRequestMetadataHistoryForChannelAndStart() {
    // given
    String expectedResponse = "{\"docs\":[{\"title\":\"SONG\",\"artist\":\"ARTIST\"}]}";
    stubFor(
        get(urlPathEqualTo("/api/metadata-history"))
            .withQueryParam("where[channel.identifier][equals]", equalTo("relax"))
            .withQueryParam(
                "where[startDate][less_than_equal]", equalTo("2026-12-27T20:00:00.000Z"))
            .willReturn(okJson(expectedResponse)));

    // when
    String result =
        bundesmuxClient.getMetadataHistory("relax", Instant.parse("2026-12-27T20:00:00Z"), 1, 20);

    // then
    assertThat(result).isEqualTo(expectedResponse);
    verify(
        getRequestedFor(urlPathEqualTo("/api/metadata-history"))
            .withQueryParam("sort", equalTo("-startDate"))
            .withQueryParam("depth", equalTo("0"))
            .withQueryParam("page", equalTo("1"))
            .withQueryParam("limit", equalTo("20"))
            .withQueryParam("select[title]", equalTo("true"))
            .withQueryParam("select[artist]", equalTo("true"))
            .withQueryParam("select[startDate]", equalTo("true"))
            .withQueryParam("select[endDate]", equalTo("true"))
            .withHeader("Accept", equalTo("application/json")));
  }
}
