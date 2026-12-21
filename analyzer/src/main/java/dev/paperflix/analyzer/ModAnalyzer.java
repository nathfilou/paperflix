package dev.paperflix.analyzer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class ModAnalyzer {

    public record FoundEntry(String type, String namespace, String path, String displayName) {}
    public record RawFile(String name, String content) {}
    public record ModInfo(String id, String name, String version, int registerCount,
                          List<FoundEntry> entries, List<RawFile> recipes,
                          List<RawFile> lootTables, List<RawFile> tags) {}

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static ModInfo analyze(Path jar) throws IOException {
        String modId = "unknown", modName = "unknown", modVersion = "unknown";

        try (ZipFile zf = new ZipFile(jar.toFile())) {
            ZipEntry fmj = zf.getEntry("fabric.mod.json");
            if (fmj != null) {
                JsonNode node = MAPPER.readTree(zf.getInputStream(fmj));
                modId = node.path("id").asText("unknown");
                modName = node.path("name").asText(modId);
                modVersion = node.path("version").asText("unknown");
            }

            int registerCount = 0;
            Enumeration<? extends ZipEntry> all = zf.entries();
            while (all.hasMoreElements()) {
                ZipEntry e = all.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                byte[] bytes = zf.getInputStream(e).readAllBytes();
                registerCount += countRegistryRegisterCalls(bytes);
            }

            Map<String, String> blockMap = new LinkedHashMap<>();
            Map<String, String> itemMap = new LinkedHashMap<>();
            Map<String, String> entityMap = new LinkedHashMap<>();

            Enumeration<? extends ZipEntry> lang = zf.entries();
            while (lang.hasMoreElements()) {
                ZipEntry e = lang.nextElement();
                if (!e.getName().matches("assets/[^/]+/lang/en_us\\.json")) continue;
                JsonNode langJson = MAPPER.readTree(zf.getInputStream(e));
                Iterator<Map.Entry<String, JsonNode>> fields = langJson.fields();
                while (fields.hasNext()) {
                    var field = fields.next();
                    String key = field.getKey();
                    String display = field.getValue().asText();
                    String[] parts = key.split("\\.");
                    if (parts.length < 3) continue;
                    String t = parts[0], ns = parts[1], path = parts[2];
                    if (!isModId(ns, modId)) continue;
                    String fullId = ns + ":" + path;
                    switch (t) {
                        case "block" -> blockMap.put(fullId, display);
                        case "item" -> { if (!isVanillaGenericItem(path)) itemMap.put(fullId, display); }
                        case "entity" -> entityMap.put(fullId, display);
                    }
                }
            }

            itemMap.keySet().removeAll(blockMap.keySet());

            List<FoundEntry> entries = new ArrayList<>();
            for (var e : blockMap.entrySet()) {
                String[] sp = splitId(e.getKey());
                entries.add(new FoundEntry("block", sp[0], sp[1], e.getValue()));
            }
            for (var e : itemMap.entrySet()) {
                String[] sp = splitId(e.getKey());
                entries.add(new FoundEntry("item", sp[0], sp[1], e.getValue()));
            }
            for (var e : entityMap.entrySet()) {
                String[] sp = splitId(e.getKey());
                entries.add(new FoundEntry("entity", sp[0], sp[1], e.getValue()));
            }

            // Recettes, loot tables, tags
            List<RawFile> recipes = new ArrayList<>();
            List<RawFile> lootTables = new ArrayList<>();
            List<RawFile> tags = new ArrayList<>();

            Enumeration<? extends ZipEntry> data = zf.entries();
            while (data.hasMoreElements()) {
                ZipEntry e = data.nextElement();
                String name = e.getName();
                if (!name.startsWith("data/" + modId + "/")) continue;
                if (!name.endsWith(".json")) continue;

                String rel = name.substring(("data/" + modId + "/").length());
                String content = new String(zf.getInputStream(e).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);

                if (rel.startsWith("recipe/") || rel.startsWith("recipes/")) {
                    recipes.add(new RawFile(rel, content));
                } else if (rel.startsWith("loot_table/") || rel.startsWith("loot_tables/")) {
                    lootTables.add(new RawFile(rel, content));
                } else if (rel.startsWith("tags/")) {
                    tags.add(new RawFile(rel, content));
                }
            }

            return new ModInfo(modId, modName, modVersion, registerCount,
                entries, recipes, lootTables, tags);
        }
    }

    private static String[] splitId(String fullId) {
        int idx = fullId.indexOf(':');
        return new String[]{fullId.substring(0, idx), fullId.substring(idx + 1)};
    }

    private static boolean isModId(String namespace, String modId) {
        return namespace.equals(modId) || namespace.startsWith(modId + "_");
    }

    private static boolean isVanillaGenericItem(String path) {
        return path.equals("potion") || path.equals("splash_potion")
            || path.equals("lingering_potion") || path.equals("tipped_arrow")
            || path.equals("arrow") || path.equals("shield");
    }

    private static int countRegistryRegisterCalls(byte[] bytes) {
        int count = 0;
        try {
            ClassReader cr = new ClassReader(bytes);
            ClassNode cn = new ClassNode();
            cr.accept(cn, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            for (MethodNode m : cn.methods) {
                if (m.instructions == null) continue;
                for (AbstractInsnNode insn = m.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                    if (insn instanceof MethodInsnNode call && looksLikeRegistryRegister(call)) count++;
                }
            }
        } catch (Exception ignored) {}
        return count;
    }

    private static boolean looksLikeRegistryRegister(MethodInsnNode call) {
        boolean nameMatch = "register".equals(call.name) || "method_10230".equals(call.name);
        if (!nameMatch) return false;
        String desc = call.desc;
        if (!desc.startsWith("(L")) return false;
        int end = desc.indexOf(';');
        if (end < 0) return false;
        String firstArg = desc.substring(2, end);
        return firstArg.equals("net/minecraft/registry/Registry")
            || firstArg.equals("net/minecraft/core/Registry")
            || firstArg.equals("net/minecraft/class_2378");
    }
}