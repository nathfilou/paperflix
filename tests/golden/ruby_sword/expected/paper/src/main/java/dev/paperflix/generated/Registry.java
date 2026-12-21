package dev.paperflix.generated;

import org.bukkit.inventory.ItemStack;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class Registry {
    private static final Map<String, Supplier<ItemStack>> ITEMS = new LinkedHashMap<>();
    private static final Map<String, Supplier<ItemStack>> BLOCKS = new LinkedHashMap<>();

    static {
        ITEMS.put("mymod:ruby_sword", RubySword::build);
    }

    private Registry() {}

    public static ItemStack buildItem(String id) { Supplier<ItemStack> s = ITEMS.get(id); return s == null ? null : s.get(); }
    public static ItemStack buildBlock(String id) { Supplier<ItemStack> s = BLOCKS.get(id); return s == null ? null : s.get(); }
    public static String[] listItems() { return ITEMS.keySet().toArray(new String[0]); }
    public static String[] listBlocks() { return BLOCKS.keySet().toArray(new String[0]); }
}
