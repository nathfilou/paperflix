package dev.paperflix.web;

import dev.paperflix.core.ir.ContentItem;
import dev.paperflix.core.ir.Ir;
import dev.paperflix.core.validate.IrValidator;
import io.javalin.Javalin;
import io.javalin.http.UploadedFile;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class WebMain {
    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/static");
        }).start(7070);

        // Route d'upload d'un mod Fabric
        app.post("/api/import", ctx -> {
            UploadedFile file = ctx.uploadedFile("mod");
            if (file == null) { ctx.status(400).result("Aucun fichier"); return; }

            Path tmp = Files.createTempFile("mod-", ".jar");
            try (InputStream in = file.content()) {
                Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
            }

            // Analyse basique : lire fabric.mod.json + lister les classes
            Map<String, Object> result = analyzeMod(tmp);
            ctx.json(result);
        });

        // Route de build : prend un IR YAML en body, génère les configs
        app.post("/api/build", ctx -> {
            String yaml = ctx.body();
            List<String> errors = IrValidator.validate(yaml);
            if (!errors.isEmpty()) {
                ctx.status(400).json(Map.of("errors", errors));
                return;
            }
            // TODO: appeler les backends (Paper/Geyser) et renvoyer les fichiers générés
            ctx.json(Map.of("ok", true, "message", "Build pas encore implémenté côté web"));
        });
    }

    private static Map<String, Object> analyzeMod(Path jar) throws IOException {
        Map<String, Object> out = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(jar.toFile())) {
            // Lire fabric.mod.json
            ZipEntry entry = zf.getEntry("fabric.mod.json");
            if (entry != null) {
                String json = new String(zf.getInputStream(entry).readAllBytes());
                out.put("fabric_mod_json", json);
            }

            // Lister les classes qui contiennent "Items" ou "Blocks" dans le nom
            List<String> candidates = new ArrayList<>();
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (name.endsWith(".class") && (name.contains("Item") || name.contains("Block"))) {
                    candidates.add(name.replace('/', '.').replace(".class", ""));
                }
            }
            out.put("candidates", candidates);
            out.put("class_count", candidates.size());
        }
        return out;
    }
}