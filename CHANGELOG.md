# Changelog

## [0.1.4] - 2026-12-22

### Ajouté
- Module `backend-java-pack` : génère un resource pack Java complet
- `JavaPackBackend` : définit les `item_model` (1.21.4+) pour items ET blocs
- Extraction des textures `assets/<ns>/textures/item/*.png` et `/textures/block/*.png`
- Fallback de textures pour les blocs multi-faces (`_front`, `_top`, `_side`, etc.)
- `pack.zip` embarqué dans le JAR du plugin Paper
- `PaperflixPlugin` : extrait `pack.zip` systématiquement (plus de cache figé),
  copie dans `ResourcePackManager/mixer/`, et lance `rspm reload`
- Intégration automatique avec ResourcePackManager (same-port hosting)
- Heuristique `setItemModel` + fallback `setCustomModelData` (try/catch)

### Modifié
- `JavaPackBackend.extractTextures()` prend désormais l'IR en paramètre
- `Main.doImport()` et `doBuild()` : zip `java_pack/` → `paper/src/main/resources/pack.zip`
- Cible `java_pack` ajoutée à `--target` (et incluse par défaut dans `import`)

### Corrigé
- Les blocs apparaissaient en magenta/noir car seuls les items avaient un `item_model`
- Le pack n'était pas ré-extrait au redémarrage (cache figé dans `plugins/PaperflixPlugin/pack.zip`)

### Validé
- Test serveur Paper 26.4.1 + ResourcePackManager 2.4.19
- Farmer's Delight : 95 items + 137 blocs, textures correctes en jeu via same-port hosting

## [0.1.3] - 2026-12-21

### Ajoute
- Type `recipe` dans l'IR : shaped, shapeless, smelting, blasting, smoking, campfire, stonecutting
- `IrGenerator` : traduction des recettes Fabric (1.21+ et legacy) vers l'IR
- `RecipeLoader` genere dans le plugin Paper : enregistre les recettes via `Bukkit.addRecipe()`
- Table `CUSTOM_TO_VANILLA` pour resoudre les ingredients custom vers un `Material`
- Table de tags etendue dans `choiceFor` : planks, logs, coals, ingots (iron/copper/gold/netherite), foods (cooked/raw, meat/fish/egg), drinks (milk/water/honey), buckets, eggs, seeds
- Resolution des tags `#<modid>:xxx` via les fichiers de tag du mod
- Heuristique `#c:<path>` : cherche l'item `<modid>:<last>` dans les items du mod
- Commande `analyzer` log `recipes`, `loot_tables`, `tags` counts

### Modifie
- `ModAnalyzer` : extrait `data/<ns>/recipe/*.json`, `loot_table/*.json`, `tags/*.json`
- `IrGenerator` : gere `result.id` (1.21+) en plus de `result.item` (legacy)
- `IrGenerator` : cles YAML quotees (evite que `#` devienne commentaire)
- `IrGenerator` : skip les recettes shaped avec `key` vide
- `PaperBackend` : `MATERIAL_FOR_RECIPE` expose sur chaque item/bloc
- `PaperBackend` : `saveDefaultConfig()` retire (pas de config.yml genere)
- `PaperBackend` : variables `ch_0`, `ch_1`, ... au lieu de `ch_#` (caracteres illegaux Java)
- `PaperBackend` : `escapeChar()` pour les cles a caractere special
- `PaperBackend` : `CodeNames.escapeJava` utilise partout (robustesse)

### Note
- Test serveur Paper 26.4.1 : `/pflix list`, `/pflix give`, recettes enregistrees en jeu

## [0.1.2] - 2026-12-21

### Ajouté
- Module `analyzer` : extraction des recettes, loot tables et tags du mod Fabric
- Backend `bedrock_pack` : structure 2 packs (`resource_pack/` + `behavior_pack/`), recettes copiées dans `behavior_pack/recipes/`
- Backend `paper` : classe `DataLoader` générée (stub pour v0.1.2)
- Test serveur Paper 1.21.4 validé : `/pflix list` et `/pflix give` fonctionnels

### Modifié
- `BedrockPackBackend.generate()` : structure des packs (2 sous-dossiers au lieu de racine)
- `extractTextures()` : copie vers `resource_pack/textures/...`

### Note
- Textures non visibles en jeu : pas de resource pack Java (prévu v0.1.4) ni de déploiement Geyser (prévu v0.2.0)

## [0.1.1] - 2026-12-21

### Ajouté
- Support des blocs (Niveau 1) dans le backend Paper : blocs vanilla substitués avec `BlockData` + `custom_model_data`
- Backend `bedrock_pack` : génère `manifest.json`, `textures/item_texture.json`, `textures/terrain_texture.json` et extrait les PNG du JAR source vers `textures/items/` et `textures/blocks/`
- Module `analyzer` : extrait les identifiers d'un mod Fabric depuis ses fichiers de langue (`assets/<ns>/lang/en_us.json`), filtre les entrées vanilla, fusionne bloc-item, devine les matériaux via heuristiques
- Commande CLI `import <mod.jar> [--out <dir>]` : pipeline complète analyze → IR → build → textures → wrapper Gradle en un appel
- Serveur web Node.js (`web/`) : upload d'un JAR, conversion, téléchargement d'un ZIP contenant plugin Paper + pack Bedrock + IR
- `paperflix.cmd` : wrapper Windows pour lancer le fat jar avec JDK 25
- Option `--mod-jar` sur `build` pour extraire les textures du mod

### Corrigé
- `IrGenerator` : génère `content: []` quand le mod n'a aucun item/bloc (évite YAML invalide sur les mods utilitaires comme Jade)
- `Main.java` : `--out` réellement pris en compte, message de fin correct (n'était plus codé en dur sur `./out`)
- Encodage UTF-8 forcé sur `javac` (plus de mojibake dans les logs)

## [0.1.0] - 2026-12-21

### Ajouté
- IR v1 pour les items (schema JSON + validation)
- Backend `paper` : génère une classe Java `build()` par item
- Backend `bedrock` : génère `geyser_mappings.json` par IR
- CLI : commandes `validate`, `build`, `schema`
- Golden tests automatisés

### Corrigé
- `escapeJava` échappe les non-ASCII en `\uXXXX` pour rendre les fichiers générés indépendants de l'encodage