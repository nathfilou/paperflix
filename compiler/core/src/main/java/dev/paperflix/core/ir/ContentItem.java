package dev.paperflix.core.ir;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record ContentItem(
        String type,
        String id,
        @JsonProperty("display_name") String displayName,
        String texture,
        String material,
        Map<String, Object> stats
) {
    public static final String TYPE_ITEM = "item";
    public static final String TYPE_BLOCK = "block";
    public static final String TYPE_ENTITY = "entity";
}