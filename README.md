# Paperflix

Un "MCreator pour Paper + Geyser" : une IR déclarative (langage universel)
qui compile vers du code Java Paper et des mappings Bedrock, avec le
support multi-versions en ligne de mire.

Le README.md va bientôt être mis à jour

## État actuel (v0.1.4)

- `validate` : valide un fichier IR contre le schéma JSON
- `build`    : génère du Java Paper et des mappings Geyser depuis l'IR
- `schema`   : exporte le schéma JSON de l'IR

## Prérequis

- JDK 21+ (testé avec JDK 25)
- Gradle 9+ (le wrapper est fourni)

## Installation

    git clone https://github.com/nathfilou/paperflix.git
    cd paperflix

## Utilisation

### Valider un fichier IR

    ./gradlew :cli:run --args="validate examples/ruby_sword.yml"

### Construire les cibles

    ./gradlew :cli:run --args="build examples/ruby_sword.yml --target paper,bedrock --out ./out"

Options :

- `--target` : `paper`, `bedrock` (défaut : `paper,bedrock`)
- `--out`    : dossier de sortie (défaut : `./out`)

### Exporter le schéma

    ./gradlew :cli:run --args="schema"

## Format IR v1 (extrait)

    schema_version: 1
    content:
      - type: item
        id: mymod:ruby_sword
        display_name: "Épée de rubis"
        texture: assets/ruby_sword.png
        material: diamond_sword
        stats:
          damage: 9
          durability: 1500

## Licence

GPL v3 (voir `LICENSE`). Pour un usage en code fermé,
voir `LICENSE-EXCEPTION.md`.

Les plugins et packs **générés** par Paperflix t'appartiennent —
la GPL ne s'applique pas à tes productions.
