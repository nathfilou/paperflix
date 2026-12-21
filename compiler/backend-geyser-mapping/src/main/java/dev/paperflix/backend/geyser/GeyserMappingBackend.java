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
        Map<String, String> out = new LinkedHashMap<>();
        out.put("geyser_mappings.json", render(ir));
        return out;
    }

    private String render(Ir ir) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"format_version\": 1,\n");
        sb.append("  \"items\": [\n");
        int itemCount = 0;
        for (ContentItem c : ir.content()) {
            if (!ContentItem.TYPE_ITEM.equals(c.type())) continue;
            if (itemCount++ > 0) sb.append(",\n");
            appendEntry(sb, c, "item");
        }
        if (itemCount > 0) sb.append("\n");
        sb.append("  ],\n");
        sb.append("  \"blocks\": [\n");
        int blockCount = 0;
        for (ContentItem c : ir.content()) {
            if (!ContentItem.TYPE_BLOCK.equals(c.type())) continue;
            if (blockCount++ > 0) sb.append(",\n");
            appendEntry(sb, c, "block");
        }
        if (blockCount > 0) sb.append("\n");
        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private void appendEntry(StringBuilder sb, ContentItem c, String kind) {
        String display = c.displayName() == null ? c.id() : c.displayName();
        sb.append("    {\n");
        sb.append("      \"kind\": \"").append(kind).append("\",\n");
        sb.append("      \"id\": \"").append(c.id()).append("\",\n");
        sb.append("      \"custom_model_data\": ").append(CodeNames.customModelData(c.id())).append(",\n");
        sb.append("      \"display_name\": \"").append(CodeNames.escapeJava(display)).append("\"\n");
        sb.append("    }");
    }
}