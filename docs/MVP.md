# Plan MVP — Forge des Arcanes

## Promesse
Survivre à trois mondes successifs, créer des sorts en dessinant leur zone d’effet, et vaincre un boss à la fin de chaque monde.

## Boucle d’une run
1. Le joueur choisit un personnage et ses presets dans le menu.
2. Il choisit une classe pour cette run.
3. Il traverse trois mondes dans un ordre fixe.
4. Les monstres lâchent de l’XP. Chaque niveau propose une amélioration et met le combat en pause.
5. Le boss du monde apparaît après les vagues. Sa défaite ouvre le portail vers le monde suivant.
6. La run est gagnée après le dernier boss et perdue si les points de vie tombent à zéro.

Une run dure environ 15 à 20 minutes. Après chaque boss, le joueur choisit un soin, une amélioration de sort ou une protection temporaire.

## Commandes et combat
- Déplacement avec WASD ou ZQSD.
- Les sorts équipés se lancent automatiquement selon leur recharge.
- Les attaques dirigées visent l’ennemi proche ; les attaques circulaires sont centrées sur le joueur.
- Les attaques dangereuses sont annoncées avant d’être déclenchées.
- Un seul niveau de difficulté est prévu au départ.

## Sorts personnalisés
Un preset associe une forme dessinée et un ou plusieurs éléments. Le tracé est normalisé et décrit la géométrie, la portée et la zone. La puissance, la recharge et le coût sont calculés séparément pour garder les sorts équilibrés.

Tous les éléments de départ sont disponibles et peuvent être combinés sans incompatibilité :
- Feu : brûlure.
- Glace : ralentissement.
- Foudre : propagation entre cibles proches.
- Vent : repoussement.

L’XP améliore les sorts en cours de run ; elle ne verrouille pas les éléments de base.

## Contenu initial
- Un personnage de base et une apparence standard.
- Trois classes : Arcaniste (puissance), Nomade (vitesse), Gardien (résistance). Aucune classe n’interdit un élément.
- Trois sorts équipés au maximum, avec plusieurs presets sauvegardables.
- Trois mondes, chacun avec trois ennemis communs, un boss et un danger d’arène :
  1. Ruines des Cendres — sols brûlants ; Golem des Cendres.
  2. Forêt des Murmures — racines ralentissantes ; Mère des Ronces.
  3. Citadelle de l’Orage — éclairs annoncés au sol ; Chevalier de l’Orage.
- Victoire, défaite, temps de survie et meilleur score local.

## Écrans
Accueil, personnage/skins, atelier, codex, préparation de run (classe et presets), partie, pause et résultat.

## Hors périmètre
Multijoueur, monde procédural, grand arbre de progression permanente, boutique, skins élaborés et narration longue. La priorité est une run complète avec sorts personnalisés et boss distincts.
