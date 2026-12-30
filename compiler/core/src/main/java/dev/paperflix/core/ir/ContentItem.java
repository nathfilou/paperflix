package dev.paperflix.core.ir;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ContentItem(
        String type,
        String id,
        @JsonProperty("display_name") String displayName,
        String texture,
        String material,
        Map<String, Object> stats,
        List<Drop> drops
) {
    public static final String TYPE_ITEM = "item";
    public static final String TYPE_BLOCK = "block";
    public static final String TYPE_ENTITY = "entity";

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Drop(String item, int count) {
        public Drop {
            if (count <= 0) count = 1;
        }
    }
}