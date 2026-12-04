# Forge des Arcanes

Jeu solo de survie 2D en Java : crée des sorts en dessinant leur zone, choisis leurs éléments et leur recharge, puis utilise-les contre les hordes et les boss des trois mondes.

## Créer un sort

Dessine une ligne, une zone circulaire ou une forme libre, puis sélectionne un ou plusieurs éléments. Chaque sort a son propre délai de recharge. La recharge minimale est calculée selon l’étendue dessinée et le nombre d’éléments ; si le délai choisi est trop court, l’atelier l’ajuste automatiquement. Les combinaisons restent libres.

Les presets restent en mémoire pendant la session du jeu. La sélection des sorts équipés et leur lancement en combat sont reliés.

## Lancer depuis les sources

Prérequis : JDK 21 et Maven.

```bash
mvn clean verify
java -jar target/forge-des-arcanes.jar
```

## Télécharger depuis GitHub

- Les pushes et pull requests exécutent compilation et tests dans **Actions**. Le JAR est disponible comme artifact du workflow réussi.
- Les tags de version commençant par `v` créent une GitHub Release avec le JAR téléchargeable.

## Architecture

- [Plan MVP](docs/MVP.md)
- [Architecture et ajout de contenu](docs/ARCHITECTURE.md)


## Contenu enrichi

L'atelier propose dix éléments combinables et des tracés de départ (ligne, cercle, cône, croix, étoile, éclair, octogone) que le joueur peut remplacer en dessinant ou en les personnalisant. Un éditeur de skin pixel permet de choisir une couleur, dessiner son personnage et l'appliquer à la run. Le skin personnalisé est enregistré localement sur la machine.

Les vagues commencent à environ 60 ennemis par minute et accélèrent au fil du temps et des mondes, jusqu'à une limite de 36 ennemis présents simultanément.
