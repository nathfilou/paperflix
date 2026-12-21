package dev.paperflix.backend.geyser;

import dev.paperflix.core.codegen.Backend;
import dev.paperflix.core.codegen.CodeNames;
import dev.paperflix.core.ir.ContentItem;
import dev.paperflix.core.ir.Ir;

import java.util.LinkedHashMap;
import java.util.Map;

public final class GeyserMappingBackend implements Backend {
    @Override public String name() { return "bedrock"; }

    @Override
    public Map<String, String> generate(Ir ir) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"format_version\": 1,\n");
        sb.append("  \"items\": [\n");
        int i = 0;
        for (ContentItem item : ir.content()) {
            if (!ContentItem.TYPE_ITEM.equals(item.type())) continue;
            if (i++ > 0) sb.append(",\n");
            String display = item.displayName() == null ? item.id() : item.displayName();
            sb.append("    {\n");
            sb.append("      \"id\": \"").append(item.id()).append("\",\n");
            sb.append("      \"custom_model_data\": ").append(CodeNames.customModelData(item.id())).append(",\n");
            sb.append("      \"display_name\": \"").append(CodeNames.escapeJava(display)).append("\"\n");
            sb.append("    }");
        }
        if (i > 0) sb.append("\n");
        sb.append("  ]\n");
        sb.append("}\n");

        Map<String, String> out = new LinkedHashMap<>();
        out.put("geyser_mappings.json", sb.toString());
        return out;
    }
}