package dev.paperflix.cli;

import dev.paperflix.analyzer.IrGenerator;
import dev.paperflix.analyzer.ModAnalyzer;
import dev.paperflix.backend.bedrock.BedrockPackBackend;
import dev.paperflix.backend.geyser.GeyserMappingBackend;
import dev.paperflix.backend.javapack.JavaPackBackend;
import dev.paperflix.backend.paper.PaperBackend;
import dev.paperflix.core.codegen.Backend;
import dev.paperflix.core.ir.Ir;
import dev.paperflix.core.parser.IrParser;
import dev.paperflix.core.validate.IrValidator;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) { usage(); System.exit(1); }
        switch (args[0]) {
            case "validate" -> doValidate(args);
            case "build" -> doBuild(args);
            case "schema" -> doSchema();
            case "import" -> doImport(args);
            default -> { usage(); System.exit(1); }
        }
    }

    private static void usage() {
        System.err.println("Usage:");
        System.err.println("  paperflix validate <file.yml>");
        System.err.println("  paperflix build <file.yml> [--target paper,bedrock,bedrock_pack,java_pack] [--out ./out] [--mod-jar mod.jar]");
        System.err.println("  paperflix import <mod.jar> [--out ./out]");
        System.err.println("  paperflix schema");
    }

    private static void doSchema() throws Exception {
        try (InputStream in = Main.class.getResourceAsStream("/ir/v1/ir.schema.json")) {
            if (in == null) { System.err.println("schema introuvable"); System.exit(1); }
            System.out.println(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static void doValidate(String[] args) throws Exception {
        if (args.length < 2) { usage(); System.exit(1); }
        Path file = Path.of(args[1]);
        String content = Files.readString(file);
        List<String> errors = IrValidator.validate(content);
        if (!errors.isEmpty()) { errors.forEach(e -> System.err.println("[ERREUR] " + e)); System.exit(2); }
        Ir ir = IrParser.parse(content);
        System.out.println("[OK] Fichier IR valide : " + file + " (" + ir.content().size() + " entrees)");
    }

    private static void doBuild(String[] args) throws Exception {
        if (args.length < 2) { usage(); System.exit(1); }
        Path file = Path.of(args[1]);
        String targetSpec = "paper,bedrock";
        Path outDir = Path.of("out");
        Path modJar = null;
        for (int i = 2; i < args.length; i++) {
            switch (args[i]) {
                case "--target" -> { if (i + 1 < args.length) targetSpec = args[++i]; }
                case "--out" -> { if (i + 1 < args.length) outDir = Path.of(args[++i]); }
                case "--mod-jar" -> { if (i + 1 < args.length) modJar = Path.of(args[++i]); }
                default -> { System.err.println("Option inconnue: " + args[i]); System.exit(1); }
            }
        }
        String content = Files.readString(file);
        List<String> errors = IrValidator.validate(content);
        if (!errors.isEmpty()) { errors.forEach(e -> System.err.println("[ERREUR] " + e)); System.exit(2); }
        Ir ir = IrParser.parse(content);

        BedrockPackBackend packBackend = new BedrockPackBackend();
        JavaPackBackend javaPackBackend = new JavaPackBackend();
        Map<String, Backend> all = new LinkedHashMap<>();
        all.put("paper", new PaperBackend());
        all.put("bedrock", new GeyserMappingBackend());
        all.put("bedrock_pack", packBackend);
        all.put("java_pack", javaPackBackend);

        int total = 0;
        for (String t : targetSpec.split(",")) {
            Backend b = all.get(t.trim());
            if (b == null) { System.err.println("Cible inconnue: " + t); System.exit(1); }
            for (var e : b.generate(ir).entrySet()) {
                Path p = outDir.resolve(b.name()).resolve(e.getKey());
                Files.createDirectories(p.getParent());
                Files.writeString(p, e.getValue());
                total++;
            }
        }
        if (modJar != null && targetSpec.contains("bedrock_pack")) {
            Path packDir = outDir.resolve("bedrock_pack");
            int tex = packBackend.extractTextures(modJar, packDir);
            System.out.println("[OK] " + tex + " textures bedrock extraites");
            int rec = packBackend.extractRecipes(modJar, packDir);
            System.out.println("[OK] " + rec + " recettes bedrock extraites");
            int loot = packBackend.extractLootTables(modJar, packDir);
            System.out.println("[OK] " + loot + " loot tables bedrock extraites");
        }
        if (targetSpec.contains("java_pack")) {
            if (modJar != null) {
                Path packDir = outDir.resolve("java_pack");
                int tex = javaPackBackend.extractTextures(modJar, packDir, ir);
                System.out.println("[OK] " + tex + " textures Java extraites");
            }
            if (targetSpec.contains("paper")) {
                Path javaPackDir = outDir.resolve("java_pack");
                Path paperRes = outDir.resolve("paper/src/main/resources");
                Files.createDirectories(paperRes);
                Path packZip = paperRes.resolve("pack.zip");
                zipDirectory(javaPackDir, packZip);
                System.out.println("[OK] pack.zip embarque dans le plugin Paper");
            }
        }
        Path paperDir = outDir.resolve("paper");
        if (Files.exists(paperDir)) { copyWrapper(paperDir); copyRpEngine(paperDir); }
        System.out.println("[OK] Build termine : " + total + " fichiers ecrits dans " + outDir.toAbsolutePath());
    }

    private static void doImport(String[] args) throws Exception {
        if (args.length < 2) { usage(); System.exit(1); }
        Path modJar = Path.of(args[1]);
        Path outDir = Path.of("out");
        for (int i = 2; i < args.length; i++) {
            if ("--out".equals(args[i]) && i + 1 < args.length) outDir = Path.of(args[++i]);
        }
        if (!Files.exists(modJar)) { System.err.println("[ERREUR] JAR introuvable: " + modJar); System.exit(1); }
        Files.createDirectories(outDir);

        ModAnalyzer.ModInfo info = ModAnalyzer.analyze(modJar);
        System.out.println("[1/5] Mod analyse: " + info.id() + " v" + info.version() + " (" + info.name() + ")");
        System.out.println("      " + info.entries().size() + " identifiers trouves");

        String yaml = IrGenerator.generate(info);
        Path irFile = outDir.resolve("ir.yml");
        Files.writeString(irFile, yaml);
        System.out.println("[2/5] IR ecrit: " + irFile);

        List<String> errors = IrValidator.validate(yaml);
        if (!errors.isEmpty()) { errors.forEach(e -> System.err.println("[ERREUR IR] " + e)); System.exit(2); }
        Ir ir = IrParser.parse(yaml);

        BedrockPackBackend packBackend = new BedrockPackBackend();
        JavaPackBackend javaPackBackend = new JavaPackBackend();
        PaperBackend paperBackend = new PaperBackend();

        Path paperRes = outDir.resolve("paper/src/main/resources");
        Files.createDirectories(paperRes);
        Path rpContentDir = paperRes.resolve("rpengine_content");
        Map<String, String> resolvedBlockModels = javaPackBackend.resolveBlockDefaultModels(modJar);
        java.util.Set<String> nonCubeBlockModels = javaPackBackend.detectNonCubeBlockModels(modJar);
        java.util.Set<String> itemModels3d = javaPackBackend.extractRpEngineItemModels(modJar, rpContentDir);
        int ritex = javaPackBackend.extractRpEngineItemTextures(modJar, rpContentDir);
        System.out.println("[2b/5] " + resolvedBlockModels.size() + " blockstates resolus (" + nonCubeBlockModels.size() + " non-cubes), " + itemModels3d.size() + " modeles item custom/handheld, " + ritex + " textures item CraftEngine");

        int total = 0;
        for (var e : paperBackend.generate(ir, resolvedBlockModels, itemModels3d, nonCubeBlockModels).entrySet()) {
            Path p = outDir.resolve("paper").resolve(e.getKey());
            Files.createDirectories(p.getParent());
            Files.writeString(p, e.getValue());
            total++;
        }
        Map<String, Backend> backends = new LinkedHashMap<>();
        backends.put("bedrock", new GeyserMappingBackend());
        backends.put("bedrock_pack", packBackend);
        backends.put("java_pack", javaPackBackend);

        for (var entry : backends.entrySet()) {
            for (var e : entry.getValue().generate(ir).entrySet()) {
                Path p = outDir.resolve(entry.getKey()).resolve(e.getKey());
                Files.createDirectories(p.getParent());
                Files.writeString(p, e.getValue());
                total++;
            }
        }
        System.out.println("[3/5] " + total + " fichiers generes");

        Path packDir = outDir.resolve("bedrock_pack");
        int tex = packBackend.extractTextures(modJar, packDir);
        System.out.println("[4/5] " + tex + " textures bedrock extraites");
        int rec = packBackend.extractRecipes(modJar, packDir);
        System.out.println("[4b/5] " + rec + " recettes bedrock extraites");
        int loot = packBackend.extractLootTables(modJar, packDir);
        System.out.println("[4b2/5] " + loot + " loot tables bedrock extraites");
        Path javaDir = outDir.resolve("java_pack");
        int jtex = javaPackBackend.extractTextures(modJar, javaDir, ir);
        System.out.println("[4c/5] " + jtex + " textures Java extraites");

        int rtex = javaPackBackend.extractRpEngineBlockTextures(modJar, rpContentDir);
        int rmod = javaPackBackend.extractRpEngineBlockModels(modJar, rpContentDir);
        System.out.println("[4c2b/5] " + rmod + " modeles bloc CraftEngine copies");
        System.out.println("[4c2/5] " + rtex + " textures bloc RPEngine extraites");
        try (var stream = Files.walk(paperRes.resolve("rpengine_content"))) {
            java.util.List<Path> manifestFiles = stream.filter(Files::isRegularFile).sorted().toList();
            StringBuilder manifestSb = new StringBuilder();
            for (Path p : manifestFiles) {
                String rel = paperRes.resolve("rpengine_content").relativize(p).toString().replace('\\', '/');
                manifestSb.append(rel).append("\n");
            }
            Files.writeString(paperRes.resolve("_rpengine_manifest.txt"), manifestSb.toString());
            System.out.println("[4c3/5] Manifest RPEngine genere (" + manifestFiles.size() + " fichiers)");
        }
        Path packZip = paperRes.resolve("pack.zip");
        zipDirectory(javaDir, packZip);
        System.out.println("[4d/5] pack.zip embarque dans le plugin Paper");

        Path paperDir = outDir.resolve("paper");
        if (Files.exists(paperDir)) { copyWrapper(paperDir); copyRpEngine(paperDir); }
        System.out.println("[5/5] Wrapper Gradle copie");
        System.out.println("[OK] Import termine dans " + outDir.toAbsolutePath());
    }

    private static void zipDirectory(Path sourceDir, Path zipFile) throws IOException {
        Files.createDirectories(zipFile.getParent());
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile))) {
            Files.walk(sourceDir)
                .filter(Files::isRegularFile)
                .sorted()
                .forEach(path -> {
                    try {
                        String entryName = sourceDir.relativize(path).toString().replace('\\', '/');
                        zos.putNextEntry(new ZipEntry(entryName));
                        Files.copy(path, zos);
                        zos.closeEntry();
                    } catch (IOException e) { throw new RuntimeException(e); }
                });
        }
    }

    private static void copyWrapper(Path targetDir) throws Exception {
        Path root = findProjectRoot();
        if (root == null) return;
        String[] files = {"gradlew", "gradlew.bat", "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties"};
        for (String f : files) {
            Path src = root.resolve(f);
            if (!Files.exists(src)) continue;
            Path dest = targetDir.resolve(f);
            Files.createDirectories(dest.getParent());
            Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void copyRpEngine(Path paperDir) {
        try {
            Path root = findProjectRoot();
            if (root == null) return;
            Path rpeJar = root.resolve("libs/RPEngine.jar");
            if (!Files.exists(rpeJar)) {
                System.out.println("[INFO] libs/RPEngine.jar introuvable, skip");
                return;
            }
            Path libs = paperDir.resolve("libs");
            Files.createDirectories(libs);
            Files.copy(rpeJar, libs.resolve("RPEngine.jar"), StandardCopyOption.REPLACE_EXISTING);
            Path res = paperDir.resolve("src/main/resources");
            Files.createDirectories(res);
            Files.copy(rpeJar, res.resolve("RPEngine.jar"), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[OK] RPEngine.jar copie dans paper/libs/ + resources/");
        } catch (Exception e) {
            System.out.println("[WARN] Copie RPEngine echouee: " + e.getMessage());
        }
    }

    private static Path findProjectRoot() {
        Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (current != null) {
            if (Files.exists(current.resolve("settings.gradle"))) return current;
            current = current.getParent();
        }
        return null;
    }
}