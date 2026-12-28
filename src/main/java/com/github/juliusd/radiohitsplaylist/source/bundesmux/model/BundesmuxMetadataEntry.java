package com.github.juliusd.radiohitsplaylist.source.bundesmux.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Represents a metadata entry from the Bundesmux API. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BundesmuxMetadataEntry(
    String title, String artist, String startDate, String endDate) {}
