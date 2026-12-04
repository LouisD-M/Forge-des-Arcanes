# Forge des Arcanes

Jeu solo de survie 2D en Java : choisis une classe pour ta run, affronte des hordes dans trois mondes et bats leurs boss. Les sorts personnalisés et les combinaisons d’éléments sont au cœur du projet.

## État actuel

La première boucle de jeu est jouable : déplacement au clavier, monstres et boss issus du catalogue, attaques magiques automatiques, XP, choix d’amélioration, transitions entre mondes, victoire et défaite.

L’atelier permet actuellement de consulter les formes et éléments disponibles. Le dessin libre des sorts, la sauvegarde des presets et leurs effets élémentaires en combat restent à intégrer.

## Lancer

Prérequis : JDK 21 et Maven.

```bash
mvn package
java -cp target/classes fr.forgedesarcanes.GameApp
```

- [Plan MVP](docs/MVP.md)
- [Architecture et ajout de contenu](docs/ARCHITECTURE.md)
