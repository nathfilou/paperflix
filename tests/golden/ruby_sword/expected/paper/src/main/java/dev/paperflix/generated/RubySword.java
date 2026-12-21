package dev.paperflix.generated;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class RubySword {
    public static final String ID = "mymod:ruby_sword";
    public static final int CUSTOM_MODEL_DATA = 3748;
    public static final Material MATERIAL_FOR_RECIPE = Material.DIAMOND_SWORD;

    private RubySword() {}

    public static ItemStack build() {
        ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("\u00c9p\u00e9e de rubis"));
        meta.setCustomModelData(CUSTOM_MODEL_DATA);
        meta.setMaxDamage(1500);
        item.setItemMeta(meta);
        return item;
    }
}
