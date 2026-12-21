package dev.paperflix.core.ir;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record Ir(
        @JsonProperty("schema_version") int schemaVersion,
        List<ContentItem> content
) {}