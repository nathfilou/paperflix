package dev.paperflix.backend.paper;

import dev.paperflix.core.codegen.Backend;
import dev.paperflix.core.codegen.CodeNames;
import dev.paperflix.core.ir.ContentItem;
import dev.paperflix.core.ir.Ir;

import java.util.LinkedHashMap;
import java.util.Map;

public final class PaperBackend implements Backend {
    @Override public String name() { return "paper"; }

    @Override
    public Map<String, String> generate(Ir ir) {
        Map<String, String> out = new LinkedHashMap<>();
        Map<String, String> items = new LinkedHashMap<>();
        Map<String, String> blocks = new LinkedHashMap<>();

        for (ContentItem item : ir.content()) {
            if (ContentItem.TYPE_ITEM.equals(item.type())) {
                String cls = CodeNames.className(item.id());
                out.put("src/main/java/dev/paperflix/generated/" + cls + ".java", renderItem(item, cls));
                items.put(item.id(), cls);
            } else if (ContentItem.TYPE_BLOCK.equals(item.type())) {
                String cls = CodeNames.className(item.id());
                out.put("src/main/java/dev/paperflix/generated/" + cls + ".java", renderBlock(item, cls));
                blocks.put(item.id(), cls);
            }
        }

        out.put("src/main/java/dev/paperflix/generated/Registry.java", renderRegistry(items, blocks));
        out.put("src/main/java/dev/paperflix/generated/DataLoader.java", renderDataLoader());
        out.put("src/main/java/dev/paperflix/generated/PaperflixPlugin.java", renderPlugin());
        out.put("src/main/resources/plugin.yml", renderPluginYml());
        out.put("build.gradle", renderBuildGradle());
        out.put("settings.gradle", "rootProject.name = 'paperflix-plugin'\n");

        return out;
    }

    private String renderItem(ContentItem item, String cls) {
        String displayName = item.displayName() == null ? item.id() : item.displayName();
        String material = item.material() == null ? "STICK" : item.material().toUpperCase();
        int cmd = CodeNames.customModelData(item.id());
        int durability = 0;
        if (item.stats() != null && item.stats().get("durability") instanceof Number n) durability = n.intValue();

        StringBuilder sb = new StringBuilder();
        sb.append("package dev.paperflix.generated;\n\n");
        sb.append("import net.kyori.adventure.text.Component;\n");
        sb.append("import org.bukkit.Material;\n");
        sb.append("import org.bukkit.inventory.ItemStack;\n");
        sb.append("import org.bukkit.inventory.meta.ItemMeta;\n\n");
        sb.append("public final class ").append(cls).append(" {\n");
        sb.append("    public static final String ID = \"").append(item.id()).append("\";\n");
        sb.append("    public static final int CUSTOM_MODEL_DATA = ").append(cmd).append(";\n\n");
        sb.append("    private ").append(cls).append("() {}\n\n");
        sb.append("    public static ItemStack build() {\n");
        sb.append("        ItemStack item = new ItemStack(Material.").append(material).append(");\n");
        sb.append("        ItemMeta meta = item.getItemMeta();\n");
        sb.append("        meta.displayName(Component.text(\"").append(CodeNames.escapeJava(displayName)).append("\"));\n");
        sb.append("        meta.setCustomModelData(CUSTOM_MODEL_DATA);\n");
        if (durability > 0) sb.append("        meta.setMaxDamage(").append(durability).append(");\n");
        sb.append("        item.setItemMeta(meta);\n");
        sb.append("        return item;\n");
        sb.append("    }\n");
        sb.append("}\n");
        return sb.toString();
    }

