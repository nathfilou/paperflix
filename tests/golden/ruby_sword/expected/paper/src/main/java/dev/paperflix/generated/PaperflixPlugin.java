package dev.paperflix.generated;

import net.kyori.adventure.text.Component;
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

    @Override
    public void onEnable() {
        int recipes = RecipeLoader.loadAll(this);
        getLogger().info("Paperflix enabled: " + Registry.listItems().length + " items, " + Registry.listBlocks().length + " blocks, " + recipes + " recipes");
        getServer().getScheduler().runTaskLater(this, this::installResourcePack, 80L);
    }

    private void installResourcePack() {
        try {
            File dataFolder = getDataFolder();
            if (!dataFolder.exists()) dataFolder.mkdirs();
            File packFile = new File(dataFolder, "pack.zip");
            try (InputStream in = getResource("pack.zip")) {
                if (in == null) { getLogger().warning("pack.zip introuvable dans le JAR."); return; }
                Files.copy(in, packFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                getLogger().info("pack.zip extrait (" + packFile.length() + " octets)");
            }
            org.bukkit.plugin.Plugin rspm = getServer().getPluginManager().getPlugin("ResourcePackManager");
            if (rspm == null) { getLogger().warning("ResourcePackManager non installe."); return; }
            File rspmDir = rspm.getDataFolder();
            File mixer = new File(rspmDir, "mixer");
            if (!mixer.exists()) mixer.mkdirs();
            File target = new File(mixer, "paperflix-pack.zip");
            Files.copy(packFile.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            getLogger().info("Pack copie dans " + target.getAbsolutePath());
            getServer().getScheduler().runTaskLater(this, () -> {
                try {
                    getServer().dispatchCommand(getServer().getConsoleSender(), "rspm reload");
                    getLogger().info("Reload RSPM declenche.");
                } catch (Throwable t) {
                    getLogger().warning("Reload RSPM echoue: " + t.getMessage());
                }
            }, 20L);
        } catch (Throwable t) {
            getLogger().warning("Erreur installResourcePack: " + t.getMessage());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) { sender.sendMessage("Usage: /pflix <list|give> [id]"); return true; }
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
                ItemStack item = Registry.buildItem(args[1]);
                if (item == null) item = Registry.buildBlock(args[1]);
                if (item == null) { sender.sendMessage("Unknown id: " + args[1]); return true; }
                player.getInventory().addItem(item);
                sender.sendMessage("Given: " + args[1]);
            }
            default -> sender.sendMessage("Unknown subcommand");
        }
        return true;
    }
}
