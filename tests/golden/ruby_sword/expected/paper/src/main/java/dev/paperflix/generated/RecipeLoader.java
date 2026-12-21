package dev.paperflix.generated;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.SmokingRecipe;
import org.bukkit.inventory.CampfireRecipe;
import org.bukkit.inventory.StonecuttingRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public final class RecipeLoader {
    private static final Map<String, Material> CUSTOM_TO_VANILLA = new HashMap<>();

    static {
        CUSTOM_TO_VANILLA.put("mymod:ruby_sword", RubySword.MATERIAL_FOR_RECIPE);
    }

    private RecipeLoader() {}

    public static int loadAll(JavaPlugin plugin) {
        int loaded = 0;
        plugin.getLogger().info("RecipeLoader: " + loaded + "/0 recettes enregistrees");
        return loaded;
    }

    private static RecipeChoice choiceFor(String id, JavaPlugin plugin) {
        if (id.startsWith("#")) {
            String tag = id.substring(1);
            if (tag.equals("minecraft:planks")) return new RecipeChoice.MaterialChoice(Tag.PLANKS);
            if (tag.equals("minecraft:logs")) return new RecipeChoice.MaterialChoice(Tag.LOGS);
            if (tag.equals("minecraft:coals")) return new RecipeChoice.MaterialChoice(Tag.ITEMS_COALS);
            if (tag.equals("minecraft:stone_tool_materials")) return new RecipeChoice.MaterialChoice(Material.COBBLESTONE, Material.STONE, Material.STONE_BRICKS);
            if (tag.equals("minecraft:stone_crafting_materials")) return new RecipeChoice.MaterialChoice(Material.COBBLESTONE, Material.STONE);
            if (tag.equals("minecraft:wooden_tool_materials")) return new RecipeChoice.MaterialChoice(Tag.PLANKS);
            if (tag.equals("minecraft:iron_ingots")) return new RecipeChoice.MaterialChoice(Material.IRON_INGOT);
            if (tag.equals("minecraft:gold_ingots")) return new RecipeChoice.MaterialChoice(Material.GOLD_INGOT);
            if (tag.equals("minecraft:eggs")) return new RecipeChoice.MaterialChoice(Material.EGG);
            if (tag.equals("c:crops/wheat")) return new RecipeChoice.MaterialChoice(Material.WHEAT);
            if (tag.equals("c:crops/tomato")) return new RecipeChoice.MaterialChoice(Material.APPLE);
            if (tag.equals("c:crops/onion")) return new RecipeChoice.MaterialChoice(Material.APPLE);
            if (tag.equals("c:crops/cabbage")) return new RecipeChoice.MaterialChoice(Material.APPLE);
            if (tag.equals("c:crops/rice")) return new RecipeChoice.MaterialChoice(Material.WHEAT);
            if (tag.equals("c:ingots/iron")) return new RecipeChoice.MaterialChoice(Material.IRON_INGOT);
            if (tag.equals("c:ingots/copper")) return new RecipeChoice.MaterialChoice(Material.COPPER_INGOT);
            if (tag.equals("c:ingots/gold")) return new RecipeChoice.MaterialChoice(Material.GOLD_INGOT);
            if (tag.equals("c:ingots/netherite")) return new RecipeChoice.MaterialChoice(Material.NETHERITE_INGOT);
            if (tag.equals("c:foods/cooked_bacon")) return new RecipeChoice.MaterialChoice(Material.COOKED_PORKCHOP);
            if (tag.equals("c:foods/bread")) return new RecipeChoice.MaterialChoice(Material.BREAD);
            if (tag.equals("c:foods/cooked_egg")) return new RecipeChoice.MaterialChoice(Material.EGG);
            if (tag.equals("c:foods/cooked_meat")) return new RecipeChoice.MaterialChoice(Material.COOKED_BEEF, Material.COOKED_CHICKEN, Material.COOKED_PORKCHOP, Material.COOKED_MUTTON);
            if (tag.equals("c:foods/raw_meat")) return new RecipeChoice.MaterialChoice(Material.BEEF, Material.CHICKEN, Material.PORKCHOP, Material.MUTTON);
            if (tag.equals("c:foods/raw_fish")) return new RecipeChoice.MaterialChoice(Material.COD, Material.SALMON);
            if (tag.equals("c:foods/cooked_fish")) return new RecipeChoice.MaterialChoice(Material.COOKED_COD, Material.COOKED_SALMON);
            if (tag.equals("c:foods/leafy_green")) return new RecipeChoice.MaterialChoice(Material.KELP);
            if (tag.equals("c:foods/vegetable")) return new RecipeChoice.MaterialChoice(Material.CARROT, Material.POTATO, Material.BEETROOT);
            if (tag.equals("c:foods/fruit")) return new RecipeChoice.MaterialChoice(Material.APPLE, Material.SWEET_BERRIES, Material.GLOW_BERRIES, Material.MELON_SLICE);
            if (tag.equals("c:foods/berry")) return new RecipeChoice.MaterialChoice(Material.SWEET_BERRIES, Material.GLOW_BERRIES);
            if (tag.equals("c:drinks/milk")) return new RecipeChoice.MaterialChoice(Material.MILK_BUCKET);
            if (tag.equals("c:drinks/water")) return new RecipeChoice.MaterialChoice(Material.WATER_BUCKET);
            if (tag.equals("c:drinks/honey")) return new RecipeChoice.MaterialChoice(Material.HONEY_BOTTLE);
            if (tag.equals("c:buckets/water")) return new RecipeChoice.MaterialChoice(Material.WATER_BUCKET);
            if (tag.equals("c:buckets/milk")) return new RecipeChoice.MaterialChoice(Material.MILK_BUCKET);
            if (tag.equals("c:eggs")) return new RecipeChoice.MaterialChoice(Material.EGG);
            if (tag.equals("c:seeds")) return new RecipeChoice.MaterialChoice(Material.WHEAT_SEEDS, Material.BEETROOT_SEEDS, Material.PUMPKIN_SEEDS, Material.MELON_SEEDS);
            return null;
        }
        if (id.startsWith("minecraft:")) {
            Material m = Material.matchMaterial(id.substring("minecraft:".length()).toUpperCase());
            if (m == null) return null;
            return new RecipeChoice.MaterialChoice(m);
        }
        Material custom = CUSTOM_TO_VANILLA.get(id);
        if (custom != null) return new RecipeChoice.MaterialChoice(custom);
        return null;
    }

    private static ItemStack resultFor(String id, int count) {
        if (id.startsWith("minecraft:")) {
            Material m = Material.matchMaterial(id.substring("minecraft:".length()).toUpperCase());
            if (m == null) return null;
            return new ItemStack(m, count);
        }
        ItemStack custom = Registry.buildItem(id);
        if (custom == null) custom = Registry.buildBlock(id);
        if (custom == null) return null;
        custom.setAmount(count);
        return custom;
    }
}