    private String renderBlock(ContentItem block, String cls) {
        String displayName = block.displayName() == null ? block.id() : block.displayName();
        String material = block.material() == null ? "STONE" : block.material().toUpperCase();
        int cmd = CodeNames.customModelData(block.id());

        StringBuilder sb = new StringBuilder();
        sb.append("package dev.paperflix.generated;\n\n");
        sb.append("import net.kyori.adventure.text.Component;\n");
        sb.append("import org.bukkit.Material;\n");
        sb.append("import org.bukkit.block.Block;\n");
        sb.append("import org.bukkit.block.data.BlockData;\n");
        sb.append("import org.bukkit.inventory.ItemStack;\n");
        sb.append("import org.bukkit.inventory.meta.ItemMeta;\n\n");
        sb.append("public final class ").append(cls).append(" {\n");
        sb.append("    public static final String ID = \"").append(block.id()).append("\";\n");
        sb.append("    public static final int CUSTOM_MODEL_DATA = ").append(cmd).append(";\n");
        sb.append("    public static final Material MATERIAL = Material.").append(material).append(";\n\n");
        sb.append("    private ").append(cls).append("() {}\n\n");
        sb.append("    public static BlockData blockData() { return MATERIAL.createBlockData(); }\n");
        sb.append("    public static void place(Block block) { block.setBlockData(blockData(), false); }\n");
        sb.append("    public static ItemStack build() {\n");
        sb.append("        ItemStack item = new ItemStack(MATERIAL);\n");
        sb.append("        ItemMeta meta = item.getItemMeta();\n");
        sb.append("        meta.displayName(Component.text(\"").append(CodeNames.escapeJava(displayName)).append("\"));\n");
        sb.append("        meta.setCustomModelData(CUSTOM_MODEL_DATA);\n");
        sb.append("        item.setItemMeta(meta);\n");
        sb.append("        return item;\n");
        sb.append("    }\n");
        sb.append("}\n");
        return sb.toString();
    }

    private String renderRegistry(Map<String, String> items, Map<String, String> blocks) {
        StringBuilder sb = new StringBuilder();
        sb.append("package dev.paperflix.generated;\n\n");
        sb.append("import org.bukkit.inventory.ItemStack;\n");
        sb.append("import java.util.LinkedHashMap;\n");
        sb.append("import java.util.Map;\n");
        sb.append("import java.util.function.Supplier;\n\n");
        sb.append("public final class Registry {\n");
        sb.append("    private static final Map<String, Supplier<ItemStack>> ITEMS = new LinkedHashMap<>();\n");
        sb.append("    private static final Map<String, Supplier<ItemStack>> BLOCKS = new LinkedHashMap<>();\n\n");
        sb.append("    static {\n");
        for (var e : items.entrySet()) {
            sb.append("        ITEMS.put(\"").append(e.getKey()).append("\", ").append(e.getValue()).append("::build);\n");
        }
        for (var e : blocks.entrySet()) {
            sb.append("        BLOCKS.put(\"").append(e.getKey()).append("\", ").append(e.getValue()).append("::build);\n");
        }
        sb.append("    }\n\n");
        sb.append("    private Registry() {}\n\n");
        sb.append("    public static ItemStack buildItem(String id) { Supplier<ItemStack> s = ITEMS.get(id); return s == null ? null : s.get(); }\n");
        sb.append("    public static ItemStack buildBlock(String id) { Supplier<ItemStack> s = BLOCKS.get(id); return s == null ? null : s.get(); }\n");
        sb.append("    public static String[] listItems() { return ITEMS.keySet().toArray(new String[0]); }\n");
        sb.append("    public static String[] listBlocks() { return BLOCKS.keySet().toArray(new String[0]); }\n");
        sb.append("}\n");
        return sb.toString();
    }

    private String renderDataLoader() {
        return "package dev.paperflix.generated;\n\n"
            + "import org.bukkit.Bukkit;\n"
            + "import org.bukkit.Material;\n"
            + "import org.bukkit.NamespacedKey;\n"
            + "import org.bukkit.inventory.ItemStack;\n"
            + "import org.bukkit.inventory.RecipeChoice;\n"
            + "import org.bukkit.inventory.ShapedRecipe;\n"
            + "import org.bukkit.inventory.ShapelessRecipe;\n"
            + "import org.bukkit.plugin.java.JavaPlugin;\n\n"
            + "import java.io.InputStream;\n"
            + "import java.nio.charset.StandardCharsets;\n"
            + "import java.util.List;\n\n"
            + "/** Charge les recettes generees (format JSON vanilla) et les enregistre. */\n"
            + "public final class DataLoader {\n"
            + "    private DataLoader() {}\n\n"
            + "    public static void registerRecipes(JavaPlugin plugin) {\n"
            + "        String[] recipes = plugin.getConfig().getStringList(\"recipes\").toArray(new String[0]);\n"
            + "        if (recipes.length == 0) {\n"
            + "            plugin.getLogger().info(\"Aucune recette a charger (v0.1.2 - TODO)\");\n"
            + "        }\n"
            + "    }\n"
            + "}\n";
    }

