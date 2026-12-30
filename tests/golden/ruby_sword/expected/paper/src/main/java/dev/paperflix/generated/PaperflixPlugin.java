package dev.paperflix.generated;

import net.kyori.adventure.text.Component;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public final class PaperflixPlugin extends JavaPlugin {

    private boolean craftEngineAvailable = false;

    @Override
    public void onLoad() {
        try {
            File pluginsDir = getDataFolder().getParentFile();
            File contentRoot = new File(pluginsDir, "CraftEngine/resources");
            contentRoot.mkdirs();
            int count = 0;
            try (InputStream min = getResource("_rpengine_manifest.txt")) {
                if (min != null) {
                    java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(min));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;
                        try (InputStream fin = getResource("rpengine_content/" + line)) {
                            if (fin == null) continue;
                            File dest = new File(contentRoot, line);
                            dest.getParentFile().mkdirs();
                            Files.copy(fin, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            count++;
                        }
                    }
                }
            }
            getLogger().info("CraftEngine content extrait : " + count + " fichiers");
        } catch (Throwable t) {
            getLogger().warning("Erreur onLoad extract: " + t.getMessage());
        }
    }

    @Override
    public void onEnable() {
        int recipes = RecipeLoader.loadAll(this);
        getServer().getPluginManager().registerEvents(new BlockDropListener(this), this);
        detectCraftEngine();
        getLogger().info("Paperflix enabled: " + Registry.listItems().length + " items, " + Registry.listBlocks().length + " blocks, " + recipes + " recipes, CraftEngine=" + craftEngineAvailable);
    }

    private void detectCraftEngine() {
        craftEngineAvailable = false;
        try {
            craftEngineAvailable = getServer().getPluginManager().getPlugin("CraftEngine") != null;
            if (craftEngineAvailable) {
                getLogger().info("CraftEngine detecte : vrais blocs NMS actives.");
            } else {
                getLogger().info("CraftEngine pas charge. Fallback Niveau 1.");
            }
        } catch (Throwable t) {
            craftEngineAvailable = false;
            getLogger().info("CraftEngine pas utilisable: " + t.getClass().getSimpleName());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) { sender.sendMessage("Usage: /pflix <list|give|place> [id]"); return true; }
        switch (args[0].toLowerCase()) {
            case "list" -> {
                sender.sendMessage("Items (" + Registry.listItems().length + "):");
                for (String id : Registry.listItems()) sender.sendMessage("  " + id);
                sender.sendMessage("Blocks (" + Registry.listBlocks().length + "):");
                for (String id : Registry.listBlocks()) sender.sendMessage("  " + id);
            }
            case "give" -> {
                if (!(sender instanceof Player player)) { sender.sendMessage("Only players"); return true; }
                if (args.length < 2) { sender.sendMessage("Usage: /pflix give <id>"); return true; }
                if (craftEngineAvailable) {
                    try {
                        getServer().dispatchCommand(player, "ce item get " + args[1]);
                        sender.sendMessage("CraftEngine: /ce item get " + args[1]);
                        return true;
                    } catch (Throwable t) { getLogger().warning("CE dispatch: " + t.getMessage()); }
                }
                ItemStack item = Registry.buildItem(args[1]);
                if (item == null) item = Registry.buildBlock(args[1]);
                if (item == null) { sender.sendMessage("Unknown id: " + args[1]); return true; }
                player.getInventory().addItem(item);
                sender.sendMessage("Given (fallback): " + args[1]);
            }
            case "place" -> {
                if (!(sender instanceof Player player)) { sender.sendMessage("Only players"); return true; }
                if (args.length < 2) { sender.sendMessage("Usage: /pflix place <id>"); return true; }
                if (craftEngineAvailable) {
                    try {
                        getServer().dispatchCommand(player, "ce item get " + args[1]);
                        sender.sendMessage("Item CraftEngine donne. Pose-le manuellement.");
                        return true;
                    } catch (Throwable t) { getLogger().warning("CE dispatch: " + t.getMessage()); }
                }
                Block target = player.getTargetBlockExact(5);
                if (target == null) target = player.getLocation().add(0, 2, 0).getBlock();
                BlockData bd = Registry.buildBlockData(args[1]);
                if (bd == null) { sender.sendMessage("Unknown block: " + args[1]); return true; }
                target.setBlockData(bd, false);
                BlockDropListener.PLACED.put(target.getLocation(), args[1]);
                sender.sendMessage("Placed (Niveau 1, fallback): " + args[1]);
            }
            default -> sender.sendMessage("Unknown subcommand");
        }
        return true;
    }
}
