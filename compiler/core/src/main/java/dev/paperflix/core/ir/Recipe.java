package dev.paperflix.core.ir;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Recipe(
        String id,
        String type,
        List<String> pattern,
        Map<String, String> key,
        List<String> ingredients,
        String ingredient,
        RecipeResult result,
        Float experience,
        @JsonProperty("cookingtime") Integer cookingTime
) {
    public static final String SHAPED = "shaped";
    public static final String SHAPELESS = "shapeless";
    public static final String SMELTING = "smelting";
    public static final String BLASTING = "blasting";
    public static final String SMOKING = "smoking";
    public static final String CAMPFIRE = "campfire";
    public static final String STONECUTTING = "stonecutting";

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RecipeResult(String item, int count) {
        public RecipeResult {
            if (count <= 0) count = 1;
        }
    }
}