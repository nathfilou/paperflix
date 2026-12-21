package dev.paperflix.analyzer;

import java.nio.file.Files;
import java.nio.file.Path;

public final class AnalyzerMain {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: analyzer <mod.jar> [--ir <out.yml>]");
            System.exit(1);
        }
        Path jar = Path.of(args[0]);
        Path irOut = null;
        for (int i = 1; i < args.length; i++) {
            if ("--ir".equals(args[i]) && i + 1 < args.length) {
                irOut = Path.of(args[++i]);
            }
        }

        var info = ModAnalyzer.analyze(jar);
        System.out.println("Mod: " + info.id() + " v" + info.version() + " (" + info.name() + ")");
        System.out.println("Registry.register calls: " + info.registerCount());
        System.out.println("Identifiers found: " + info.entries().size());

        long blockCount = info.entries().stream().filter(e -> "block".equals(e.type())).count();
        long itemCount = info.entries().stream().filter(e -> "item".equals(e.type())).count();
        long entityCount = info.entries().stream().filter(e -> "entity".equals(e.type())).count();
        System.out.println("  blocks: " + blockCount + ", items: " + itemCount + ", entities: " + entityCount);
        System.out.println("  recipes: " + info.recipes().size());
        System.out.println("  loot_tables: " + info.lootTables().size());
        System.out.println("  tags: " + info.tags().size());

        if (irOut != null) {
            String yaml = IrGenerator.generate(info);
            Files.writeString(irOut, yaml);
            System.out.println("IR written to " + irOut);
        }
    }
}