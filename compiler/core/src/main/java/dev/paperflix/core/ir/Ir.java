package dev.paperflix.core.ir;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Ir(
        @JsonProperty("schema_version") int schemaVersion,
        List<ContentItem> content,
        List<Recipe> recipes
) {
    public Ir {
        if (content == null) content = List.of();
        if (recipes == null) recipes = List.of();
    }
}