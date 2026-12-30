package dev.paperflix.generated;

import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class Registry {

    public record Drop(String item, int count) {}

    private static final Map<String, Supplier<ItemStack>> ITEMS = new LinkedHashMap<>();
    private static final Map<String, Supplier<ItemStack>> BLOCKS = new LinkedHashMap<>();
    private static final Map<String, Supplier<BlockData>> BLOCK_DATA = new LinkedHashMap<>();
    private static final Map<String, List<Drop>> BLOCK_DROPS = new LinkedHashMap<>();
    private static final Map<Integer, String> CMD_TO_BLOCK = new LinkedHashMap<>();

    static {
        ITEMS.put("mymod:ruby_sword", RubySword::build);
    }

    private Registry() {}

    public static ItemStack buildItem(String id) { Supplier<ItemStack> s = ITEMS.get(id); return s == null ? null : s.get(); }
    public static ItemStack buildBlock(String id) { Supplier<ItemStack> s = BLOCKS.get(id); return s == null ? null : s.get(); }
    public static BlockData buildBlockData(String id) { Supplier<BlockData> s = BLOCK_DATA.get(id); return s == null ? null : s.get(); }
    public static String blockIdByCustomModelData(int cmd) { return CMD_TO_BLOCK.get(cmd); }
    public static List<Drop> getDrops(String id) { return BLOCK_DROPS.get(id); }
    public static ItemStack resolveDropItem(String id) {
        if (id.startsWith("minecraft:")) {
            Material m = Material.matchMaterial(id.substring("minecraft:".length()).toUpperCase());
            if (m != null) return new ItemStack(m);
        }
        ItemStack c = buildItem(id);
        if (c == null) c = buildBlock(id);
        return c;
    }
    public static String[] listItems() { return ITEMS.keySet().toArray(new String[0]); }
    public static String[] listBlocks() { return BLOCKS.keySet().toArray(new String[0]); }
}
