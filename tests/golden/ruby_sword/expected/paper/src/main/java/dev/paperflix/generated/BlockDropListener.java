package dev.paperflix.generated;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BlockDropListener implements Listener {

    public static final Map<Location, String> PLACED = new HashMap<>();
    private final JavaPlugin plugin;

    public BlockDropListener(JavaPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item == null || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        try {
            if (!meta.hasCustomModelData()) return;
            int cmd = meta.getCustomModelData();
            String id = Registry.blockIdByCustomModelData(cmd);
            if (id == null) return;
            Block b = event.getBlock();
            if (b == null) return;
            PLACED.put(b.getLocation(), id);
        } catch (Throwable t) { }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Location loc = event.getBlock().getLocation();
        String id = PLACED.remove(loc);
        if (id == null) return;
        List<Registry.Drop> drops = Registry.getDrops(id);
        if (drops == null || drops.isEmpty()) return;
        event.setDropItems(false);
        for (Registry.Drop d : drops) {
            ItemStack stack = Registry.resolveDropItem(d.item());
            if (stack == null) continue;
            stack.setAmount(d.count());
            loc.getWorld().dropItemNaturally(loc, stack);
        }
    }
}
