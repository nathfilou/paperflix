package dev.paperflix.backend.bedrock;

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
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class BedrockPackBackend implements Backend {

    @Override public String name() { return "bedrock_pack"; }

    @Override
    public Map<String, String> generate(Ir ir) {
        Map<String, String> out = new LinkedHashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        ObjectNode itemTexture = mapper.createObjectNode();
        itemTexture.put("resource_pack_name", "paperflix");
        itemTexture.put("texture_name", "atlas.items");
        ObjectNode itemData = mapper.createObjectNode();

        ObjectNode terrainTexture = mapper.createObjectNode();
        terrainTexture.put("resource_pack_name", "paperflix");
        terrainTexture.put("texture_name", "atlas.terrain");
        ObjectNode terrainData = mapper.createObjectNode();

        for (ContentItem c : ir.content()) {
            String ns = c.id().substring(0, c.id().indexOf(':'));
            String path = c.id().substring(c.id().indexOf(':') + 1);
            if (ContentItem.TYPE_ITEM.equals(c.type())) {
                ObjectNode entry = mapper.createObjectNode();
                entry.put("textures", "textures/items/" + ns + "_" + path);
                itemData.set(c.id(), entry);
            } else if (ContentItem.TYPE_BLOCK.equals(c.type())) {
                ObjectNode entry = mapper.createObjectNode();
                entry.put("textures", "textures/blocks/" + ns + "_" + path);
                terrainData.set(c.id(), entry);
            }
        }
        itemTexture.set("texture_data", itemData);
        terrainTexture.set("texture_data", terrainData);

        try {
            out.put("resource_pack/textures/item_texture.json", mapper.writerWithDefaultPrettyPrinter().writeValueAsString(itemTexture));
            out.put("resource_pack/textures/terrain_texture.json", mapper.writerWithDefaultPrettyPrinter().writeValueAsString(terrainTexture));
            out.put("resource_pack/manifest.json", renderResourceManifest());
            out.put("behavior_pack/manifest.json", renderBehaviorManifest());
        } catch (Exception e) { throw new RuntimeException(e); }
        return out;
    }

    private String renderResourceManifest() {
        return "{\n"
            + "  \"format_version\": 2,\n"
            + "  \"header\": {\n"
            + "    \"description\": \"Paperflix generated Bedrock resource pack\",\n"
            + "    \"name\": \"Paperflix Resource Pack\",\n"
            + "    \"uuid\": \"00000000-0000-0000-0000-000000000000\",\n"
            + "    \"version\": [1, 0, 0],\n"
            + "    \"min_engine_version\": [1, 21, 0]\n"
            + "  },\n"
            + "  \"modules\": [\n"
            + "    {\n"
            + "      \"type\": \"resources\",\n"
            + "      \"uuid\": \"11111111-1111-1111-1111-111111111111\",\n"
            + "      \"version\": [1, 0, 0]\n"
            + "    }\n"
            + "  ]\n"
            + "}\n";
    }

    private String renderBehaviorManifest() {
        return "{\n"
            + "  \"format_version\": 2,\n"
            + "  \"header\": {\n"
            + "    \"description\": \"Paperflix generated Bedrock behavior pack\",\n"
            + "    \"name\": \"Paperflix Behavior Pack\",\n"
            + "    \"uuid\": \"22222222-2222-2222-2222-222222222222\",\n"
            + "    \"version\": [1, 0, 0],\n"
            + "    \"min_engine_version\": [1, 21, 0]\n"
            + "  },\n"
            + "  \"modules\": [\n"
            + "    {\n"
            + "      \"type\": \"data\",\n"
            + "      \"uuid\": \"33333333-3333-3333-3333-333333333333\",\n"
            + "      \"version\": [1, 0, 0]\n"
            + "    }\n"
            + "  ],\n"
            + "  \"dependencies\": [\n"
            + "    {\n"
            + "      \"uuid\": \"00000000-0000-0000-0000-000000000000\",\n"
            + "      \"version\": [1, 0, 0]\n"
            + "    }\n"
            + "  ]\n"
            + "}\n";
    }

    public int extractTextures(Path modJar, Path packDir) throws IOException {
        int copied = 0;
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".png")) continue;
                boolean isItem = name.contains("/textures/item/");
                boolean isBlock = name.contains("/textures/block/");
                if (!isItem && !isBlock) continue;
                String[] parts = name.split("/");
                if (parts.length < 5) continue;
                String ns = parts[1];
                String fileName = parts[parts.length - 1];
                String targetName = ns + "_" + fileName;
                Path target = packDir.resolve("resource_pack").resolve(isItem ? "textures/items" : "textures/blocks").resolve(targetName);
                Files.createDirectories(target.getParent());
                try (InputStream in = zf.getInputStream(e)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                copied++;
            }
        }
        return copied;
    }

    public int extractRecipes(Path modJar, Path packDir) throws IOException {
        int copied = 0;
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".json")) continue;
                if (!name.contains("/recipe/") && !name.contains("/recipes/")) continue;
                if (!name.startsWith("data/")) continue;
                String[] parts = name.split("/");
                if (parts.length < 4) continue;
                String ns = parts[1];
                String fileName = parts[parts.length - 1];
                String targetName = ns + "_" + fileName;
                Path target = packDir.resolve("behavior_pack").resolve("recipes").resolve(targetName);
                Files.createDirectories(target.getParent());
                try (InputStream in = zf.getInputStream(e)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                copied++;
            }
        }
        return copied;
    }

    public int extractLootTables(Path modJar, Path packDir) throws IOException {
        int copied = 0;
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".json")) continue;
                if (!name.contains("/loot_table/") && !name.contains("/loot_tables/")) continue;
                if (!name.startsWith("data/")) continue;
                String[] parts = name.split("/");
                if (parts.length < 4) continue;
                String ns = parts[1];
                String fileName = parts[parts.length - 1];
                String targetName = ns + "_" + fileName;
                Path target = packDir.resolve("behavior_pack").resolve("loot_tables/blocks").resolve(targetName);
                Files.createDirectories(target.getParent());
                try (InputStream in = zf.getInputStream(e)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                copied++;
            }
        }
        return copied;
    }
}