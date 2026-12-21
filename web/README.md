# Paperflix

Un "MCreator pour Paper + Geyser" : importe un mod Fabric (`.jar`) et
génère un plugin Paper + pack de ressources Bedrock + mappings Geyser
prêts à l'emploi.

## État actuel (v0.1.1)

- `validate <file.yml>` : valide un fichier IR contre le schéma JSON
- `build <file.yml>` : génère du code Paper + mappings Bedrock
- `import <mod.jar>` : pipeline complète (analyze → IR → build → textures)
- `schema` : exporte le schéma JSON de l'IR
- Serveur web : upload d'un JAR, conversion, téléchargement d'un ZIP

## Prérequis

- **JDK 21+** (testé avec JDK 25)
- **Gradle 9+** (le wrapper est fourni)
- **Node.js 20+** (pour le serveur web)

## Installation

    git clone https://github.com/nathfilou/paperflix.git
    cd paperflix
    .\gradlew.bat :cli:shadowJar

## Utilisation (CLI)

### Analyser un mod Fabric

    .\paperflix.cmd import chemin\vers\mod.jar --out out\mon-mod

Produit dans `out\mon-mod\` :
- `ir.yml` : l'IR générée
- `paper\` : projet Gradle du plugin Paper (compilable avec `.\gradlew.bat jar`)
- `bedrock\geyser_mappings.json` : mapping pour Geyser
- `bedrock_pack\` : resource pack Bedrock (textures + manifests)

### Valider un fichier IR

    .\paperflix.cmd validate examples\ruby_sword.yml

### Construire les cibles depuis un IR existant

    .\paperflix.cmd build out\mon-mod\ir.yml --target paper,bedrock,bedrock_pack --out out\mon-mod --mod-jar chemin\vers\mod.jar

## Utilisation (Web)

    cd web
    npm install
    npm start

Ouvrir **http://localhost:7070**, glisser-déposer un `.jar`, télécharger le ZIP.

## Format IR v1 (extrait)

    schema_version: 1
    content:
      - type: item
        id: mymod:ruby_sword
        display_name: "Épée de rubis"
        material: diamond_sword
        stats:
          damage: 9
          durability: 1500

## Architecture

    paperflix/
    ├── compiler/
    │   ├── core/                    # IR, parser, validateur, Backend interface
    │   ├── backend-paper-java/      # génère le projet Gradle plugin Paper
    │   ├── backend-geyser-mapping/  # génère geyser_mappings.json
    │   └── backend-bedrock-pack/    # génère le pack Bedrock (textures + manifests)
    ├── analyzer/                    # analyse un mod Fabric → IR
    ├── cli/                         # commande `paperflix`
    └── web/                         # serveur Node.js + UI

## Limites connues

- **Blocs Niveau 1** : blocs vanilla substitués avec `BlockData` custom
  (pas de vrais blocs NMS). Le support NMS (vrais blocs) viendra plus tard.
- **Entités** : ignorées pour l'instant (les spawn eggs sont générés).
- **Heuristiques de matériaux** : naïves (ex: `copper_button` → `OAK_BUTTON`).
  À ajuster via l'IR ou l'éditeur web.
- **Modèles 3D** : seules les textures plates sont converties pour l'instant.
- **Paper 26.4** : cible principale. Multi-version (1.21.x, 26.x) viendra plus tard.

## Licence

GPL v3 (voir `LICENSE`). Pour un usage en code fermé, voir `LICENSE-EXCEPTION.md`.

Les plugins et packs **générés** par Paperflix t'appartiennent —
la GPL ne s'applique pas à tes productions.