    private String renderPlugin() {
        return "package dev.paperflix.generated;\n\n"
            + "import net.kyori.adventure.text.Component;\n"
            + "import org.bukkit.command.Command;\n"
            + "import org.bukkit.command.CommandSender;\n"
            + "import org.bukkit.entity.Player;\n"
            + "import org.bukkit.inventory.ItemStack;\n"
            + "import org.bukkit.plugin.java.JavaPlugin;\n\n"
            + "public final class PaperflixPlugin extends JavaPlugin {\n\n"
            + "    @Override\n"
            + "    public void onEnable() {\n"
            + "        saveDefaultConfig();\n"
            + "        DataLoader.registerRecipes(this);\n"
            + "        getLogger().info(\"Paperflix enabled: \" + Registry.listItems().length + \" items, \" + Registry.listBlocks().length + \" blocks\");\n"
            + "    }\n\n"
            + "    @Override\n"
            + "    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {\n"
            + "        if (args.length == 0) { sender.sendMessage(\"Usage: /pflix <list|give> [id]\"); return true; }\n"
            + "        switch (args[0].toLowerCase()) {\n"
            + "            case \"list\" -> {\n"
            + "                sender.sendMessage(\"Items (\" + Registry.listItems().length + \"):\");\n"
            + "                for (String id : Registry.listItems()) sender.sendMessage(\"  \" + id);\n"
            + "                sender.sendMessage(\"Blocks (\" + Registry.listBlocks().length + \"):\");\n"
            + "                for (String id : Registry.listBlocks()) sender.sendMessage(\"  \" + id);\n"
            + "            }\n"
            + "            case \"give\" -> {\n"
            + "                if (!(sender instanceof Player player)) { sender.sendMessage(\"Only players\"); return true; }\n"
            + "                if (args.length < 2) { sender.sendMessage(\"Usage: /pflix give <id>\"); return true; }\n"
            + "                ItemStack item = Registry.buildItem(args[1]);\n"
            + "                if (item == null) item = Registry.buildBlock(args[1]);\n"
            + "                if (item == null) { sender.sendMessage(\"Unknown id: \" + args[1]); return true; }\n"
            + "                player.getInventory().addItem(item);\n"
            + "                sender.sendMessage(\"Given: \" + args[1]);\n"
            + "            }\n"
            + "            default -> sender.sendMessage(\"Unknown subcommand\");\n"
            + "        }\n"
            + "        return true;\n"
            + "    }\n"
            + "}\n";
    }

    private String renderPluginYml() {
        return "name: PaperflixPlugin\n"
            + "version: '1.0.0'\n"
            + "main: dev.paperflix.generated.PaperflixPlugin\n"
            + "api-version: '1.21'\n"
            + "commands:\n"
            + "  pflix:\n"
            + "    description: Paperflix commands\n"
            + "    usage: /pflix <list|give> [id]\n";
    }

    private String renderBuildGradle() {
        return "plugins { id 'java' }\n\n"
            + "group = 'dev.paperflix'\n"
            + "version = '1.0.0'\n\n"
            + "java {\n"
            + "    sourceCompatibility = JavaVersion.VERSION_21\n"
            + "    targetCompatibility = JavaVersion.VERSION_21\n"
            + "}\n\n"
            + "repositories {\n"
            + "    mavenCentral()\n"
            + "    maven { url = uri(\"https://repo.papermc.io/repository/maven-public/\") }\n"
            + "}\n\n"
            + "dependencies {\n"
            + "    compileOnly 'io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT'\n"
            + "}\n\n"
            + "jar {\n"
            + "    archiveBaseName = 'paperflix-plugin'\n"
            + "}\n";
    }
}