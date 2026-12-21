# Changelog

Toutes les modifications notables sont documentÃ©es ici.
Format basÃ© sur [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/),
ce projet adhÃ¨re au [Semantic Versioning](https://semver.org/lang/fr/).

## [Unreleased]

## [0.1.0] - 2026-12-19

### AjoutÃ©
- IR v1 pour les items (schema JSON + validation)
- Backend `paper` : gÃ©nÃ¨re une classe Java `build()` par item
- Backend `bedrock` : gÃ©nÃ¨re `geyser_mappings.json` par IR
- CLI : commandes `validate`, `build`, `schema`
- Golden tests automatisÃ©s

### CorrigÃ©
- `escapeJava` Ã©chappe les non-ASCII en `\uXXXX` pour rendre
  les fichiers gÃ©nÃ©rÃ©s indÃ©pendants de l'encodage