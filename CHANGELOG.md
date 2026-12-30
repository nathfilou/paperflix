# Changelog

## [0.1.6] - 2026-12-30

### Ajoute
- Integration complete de CraftEngine (remplace RPEngine, limite de slots atteinte)
- Generation de configs CraftEngine au format `items:` + `blocks:` avec `state:`
- Resolution recursive des modeles de blocs via `assets/<ns>/blockstates/*.json`
  du JAR Fabric (suit la chaine `parent` jusqu'aux `elements`)
- Detection des blocs non-cubes (109 sur 137 pour Farmer's Delight) :
  - cubes pleins -> `auto_state: note_block`
  - non-cubes -> `auto_state: tripwire` (non-occluant, evite l'effet "xray")
- Extraction des `models/item/*.json` et `textures/item/*.png` du JAR
- Generation d'items CraftEngine avec `model: { type: minecraft:model, path: ... }`
  pour les items custom (handheld, 3D) au lieu de sprite plat
- Copie des 425 modeles de blocs Fabric dans le resource pack CraftEngine
- 143 textures items extraites pour CraftEngine
- Fix definitif de l'envoi du pack : suppression de `disableCraftEngineSendOnJoin()`
  dans PaperBackend (le plugin ne touche plus au config.yml de CraftEngine)
- Suppression de l'integation RSPM (plus de dependance, plus de warning)

### Corrige
- Le pack n'etait jamais envoye aux joueurs (send-on-join remis a false + timing)
- Les blocs apparaissaient comme des champignons (auto_state: solid -> note_block)
- Effet "xray" sur les blocs non-cubes (tripwire au lieu de note_block)
- Items 3D (couteaux) rendus plats (detection `handheld` dans shouldUseCustomItemModel)
- `apple_pie` et blocs a parent template_pie : detection recursive des parents
- config.yml de CraftEngine corrompu par scripts PowerShell : plus de reecriture

### Modifie
- `JavaPackBackend` : ajout de extractRpEngineItemModels, extractRpEngineItemTextures,
  detectNonCubeBlockModels, resolveBlockDefaultModels
- `PaperBackend` : generate(Ir, Map, Set, Set) avec nonCubeBlockModels,
  YAML `model:` au format objet `path:`, suppression du code RPEngine/RSPM
- `Main` : appelle les nouvelles methodes d'extraction avant generate

### TODO (prochaine version)
- canvas_sign et autres block entities Fabric : parent `template_sign_rot_0` inexistant
  en vanilla (rendu par BlockEntityRenderer). Options : modele custom genere,
  ou fallback oak_sign + texture. Orientation a l'envers en jeu (rot par defaut).
- GUI CraftEngine, blocs complexes (stairs/slabs) avec vraies variantes
- Limite tripwire (128 etats) : si depassement, basculer sur non_tintable_leaves

## [0.1.5] - 2026-12-22

### Ajoute
- Type `drops` dans l'IR : liste des items droppes par un bloc custom
- `IrGenerator` : parse les loot tables Fabric (`data/<ns>/loot_table/blocks/*.json`)
  et les attache aux blocs correspondants
- `BlockDropListener` genere dans le plugin Paper :
  - Track les blocs places via `BlockPlaceEvent` (par CustomModelData)
  - Annule le drop vanilla et drop les items custom via `BlockBreakEvent`
- Commande `/pflix place <id>` : place un bloc custom directement (sans item)
- `Registry.buildBlockData(id)` + `Registry.getDrops(id)` + `Registry.resolveDropItem(id)`
- `BedrockPackBackend.extractLootTables()` : copie les loot tables dans
  `behavior_pack/loot_tables/blocks/`
- `ContentItem.drops` : liste de `Drop(item, count)`
- Schema IR etendu : `drops` array dans `content`

### Modifie
- `PaperBackend` : genere `BlockDropListener.java` + methode `place()` dans chaque bloc
- `PaperBackend.PaperflixPlugin.onEnable()` : enregistre le listener
- `Main.doImport()` : appelle `extractLootTables()` + log `[4b2/5]`

### Valide
- Test serveur Paper 26.4.1 : `/pflix place farmersdelight:stove` + break en survie
  â†’ drop l'item `Stove` (avec texture custom), pas de `Stone`
- 115 loot tables extraites de Farmer's Delight

### Limites connues
- Les blocs places ont la texture vanilla (Niveau 1). Vrais blocs NMS en v0.1.6.
- Le tracking des blocs places est en memoire (HashMap), pas persiste.
  Les blocs places avant un redemarrage ne drop plus leurs items custom.

## [0.1.4] - 2026-12-22

### AjoutÃ©
- Module `backend-java-pack` : gÃ©nÃ¨re un resource pack Java complet
- `JavaPackBackend` : dÃ©finit les `item_model` (1.21.4+) pour items ET blocs
- Extraction des textures `assets/<ns>/textures/item/*.png` et `/textures/block/*.png`
- Fallback de textures pour les blocs multi-faces (`_front`, `_top`, `_side`, etc.)
- `pack.zip` embarquÃ© dans le JAR du plugin Paper
- `PaperflixPlugin` : extrait `pack.zip` systÃ©matiquement (plus de cache figÃ©),
  copie dans `ResourcePackManager/mixer/`, et lance `rspm reload`
- IntÃ©gration automatique avec ResourcePackManager (same-port hosting)
- Heuristique `setItemModel` + fallback `setCustomModelData` (try/catch)

### ModifiÃ©
- `JavaPackBackend.extractTextures()` prend dÃ©sormais l'IR en paramÃ¨tre
- `Main.doImport()` et `doBuild()` : zip `java_pack/` â†’ `paper/src/main/resources/pack.zip`
- Cible `java_pack` ajoutÃ©e Ã  `--target` (et incluse par dÃ©faut dans `import`)

### CorrigÃ©
- Les blocs apparaissaient en magenta/noir car seuls les items avaient un `item_model`
- Le pack n'Ã©tait pas rÃ©-extrait au redÃ©marrage (cache figÃ© dans `plugins/PaperflixPlugin/pack.zip`)

### ValidÃ©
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

### AjoutÃ©
- Module `analyzer` : extraction des recettes, loot tables et tags du mod Fabric
- Backend `bedrock_pack` : structure 2 packs (`resource_pack/` + `behavior_pack/`), recettes copiÃ©es dans `behavior_pack/recipes/`
- Backend `paper` : classe `DataLoader` gÃ©nÃ©rÃ©e (stub pour v0.1.2)
- Test serveur Paper 1.21.4 validÃ© : `/pflix list` et `/pflix give` fonctionnels

### ModifiÃ©
- `BedrockPackBackend.generate()` : structure des packs (2 sous-dossiers au lieu de racine)
- `extractTextures()` : copie vers `resource_pack/textures/...`

### Note
- Textures non visibles en jeu : pas de resource pack Java (prÃ©vu v0.1.4) ni de dÃ©ploiement Geyser (prÃ©vu v0.2.0)

## [0.1.1] - 2026-12-21

### AjoutÃ©
- Support des blocs (Niveau 1) dans le backend Paper : blocs vanilla substituÃ©s avec `BlockData` + `custom_model_data`
- Backend `bedrock_pack` : gÃ©nÃ¨re `manifest.json`, `textures/item_texture.json`, `textures/terrain_texture.json` et extrait les PNG du JAR source vers `textures/items/` et `textures/blocks/`
- Module `analyzer` : extrait les identifiers d'un mod Fabric depuis ses fichiers de langue (`assets/<ns>/lang/en_us.json`), filtre les entrÃ©es vanilla, fusionne bloc-item, devine les matÃ©riaux via heuristiques
- Commande CLI `import <mod.jar> [--out <dir>]` : pipeline complÃ¨te analyze â†’ IR â†’ build â†’ textures â†’ wrapper Gradle en un appel
- Serveur web Node.js (`web/`) : upload d'un JAR, conversion, tÃ©lÃ©chargement d'un ZIP contenant plugin Paper + pack Bedrock + IR
- `paperflix.cmd` : wrapper Windows pour lancer le fat jar avec JDK 25
- Option `--mod-jar` sur `build` pour extraire les textures du mod

### CorrigÃ©
- `IrGenerator` : gÃ©nÃ¨re `content: []` quand le mod n'a aucun item/bloc (Ã©vite YAML invalide sur les mods utilitaires comme Jade)
- `Main.java` : `--out` rÃ©ellement pris en compte, message de fin correct (n'Ã©tait plus codÃ© en dur sur `./out`)
- Encodage UTF-8 forcÃ© sur `javac` (plus de mojibake dans les logs)

## [0.1.0] - 2026-12-21

### AjoutÃ©
- IR v1 pour les items (schema JSON + validation)
- Backend `paper` : gÃ©nÃ¨re une classe Java `build()` par item
- Backend `bedrock` : gÃ©nÃ¨re `geyser_mappings.json` par IR
- CLI : commandes `validate`, `build`, `schema`
- Golden tests automatisÃ©s

### CorrigÃ©
- `escapeJava` Ã©chappe les non-ASCII en `\uXXXX` pour rendre les fichiers gÃ©nÃ©rÃ©s indÃ©pendants de l'encodage