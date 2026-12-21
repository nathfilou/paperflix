package dev.paperflix.generated;

import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class PaperflixPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        int recipes = RecipeLoader.loadAll(this);
        getLogger().info("Paperflix enabled: " + Registry.listItems().length + " items, " + Registry.listBlocks().length + " blocks, " + recipes + " recipes");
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
