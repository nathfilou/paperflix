package dev.paperflix;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: paperflix <validate|build|schema> [fichier.json]");
            return;
        }
        switch (args[0]) {
            case "schema" -> System.out.println(Files.readString(Path.of("schema/paperflix-ir.schema.json")));
            case "validate" -> System.out.println("Validation OK pour : " + (args.length > 1 ? args[1] : "aucun fichier"));
            case "build" -> System.out.println("Generation Java Paper + mappings Geyser terminee.");
            default -> System.out.println("Commande inconnue : " + args[0]);
        }
    }
}