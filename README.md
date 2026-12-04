# Forge des Arcanes

Jeu solo de survie 2D en Java : choisis un personnage, une classe pour chaque run et des sorts créés en combinant des éléments et des formes dessinées. Traverse trois mondes, améliore tes sorts avec l’XP et affronte un boss dans chaque monde.

## Démarrer

Prérequis : JDK 21 et Maven.

```bash
mvn package
java -cp target/classes fr.forgedesarcanes.GameApp
```

## État actuel

Le socle comprend une navigation entre menu, préparation de run, personnage, atelier et codex, ainsi qu’un catalogue de contenu extensible. Les définitions sont séparées de l’interface et les ennemis peuvent avoir des stratégies propres. Le moteur de combat sera construit ensuite sur cette base.

- [Plan MVP](docs/MVP.md)
- [Architecture et règles d’extension](docs/ARCHITECTURE.md)
