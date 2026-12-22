package dev.paperflix.backend.javapack;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.paperflix.core.codegen.Backend;
import dev.paperflix.core.ir.ContentItem;
import dev.paperflix.core.ir.Ir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class JavaPackBackend implements Backend {

    @Override public String name() { return "java_pack"; }

    @Override
    public Map<String, String> generate(Ir ir) {
        Map<String, String> out = new LinkedHashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        for (ContentItem c : ir.content()) {
            if (!ContentItem.TYPE_ITEM.equals(c.type()) && !ContentItem.TYPE_BLOCK.equals(c.type())) continue;
            String id = normalizeId(c.id());

            // Definition 1.21.4+
            ObjectNode itemDef = mapper.createObjectNode();
            ObjectNode model = itemDef.putObject("model");
            model.put("type", "minecraft:model");
            model.put("model", "paperflix:item/" + id);
            try {
                out.put("assets/paperflix/items/" + id + ".json",
                        mapper.writerWithDefaultPrettyPrinter().writeValueAsString(itemDef));
            } catch (Exception e) { throw new RuntimeException(e); }

            // Modele plat
            ObjectNode itemModel = mapper.createObjectNode();
            itemModel.put("parent", "minecraft:item/generated");
            ObjectNode textures = itemModel.putObject("textures");
            textures.put("layer0", "paperflix:item/" + id);
            try {
                out.put("assets/paperflix/models/item/" + id + ".json",
                        mapper.writerWithDefaultPrettyPrinter().writeValueAsString(itemModel));
            } catch (Exception e) { throw new RuntimeException(e); }
        }

        out.put("pack.mcmeta", renderPackMcmeta());
        return out;
    }

    private String normalizeId(String id) {
        return id.replace(':', '_').replace('/', '_').toLowerCase();
    }

    private String renderPackMcmeta() {
        return "{\n"
            + "  \"pack\": {\n"
            + "    \"description\": \"Paperflix resource pack\",\n"
            + "    \"pack_format\": 46,\n"
            + "    \"min_format\": 46,\n"
            + "    \"max_format\": 999\n"
            + "  }\n"
            + "}\n";
    }

    public int extractTextures(Path modJar, Path packDir, Ir ir) throws IOException {
        int copied = 0;
        Set<String> copiedNames = new HashSet<>();

        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".png")) continue;

                String sub = null;
                if (name.contains("/textures/item/")) sub = "item";
                else if (name.contains("/textures/block/")) sub = "block";
                if (sub == null) continue;

                String[] parts = name.split("/");
                if (parts.length < 5) continue;
                String ns = parts[1];
                String marker = "/textures/" + sub + "/";
                int idx = name.indexOf(marker);
                if (idx < 0) continue;
                String rel = name.substring(idx + marker.length());
                String cleanRel = rel.replace('/', '_');
                String targetName = ns + "_" + cleanRel;

                Path target = packDir.resolve("assets/paperflix/textures/item").resolve(targetName);
                Files.createDirectories(target.getParent());
                try (InputStream in = zf.getInputStream(e)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                copiedNames.add(targetName);
                copied++;
            }
        }

        // Fallback : si le modele attend <id>.png mais que seul <id>_front.png ou <id>_side.png existe
        Path texDir = packDir.resolve("assets/paperflix/textures/item");
        for (ContentItem c : ir.content()) {
            if (!ContentItem.TYPE_ITEM.equals(c.type()) && !ContentItem.TYPE_BLOCK.equals(c.type())) continue;
            String id = normalizeId(c.id());
            String expected = id + ".png";
            if (copiedNames.contains(expected)) continue;

            String prefix = id + "_";
            String found = null;
            for (String n : copiedNames) {
                if (n.startsWith(prefix)) {
                    if (n.contains("front") || n.contains("top") || found == null) {
                        found = n;
                        if (n.contains("front") || n.contains("top")) break;
                    }
                }
            }
            if (found != null) {
                Files.copy(texDir.resolve(found), texDir.resolve(expected), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return copied;
    }
}