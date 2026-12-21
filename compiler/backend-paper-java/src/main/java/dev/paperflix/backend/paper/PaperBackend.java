package dev.paperflix.backend.paper;

import dev.paperflix.core.codegen.Backend;
import dev.paperflix.core.codegen.CodeNames;
import dev.paperflix.core.ir.ContentItem;
import dev.paperflix.core.ir.Ir;
import dev.paperflix.core.ir.Recipe;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PaperBackend implements Backend {
    @Override public String name() { return "paper"; }

    @Override
    public Map<String, String> generate(Ir ir) {
        Map<String, String> out = new LinkedHashMap<>();
        Map<String, String> items = new LinkedHashMap<>();
        Map<String, String> blocks = new LinkedHashMap<>();
        Map<String, String> classById = new LinkedHashMap<>();

        for (ContentItem item : ir.content()) {
            if (ContentItem.TYPE_ITEM.equals(item.type())) {
                String cls = CodeNames.className(item.id());
                out.put("src/main/java/dev/paperflix/generated/" + cls + ".java", renderItem(item, cls));
                items.put(item.id(), cls);
                classById.put(item.id(), cls);
            } else if (ContentItem.TYPE_BLOCK.equals(item.type())) {
                String cls = CodeNames.className(item.id());
                out.put("src/main/java/dev/paperflix/generated/" + cls + ".java", renderBlock(item, cls));
                blocks.put(item.id(), cls);
                classById.put(item.id(), cls);
            }
        }

        out.put("src/main/java/dev/paperflix/generated/Registry.java", renderRegistry(items, blocks));
        out.put("src/main/java/dev/paperflix/generated/RecipeLoader.java", renderRecipeLoader(ir.recipes(), classById));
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
        sb.append("    public static final int CUSTOM_MODEL_DATA = ").append(cmd).append(";\n");
        sb.append("    public static final Material MATERIAL_FOR_RECIPE = Material.").append(material).append(";\n\n");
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
        sb.append("    public static final Material MATERIAL = Material.").append(material).append(";\n");
        sb.append("    public static final Material MATERIAL_FOR_RECIPE = MATERIAL;\n\n");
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

    private String renderRecipeLoader(List<Recipe> recipes, Map<String, String> classById) {
        StringBuilder sb = new StringBuilder();
        sb.append("package dev.paperflix.generated;\n\n");
        sb.append("import org.bukkit.Material;\n");
        sb.append("import org.bukkit.NamespacedKey;\n");
        sb.append("import org.bukkit.Tag;\n");
        sb.append("import org.bukkit.inventory.ItemStack;\n");
        sb.append("import org.bukkit.inventory.RecipeChoice;\n");
        sb.append("import org.bukkit.inventory.ShapedRecipe;\n");
        sb.append("import org.bukkit.inventory.ShapelessRecipe;\n");
        sb.append("import org.bukkit.inventory.FurnaceRecipe;\n");
        sb.append("import org.bukkit.inventory.BlastingRecipe;\n");
        sb.append("import org.bukkit.inventory.SmokingRecipe;\n");
        sb.append("import org.bukkit.inventory.CampfireRecipe;\n");
        sb.append("import org.bukkit.inventory.StonecuttingRecipe;\n");
        sb.append("import org.bukkit.plugin.java.JavaPlugin;\n\n");
        sb.append("import java.util.HashMap;\n");
        sb.append("import java.util.Map;\n\n");
        sb.append("public final class RecipeLoader {\n");
        sb.append("    private static final Map<String, Material> CUSTOM_TO_VANILLA = new HashMap<>();\n\n");
        sb.append("    static {\n");
        for (var e : classById.entrySet()) {
            sb.append("        CUSTOM_TO_VANILLA.put(\"").append(e.getKey()).append("\", ").append(e.getValue()).append(".MATERIAL_FOR_RECIPE);\n");
        }
        sb.append("    }\n\n");
        sb.append("    private RecipeLoader() {}\n\n");
        sb.append("    public static int loadAll(JavaPlugin plugin) {\n");
        sb.append("        int loaded = 0;\n");
        for (int i = 0; i < recipes.size(); i++) {
            Recipe r = recipes.get(i);
            String call = renderRecipeCall(r, i);
            if (call != null) sb.append("        if (").append(call).append(") loaded++;\n");
        }
        sb.append("        plugin.getLogger().info(\"RecipeLoader: \" + loaded + \"/").append(recipes.size()).append(" recettes enregistrees\");\n");
        sb.append("        return loaded;\n");
        sb.append("    }\n\n");

        for (int i = 0; i < recipes.size(); i++) {
            Recipe r = recipes.get(i);
            String body = renderRecipeBody(r, i);
            if (body != null) sb.append(body).append("\n");
        }

        sb.append("    private static RecipeChoice choiceFor(String id, JavaPlugin plugin) {\n");
        sb.append("        if (id.startsWith(\"#\")) {\n");
        sb.append("            String tag = id.substring(1);\n");
        sb.append("            if (tag.equals(\"minecraft:planks\")) return new RecipeChoice.MaterialChoice(Tag.PLANKS);\n");
        sb.append("            if (tag.equals(\"minecraft:logs\")) return new RecipeChoice.MaterialChoice(Tag.LOGS);\n");
        sb.append("            if (tag.equals(\"minecraft:coals\")) return new RecipeChoice.MaterialChoice(Tag.ITEMS_COALS);\n");
        sb.append("            if (tag.equals(\"minecraft:stone_tool_materials\")) return new RecipeChoice.MaterialChoice(Material.COBBLESTONE, Material.STONE, Material.STONE_BRICKS);\n");
        sb.append("            if (tag.equals(\"minecraft:stone_crafting_materials\")) return new RecipeChoice.MaterialChoice(Material.COBBLESTONE, Material.STONE);\n");
        sb.append("            if (tag.equals(\"minecraft:wooden_tool_materials\")) return new RecipeChoice.MaterialChoice(Tag.PLANKS);\n");
        sb.append("            if (tag.equals(\"minecraft:iron_ingots\")) return new RecipeChoice.MaterialChoice(Material.IRON_INGOT);\n");
        sb.append("            if (tag.equals(\"minecraft:gold_ingots\")) return new RecipeChoice.MaterialChoice(Material.GOLD_INGOT);\n");
        sb.append("            if (tag.equals(\"minecraft:eggs\")) return new RecipeChoice.MaterialChoice(Material.EGG);\n");
        sb.append("            if (tag.equals(\"c:crops/wheat\")) return new RecipeChoice.MaterialChoice(Material.WHEAT);\n");
        sb.append("            if (tag.equals(\"c:crops/tomato\")) return new RecipeChoice.MaterialChoice(Material.APPLE);\n");
        sb.append("            if (tag.equals(\"c:crops/onion\")) return new RecipeChoice.MaterialChoice(Material.APPLE);\n");
        sb.append("            if (tag.equals(\"c:crops/cabbage\")) return new RecipeChoice.MaterialChoice(Material.APPLE);\n");
        sb.append("            if (tag.equals(\"c:crops/rice\")) return new RecipeChoice.MaterialChoice(Material.WHEAT);\n");
        sb.append("            if (tag.equals(\"c:ingots/iron\")) return new RecipeChoice.MaterialChoice(Material.IRON_INGOT);\n");
        sb.append("            if (tag.equals(\"c:ingots/copper\")) return new RecipeChoice.MaterialChoice(Material.COPPER_INGOT);\n");
        sb.append("            if (tag.equals(\"c:ingots/gold\")) return new RecipeChoice.MaterialChoice(Material.GOLD_INGOT);\n");
        sb.append("            if (tag.equals(\"c:ingots/netherite\")) return new RecipeChoice.MaterialChoice(Material.NETHERITE_INGOT);\n");
        sb.append("            if (tag.equals(\"c:foods/cooked_bacon\")) return new RecipeChoice.MaterialChoice(Material.COOKED_PORKCHOP);\n");
        sb.append("            if (tag.equals(\"c:foods/bread\")) return new RecipeChoice.MaterialChoice(Material.BREAD);\n");
        sb.append("            if (tag.equals(\"c:foods/cooked_egg\")) return new RecipeChoice.MaterialChoice(Material.EGG);\n");
        sb.append("            if (tag.equals(\"c:foods/cooked_meat\")) return new RecipeChoice.MaterialChoice(Material.COOKED_BEEF, Material.COOKED_CHICKEN, Material.COOKED_PORKCHOP, Material.COOKED_MUTTON);\n");
        sb.append("            if (tag.equals(\"c:foods/raw_meat\")) return new RecipeChoice.MaterialChoice(Material.BEEF, Material.CHICKEN, Material.PORKCHOP, Material.MUTTON);\n");
        sb.append("            if (tag.equals(\"c:foods/raw_fish\")) return new RecipeChoice.MaterialChoice(Material.COD, Material.SALMON);\n");
        sb.append("            if (tag.equals(\"c:foods/cooked_fish\")) return new RecipeChoice.MaterialChoice(Material.COOKED_COD, Material.COOKED_SALMON);\n");
        sb.append("            if (tag.equals(\"c:foods/leafy_green\")) return new RecipeChoice.MaterialChoice(Material.KELP);\n");
        sb.append("            if (tag.equals(\"c:foods/vegetable\")) return new RecipeChoice.MaterialChoice(Material.CARROT, Material.POTATO, Material.BEETROOT);\n");
        sb.append("            if (tag.equals(\"c:foods/fruit\")) return new RecipeChoice.MaterialChoice(Material.APPLE, Material.SWEET_BERRIES, Material.GLOW_BERRIES, Material.MELON_SLICE);\n");
        sb.append("            if (tag.equals(\"c:foods/berry\")) return new RecipeChoice.MaterialChoice(Material.SWEET_BERRIES, Material.GLOW_BERRIES);\n");
        sb.append("            if (tag.equals(\"c:drinks/milk\")) return new RecipeChoice.MaterialChoice(Material.MILK_BUCKET);\n");
        sb.append("            if (tag.equals(\"c:drinks/water\")) return new RecipeChoice.MaterialChoice(Material.WATER_BUCKET);\n");
        sb.append("            if (tag.equals(\"c:drinks/honey\")) return new RecipeChoice.MaterialChoice(Material.HONEY_BOTTLE);\n");
        sb.append("            if (tag.equals(\"c:buckets/water\")) return new RecipeChoice.MaterialChoice(Material.WATER_BUCKET);\n");
        sb.append("            if (tag.equals(\"c:buckets/milk\")) return new RecipeChoice.MaterialChoice(Material.MILK_BUCKET);\n");
        sb.append("            if (tag.equals(\"c:eggs\")) return new RecipeChoice.MaterialChoice(Material.EGG);\n");
        sb.append("            if (tag.equals(\"c:seeds\")) return new RecipeChoice.MaterialChoice(Material.WHEAT_SEEDS, Material.BEETROOT_SEEDS, Material.PUMPKIN_SEEDS, Material.MELON_SEEDS);\n");
        sb.append("            return null;\n");
        sb.append("        }\n");
        sb.append("        if (id.startsWith(\"minecraft:\")) {\n");
        sb.append("            Material m = Material.matchMaterial(id.substring(\"minecraft:\".length()).toUpperCase());\n");
        sb.append("            if (m == null) return null;\n");
        sb.append("            return new RecipeChoice.MaterialChoice(m);\n");
        sb.append("        }\n");
        sb.append("        Material custom = CUSTOM_TO_VANILLA.get(id);\n");
        sb.append("        if (custom != null) return new RecipeChoice.MaterialChoice(custom);\n");
        sb.append("        return null;\n");
        sb.append("    }\n\n");
        sb.append("    private static ItemStack resultFor(String id, int count) {\n");
        sb.append("        if (id.startsWith(\"minecraft:\")) {\n");
        sb.append("            Material m = Material.matchMaterial(id.substring(\"minecraft:\".length()).toUpperCase());\n");
        sb.append("            if (m == null) return null;\n");
        sb.append("            return new ItemStack(m, count);\n");
        sb.append("        }\n");
        sb.append("        ItemStack custom = Registry.buildItem(id);\n");
        sb.append("        if (custom == null) custom = Registry.buildBlock(id);\n");
        sb.append("        if (custom == null) return null;\n");
        sb.append("        custom.setAmount(count);\n");
        sb.append("        return custom;\n");
        sb.append("    }\n");
        sb.append("}\n");
        return sb.toString();
    }

    private String renderRecipeCall(Recipe r, int idx) {
        return switch (r.type()) {
            case Recipe.SHAPED, Recipe.SHAPELESS, Recipe.SMELTING, Recipe.BLASTING,
                 Recipe.SMOKING, Recipe.CAMPFIRE, Recipe.STONECUTTING -> "register_" + idx + "(plugin)";
            default -> null;
        };
    }

    private String renderRecipeBody(Recipe r, int idx) {
        String keyName = sanitizeKey(r.id());
        return switch (r.type()) {
            case Recipe.SHAPED -> renderShaped(r, idx, keyName);
            case Recipe.SHAPELESS -> renderShapeless(r, idx, keyName);
            case Recipe.SMELTING, Recipe.BLASTING, Recipe.SMOKING, Recipe.CAMPFIRE -> renderCooking(r, idx, keyName);
            case Recipe.STONECUTTING -> renderStonecutting(r, idx, keyName);
            default -> null;
        };
    }

    private String renderShaped(Recipe r, int idx, String keyName) {
        if (r.pattern() == null || r.pattern().isEmpty() || r.key() == null) return null;
        if (r.result() == null || r.result().item().isEmpty()) return null;

        StringBuilder sb = new StringBuilder();
        sb.append("    private static boolean register_").append(idx).append("(JavaPlugin plugin) {\n");
        sb.append("        try {\n");
        sb.append("            NamespacedKey key = new NamespacedKey(plugin, \"pf_").append(keyName).append("\");\n");
        sb.append("            ItemStack result = resultFor(\"").append(CodeNames.escapeJava(r.result().item())).append("\", ").append(r.result().count()).append(");\n");
        sb.append("            if (result == null) return false;\n");
        sb.append("            ShapedRecipe recipe = new ShapedRecipe(key, result);\n");
        sb.append("            recipe.shape(");
        for (int i = 0; i < r.pattern().size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append("\"").append(CodeNames.escapeJava(r.pattern().get(i))).append("\"");
        }
        sb.append(");\n");
        int ki = 0;
        for (var e : r.key().entrySet()) {
            String k = e.getKey();
            char ch = k.charAt(0);
            sb.append("            RecipeChoice ch_").append(ki).append(" = choiceFor(\"").append(CodeNames.escapeJava(e.getValue())).append("\", plugin);\n");
            sb.append("            if (ch_").append(ki).append(" == null) return false;\n");
            sb.append("            recipe.setIngredient('").append(escapeChar(ch)).append("', ch_").append(ki).append(");\n");
            ki++;
        }
        sb.append("            plugin.getServer().addRecipe(recipe);\n");
        sb.append("            return true;\n");
        sb.append("        } catch (Exception e) { plugin.getLogger().warning(\"Recipe failed: ").append(CodeNames.escapeJava(r.id())).append("\" + e.getMessage()); return false; }\n");
        sb.append("    }\n");
        return sb.toString();
    }

    private String renderShapeless(Recipe r, int idx, String keyName) {
        if (r.ingredients() == null || r.ingredients().isEmpty()) return null;
        if (r.result() == null || r.result().item().isEmpty()) return null;

        StringBuilder sb = new StringBuilder();
        sb.append("    private static boolean register_").append(idx).append("(JavaPlugin plugin) {\n");
        sb.append("        try {\n");
        sb.append("            NamespacedKey key = new NamespacedKey(plugin, \"pf_").append(keyName).append("\");\n");
        sb.append("            ItemStack result = resultFor(\"").append(CodeNames.escapeJava(r.result().item())).append("\", ").append(r.result().count()).append(");\n");
        sb.append("            if (result == null) return false;\n");
        sb.append("            ShapelessRecipe recipe = new ShapelessRecipe(key, result);\n");
        int i = 0;
        for (String ing : r.ingredients()) {
            sb.append("            RecipeChoice ch_").append(i).append(" = choiceFor(\"").append(CodeNames.escapeJava(ing)).append("\", plugin);\n");
            sb.append("            if (ch_").append(i).append(" == null) return false;\n");
            sb.append("            recipe.addIngredient(ch_").append(i).append(");\n");
            i++;
        }
        sb.append("            plugin.getServer().addRecipe(recipe);\n");
        sb.append("            return true;\n");
        sb.append("        } catch (Exception e) { plugin.getLogger().warning(\"Recipe failed: ").append(CodeNames.escapeJava(r.id())).append("\" + e.getMessage()); return false; }\n");
        sb.append("    }\n");
        return sb.toString();
    }

    private String renderCooking(Recipe r, int idx, String keyName) {
        if (r.ingredient() == null || r.result() == null || r.result().item().isEmpty()) return null;

        String recipeClass = switch (r.type()) {
            case Recipe.SMELTING -> "FurnaceRecipe";
            case Recipe.BLASTING -> "BlastingRecipe";
            case Recipe.SMOKING -> "SmokingRecipe";
            case Recipe.CAMPFIRE -> "CampfireRecipe";
            default -> null;
        };
        if (recipeClass == null) return null;

        int cookingTime = r.cookingTime() == null ? 200 : r.cookingTime();
        float xp = r.experience() == null ? 0f : r.experience();

        StringBuilder sb = new StringBuilder();
        sb.append("    private static boolean register_").append(idx).append("(JavaPlugin plugin) {\n");
        sb.append("        try {\n");
        sb.append("            NamespacedKey key = new NamespacedKey(plugin, \"pf_").append(keyName).append("\");\n");
        sb.append("            ItemStack result = resultFor(\"").append(CodeNames.escapeJava(r.result().item())).append("\", ").append(r.result().count()).append(");\n");
        sb.append("            if (result == null) return false;\n");
        sb.append("            RecipeChoice choice = choiceFor(\"").append(CodeNames.escapeJava(r.ingredient())).append("\", plugin);\n");
        sb.append("            if (choice == null) return false;\n");
        sb.append("            plugin.getServer().addRecipe(new ").append(recipeClass).append("(key, result, choice, ").append(xp).append("f, ").append(cookingTime).append("));\n");
        sb.append("            return true;\n");
        sb.append("        } catch (Exception e) { plugin.getLogger().warning(\"Recipe failed: ").append(CodeNames.escapeJava(r.id())).append("\" + e.getMessage()); return false; }\n");
        sb.append("    }\n");
        return sb.toString();
    }

    private String renderStonecutting(Recipe r, int idx, String keyName) {
        if (r.ingredient() == null || r.result() == null || r.result().item().isEmpty()) return null;

        StringBuilder sb = new StringBuilder();
        sb.append("    private static boolean register_").append(idx).append("(JavaPlugin plugin) {\n");
        sb.append("        try {\n");
        sb.append("            NamespacedKey key = new NamespacedKey(plugin, \"pf_").append(keyName).append("\");\n");
        sb.append("            ItemStack result = resultFor(\"").append(CodeNames.escapeJava(r.result().item())).append("\", ").append(r.result().count()).append(");\n");
        sb.append("            if (result == null) return false;\n");
        sb.append("            RecipeChoice choice = choiceFor(\"").append(CodeNames.escapeJava(r.ingredient())).append("\", plugin);\n");
        sb.append("            if (choice == null) return false;\n");
        sb.append("            plugin.getServer().addRecipe(new StonecuttingRecipe(key, result, choice));\n");
        sb.append("            return true;\n");
        sb.append("        } catch (Exception e) { plugin.getLogger().warning(\"Recipe failed: ").append(CodeNames.escapeJava(r.id())).append("\" + e.getMessage()); return false; }\n");
        sb.append("    }\n");
        return sb.toString();
    }

    private String sanitizeKey(String id) {
        return id.replaceAll("[^a-z0-9_]", "_");
    }

    private static String escapeChar(char c) {
        return switch (c) {
            case '\'' -> "\\'";
            case '\\' -> "\\\\";
            default -> String.valueOf(c);
        };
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
            + "        int recipes = RecipeLoader.loadAll(this);\n"
            + "        getLogger().info(\"Paperflix enabled: \" + Registry.listItems().length + \" items, \" + Registry.listBlocks().length + \" blocks, \" + recipes + \" recipes\");\n"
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