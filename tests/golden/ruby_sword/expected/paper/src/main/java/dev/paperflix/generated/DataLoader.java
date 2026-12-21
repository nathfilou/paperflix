package dev.paperflix.generated;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Charge les recettes generees (format JSON vanilla) et les enregistre. */
public final class DataLoader {
    private DataLoader() {}

    public static void registerRecipes(JavaPlugin plugin) {
        String[] recipes = plugin.getConfig().getStringList("recipes").toArray(new String[0]);
        if (recipes.length == 0) {
            plugin.getLogger().info("Aucune recette a charger (v0.1.2 - TODO)");
        }
    }
}
