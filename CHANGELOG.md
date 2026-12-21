# Changelog

Toutes les modifications notables sont documentées ici.
Format basé sur [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/),
ce projet adhère au [Semantic Versioning](https://semver.org/lang/fr/).

## [Unreleased]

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

## [0.1.0] - 2026-12-19

### Ajouté
- IR v1 pour les items (schema JSON + validation)
- Backend `paper` : génère une classe Java `build()` par item
- Backend `bedrock` : génère `geyser_mappings.json` par IR
- CLI : commandes `validate`, `build`, `schema`
- Golden tests automatisés

### Corrigé
- `escapeJava` échappe les non-ASCII en `\uXXXX` pour rendre les fichiers générés indépendants de l'encodage