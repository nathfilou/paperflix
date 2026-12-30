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
    public int extractRpEngineBlockTextures(Path modJar, Path contentRoot) throws IOException {
        int copied = 0;
        Map<String, Set<String>> perNs = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".png")) continue;
                if (!name.contains("/textures/block/")) continue;
                String[] parts = name.split("/");
                if (parts.length < 5) continue;
                String ns = parts[1];
                String marker = "/textures/block/";
                int idx = name.indexOf(marker);
                if (idx < 0) continue;
                String rel = name.substring(idx + marker.length());
                String cleanRel = rel.replace('/', '_');
                Path target = contentRoot.resolve(ns + "/resourcepack/assets/" + ns + "/textures/block").resolve(cleanRel);
                Files.createDirectories(target.getParent());
                try (InputStream in = zf.getInputStream(e)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                perNs.computeIfAbsent(ns, k -> new LinkedHashSet<>()).add(cleanRel);
                copied++;
            }
        }
        for (var e : perNs.entrySet()) {
            String ns = e.getKey();
            Path dir = contentRoot.resolve(ns + "/resourcepack/assets/" + ns + "/textures/block");
            Set<String> files = e.getValue();
            for (String f : new ArrayList<>(files)) {
                for (String suffix : new String[]{"_front", "_top", "_side", "_end", "_stage0", "_age0", "_0"}) {
                    if (f.endsWith(suffix + ".png")) {
                        String base = f.substring(0, f.length() - suffix.length() - 4);
                        String parentName = base + ".png";
                        if (!files.contains(parentName)) {
                            Files.copy(dir.resolve(f), dir.resolve(parentName), StandardCopyOption.REPLACE_EXISTING);
                            files.add(parentName);
                        }
                    }
                }
            }
        }
        return copied;
    }
    public Map<String, String> resolveBlockDefaultModels(Path modJar) throws IOException {
        Map<String, String> resolved = new LinkedHashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".json")) continue;
                int idx = name.indexOf("/blockstates/");
                if (idx < 0) continue;
                String[] parts = name.split("/");
                if (parts.length < 4) continue;
                String ns = parts[1];
                String rel = name.substring(idx + "/blockstates/".length());
                if (!rel.endsWith(".json")) continue;
                String blockPath = rel.substring(0, rel.length() - ".json".length());
                try (InputStream in = zf.getInputStream(e)) {
                    var root = mapper.readTree(in);
                    String model = pickDefaultBlockModel(root, ns);
                    if (model != null && !model.isBlank()) {
                        resolved.put(ns + ":" + blockPath, model);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return resolved;
    }

    private static String pickDefaultBlockModel(com.fasterxml.jackson.databind.JsonNode root, String ns) {
        if (root == null || !root.isObject()) return null;
        var variants = root.get("variants");
        if (variants != null && variants.isObject() && variants.size() > 0) {
            String bestModel = null;
            int bestScore = Integer.MIN_VALUE;
            var it = variants.fields();
            while (it.hasNext()) {
                var entry = it.next();
                String key = entry.getKey();
                String model = extractModelFromApply(entry.getValue(), ns);
                if (model == null) continue;
                int score = scoreVariantKey(key);
                if (score > bestScore) {
                    bestScore = score;
                    bestModel = model;
                }
            }
            if (bestModel != null) return bestModel;
        }
        var multipart = root.get("multipart");
        if (multipart != null && multipart.isArray()) {
            for (var part : multipart) {
                var apply = part.get("apply");
                String model = extractModelFromApply(apply, ns);
                if (model != null) return model;
            }
        }
        return null;
    }

    private static int scoreVariantKey(String key) {
        if (key == null || key.isEmpty()) return 100;
        int score = 0;
        if (key.contains("stage=0") || key.contains("age=0")) score += 30;
        if (key.contains("part=head")) score += 20;
        if (key.contains("facing=north")) score += 15;
        if (key.contains("half=lower") || key.contains("half=bottom")) score += 10;
        if (key.contains("lit=false")) score += 5;
        if (key.contains("open=false")) score += 5;
        return score;
    }

    private static String extractModelFromApply(com.fasterxml.jackson.databind.JsonNode node, String ns) {
        if (node == null) return null;
        if (node.isArray() && node.size() > 0) node = node.get(0);
        if (!node.isObject()) return null;
        var modelNode = node.get("model");
        if (modelNode == null || !modelNode.isTextual()) return null;
        String m = modelNode.asText().trim();
        if (m.isEmpty()) return null;
        return m.contains(":") ? m : ns + ":" + m;
    }

    public int extractRpEngineItemTextures(Path modJar, Path contentRoot) throws IOException {
        int copied = 0;
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".png")) continue;
                if (!name.contains("/textures/item/")) continue;
                String[] parts = name.split("/");
                if (parts.length < 5) continue;
                String ns = parts[1];
                String marker = "/textures/item/";
                int idx = name.indexOf(marker);
                if (idx < 0) continue;
                String rel = name.substring(idx + marker.length());
                String cleanRel = rel.replace('/', '_');
                Path target = contentRoot.resolve(ns + "/resourcepack/assets/" + ns + "/textures/item").resolve(cleanRel);
                Files.createDirectories(target.getParent());
                try (InputStream in = zf.getInputStream(e)) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                copied++;
            }
        }
        return copied;
    }

    public Set<String> extractRpEngineItemModels(Path modJar, Path contentRoot) throws IOException {
        Set<String> models3d = new LinkedHashSet<>();
        ObjectMapper mapper = new ObjectMapper();
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".json")) continue;
                int idx = name.indexOf("/models/item/");
                if (idx < 0) continue;
                String[] parts = name.split("/");
                if (parts.length < 5) continue;
                String ns = parts[1];
                String rel = name.substring(idx + "/models/item/".length());
                Path target = contentRoot.resolve(ns).resolve("resourcepack/assets/" + ns + "/models/item").resolve(rel);
                Files.createDirectories(target.getParent());
                byte[] data;
                try (InputStream in = zf.getInputStream(e)) {
                    data = in.readAllBytes();
                }
                Files.write(target, data);
                if (rel.endsWith(".json")) {
                    String itemPath = rel.substring(0, rel.length() - ".json".length());
                    try {
                        var root = mapper.readTree(data);
                        if (shouldUseCustomItemModel(root)) {
                            models3d.add(ns + ":" + itemPath);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return models3d;
    }

    private static boolean shouldUseCustomItemModel(com.fasterxml.jackson.databind.JsonNode root) {
        if (root == null || !root.isObject()) return false;
        if (root.has("elements")) return true;
        var parentNode = root.get("parent");
        if (parentNode == null || !parentNode.isTextual()) return false;
        String parent = parentNode.asText().trim();
        return !(parent.equals("item/generated") || parent.equals("minecraft:item/generated"));
    }

    public Set<String> detectNonCubeBlockModels(Path modJar) throws IOException {
        Map<String, com.fasterxml.jackson.databind.JsonNode> allModels = new LinkedHashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".json")) continue;
                int idx = name.indexOf("/models/block/");
                if (idx < 0) continue;
                String[] parts = name.split("/");
                if (parts.length < 5) continue;
                String ns = parts[1];
                String rel = name.substring(idx + "/models/block/".length());
                String modelPath = rel.substring(0, rel.length() - ".json".length());
                try (InputStream in = zf.getInputStream(e)) {
                    var root = mapper.readTree(in);
                    if (root != null && root.isObject()) {
                        allModels.put(ns + ":block/" + modelPath, root);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        Set<String> nonCube = new LinkedHashSet<>();
        for (var entry : allModels.entrySet()) {
            if (isNonCubeBlockModel(entry.getKey(), entry.getValue(), allModels, new HashSet<>())) {
                nonCube.add(entry.getKey());
            }
        }
        return nonCube;
    }

    private static boolean isNonCubeBlockModel(
            String modelId,
            com.fasterxml.jackson.databind.JsonNode root,
            Map<String, com.fasterxml.jackson.databind.JsonNode> allModels,
            Set<String> visited
    ) {
        if (root == null || !root.isObject() || !visited.add(modelId)) return false;
        var elements = root.get("elements");
        if (elements != null && elements.isArray() && elements.size() > 0) {
            boolean fullCube = false;
            for (var el : elements) {
                var from = el.get("from");
                var to = el.get("to");
                if (from != null && to != null && from.isArray() && to.isArray()
                        && from.size() == 3 && to.size() == 3
                        && from.get(0).asDouble() <= 0 && from.get(1).asDouble() <= 0 && from.get(2).asDouble() <= 0
                        && to.get(0).asDouble() >= 16 && to.get(1).asDouble() >= 16 && to.get(2).asDouble() >= 16) {
                    fullCube = true;
                    break;
                }
            }
            return !fullCube;
        }
        var parentNode = root.get("parent");
        if (parentNode != null && parentNode.isTextual()) {
            String rawParent = parentNode.asText().trim();
            String normalizedParent = rawParent.contains(":") ? rawParent : "minecraft:" + rawParent;
            com.fasterxml.jackson.databind.JsonNode parentModel = allModels.get(normalizedParent);
            if (parentModel != null) {
                return isNonCubeBlockModel(normalizedParent, parentModel, allModels, visited);
            }
            String p = normalizedParent.startsWith("minecraft:")
                    ? normalizedParent.substring("minecraft:".length())
                    : normalizedParent;
            if (p.startsWith("block/cube") || p.startsWith("block/orientable")) return false;
            if (p.startsWith("block/cross") || p.startsWith("block/crop") || p.startsWith("block/thin_block")
                    || p.startsWith("block/carpet") || p.startsWith("block/slab") || p.startsWith("block/stairs")
                    || p.startsWith("block/fence") || p.startsWith("block/wall") || p.startsWith("block/torch")
                    || p.startsWith("block/template_")) {
                return true;
            }
        }
        String lower = modelId.toLowerCase();
        for (String kw : new String[]{"pie", "cake", "tart", "bed", "carpet", "mat", "rug", "plate", "tray", "board", "pot", "pan", "skillet"}) {
            if (lower.contains(kw)) return true;
        }
        return false;
    }

    public int extractRpEngineBlockModels(Path modJar, Path contentRoot) throws IOException {
        int copied = 0;
        try (ZipFile zf = new ZipFile(modJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (!name.endsWith(".json")) continue;
                int idx = name.indexOf("/models/block/");
                if (idx < 0) continue;
                String[] parts = name.split("/");
                if (parts.length < 5) continue;
                String ns = parts[1];
                String rel = name.substring(idx + "/models/block/".length());
                Path target = contentRoot.resolve(ns).resolve("resourcepack/assets/" + ns + "/models/block").resolve(rel);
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