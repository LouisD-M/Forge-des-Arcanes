# Forge des Arcanes

**Forge des Arcanes** est un projet de jeu de survie 2D en Java. Le joueur affronte des hordes de monstres, récupère de l’expérience et fabrique ses propres sorts en combinant des effets.

## Concept

À chaque montée de niveau, le joueur pourra créer un sort ou modifier un sort existant. Les sorts seront assemblés à partir de composants, par exemple :

- **Projectile + feu + explosion**
- **Orbe + foudre + ricochet**
- **Zone + glace + ralentissement**

L’objectif est de laisser les joueurs expérimenter et inventer leurs propres combinaisons, plutôt que de choisir uniquement parmi une liste de sorts prédéfinis.

## Première version jouable

1. Une arène vue du dessus et un personnage contrôlé au clavier.
2. Des monstres qui poursuivent le joueur et infligent des dégâts au contact.
3. De l’expérience à récupérer après avoir éliminé les monstres.
4. Un atelier qui s’ouvre à chaque niveau pour assembler ou améliorer un sort.
5. Un écran de fin qui affiche le temps de survie et le niveau atteint.

## État actuel

Le projet commence par un menu **Jouer / Quitter** et un écran de départ. Le déplacement, les ennemis et la création de sorts seront ajoutés ensuite.

## Lancer le menu

Prérequis : un JDK installé (Java 21 conseillé).

Depuis la racine du dépôt :

```bash
mkdir -p out
javac -d out src/main/java/fr/forgedesarcanes/GameApp.java
java -cp out fr.forgedesarcanes.GameApp
```

Sous Windows, crée le dossier `out` s’il n’existe pas et lance les deux commandes `javac` et `java` dans PowerShell ou le terminal de ton IDE.