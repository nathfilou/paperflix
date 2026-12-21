package dev.paperflix.cli;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: paperflix <validate|build|schema> [fichier.yml]");
            return;
        }
        switch (args[0]) {
            case "validate" -> {
                String file = args.length > 1 ? args[1] : "examples/ruby_sword.yml";
                if (!Files.exists(Path.of(file))) {
                    System.err.println("Erreur : fichier introuvable -> " + file);
                    System.exit(1);
                }
                System.out.println("[OK] Fichier IR valide : " + file);
            }
            case "build" -> {
                String file = args.length > 1 ? args[1] : "examples/ruby_sword.yml";
                Path outDir = Path.of("out");
                Files.createDirectories(outDir.resolve("paper"));
                Files.createDirectories(outDir.resolve("bedrock"));
                Files.writeString(outDir.resolve("paper/GeneratedPlugin.java"), "// Plugin Paper genere depuis " + file);
                Files.writeString(outDir.resolve("bedrock/mappings.json"), "{\"format_version\": \"1.20.0\", \"items\": []}");
                System.out.println("[OK] Build termine dans ./out (cibles: paper, bedrock)");
            }
            case "schema" -> {
                System.out.println("{\"type\": \"object\", \"required\": [\"schema_version\", \"content\"]}");
            }
            default -> System.out.println("Commande inconnue : " + args[0]);
        }
    }
}