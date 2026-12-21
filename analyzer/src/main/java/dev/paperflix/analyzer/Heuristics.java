package dev.paperflix.analyzer;

public final class Heuristics {
    private Heuristics() {}

    public static String guessMaterial(String path, String type) {
        if ("block".equals(type)) return guessBlockMaterial(path);
        return guessItemMaterial(path);
    }

    private static String guessBlockMaterial(String path) {
        if (path.contains("button")) return "oak_button";
        if (path.contains("trapdoor")) return "oak_trapdoor";
        if (path.contains("door")) return "oak_door";
        if (path.contains("fence_gate")) return "oak_fence_gate";
        if (path.contains("fence")) return "oak_fence";
        if (path.contains("slab")) return "oak_slab";
        if (path.contains("stairs")) return "oak_stairs";
        if (path.contains("wall")) return "stone_brick_wall";
        if (path.contains("sign")) return "oak_sign";
        if (path.contains("leaves")) return "oak_leaves";
        if (path.contains("sapling")) return "oak_sapling";
        if (path.contains("planks")) return "oak_planks";
        if (path.contains("log")) return "oak_log";
        if (path.contains("wood")) return "oak_wood";
        if (path.contains("beehive") || path.contains("bee_nest")) return "beehive";
        if (path.contains("egg")) return "turtle_egg";
        if (path.contains("buttercup") || path.contains("flower")) return "poppy";
        if (path.contains("bricks")) return "stone_bricks";
        if (path.contains("glass")) return "glass";
        if (path.contains("carpet")) return "white_carpet";
        if (path.contains("wool")) return "white_wool";
        return "stone";
    }

    private static String guessItemMaterial(String path) {
        if (path.contains("spawn_egg")) return "pig_spawn_egg";
        if (path.contains("sword")) return "diamond_sword";
        if (path.contains("pickaxe")) return "diamond_pickaxe";
        if (path.contains("axe")) return "diamond_axe";
        if (path.contains("shovel")) return "diamond_shovel";
        if (path.contains("hoe")) return "diamond_hoe";
        if (path.contains("helmet")) return "diamond_helmet";
        if (path.contains("chestplate")) return "diamond_chestplate";
        if (path.contains("leggings")) return "diamond_leggings";
        if (path.contains("boots")) return "diamond_boots";
        if (path.contains("egg")) return "turtle_egg";
        if (path.contains("disc")) return "music_disc_cat";
        if (path.contains("totem")) return "totem_of_undying";
        if (path.contains("ingot")) return "iron_ingot";
        if (path.contains("nugget")) return "gold_nugget";
        if (path.contains("gem")) return "diamond";
        if (path.contains("book")) return "book";
        if (path.contains("apple")) return "apple";
        if (path.contains("bread")) return "bread";
        if (path.contains("seed")) return "wheat_seeds";
        if (path.contains("flower")) return "poppy";
        if (path.contains("feather")) return "feather";
        if (path.contains("tooth") || path.contains("claw") || path.contains("bone")) return "bone";
        if (path.contains("crown") || path.contains("fragment")) return "gold_ingot";
        if (path.contains("potion")) return "potion";
        return "stick";
    }
}