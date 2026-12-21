# Changelog

Toutes les modifications notables sont documentées ici.
Format basé sur [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/),
ce projet adhère au [Semantic Versioning](https://semver.org/lang/fr/).

## [Unreleased]

## [0.1.0] - 2026-12-19

### Ajouté
- IR v1 pour les items (schema JSON + validation)
- Backend `paper` : génère une classe Java `build()` par item
- Backend `bedrock` : génère `geyser_mappings.json` par IR
- CLI : commandes `validate`, `build`, `schema`
- Golden tests automatisés

### Corrigé
- `escapeJava` échappe les non-ASCII en `\uXXXX` pour rendre
  les fichiers générés indépendants de l'encodage