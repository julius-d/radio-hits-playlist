package com.github.juliusd.radiohitsplaylist.source.bundesmux.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** Response of the Payload CMS metadata-history collection endpoint. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BundesmuxApiResponse(List<BundesmuxMetadataEntry> docs) {}
