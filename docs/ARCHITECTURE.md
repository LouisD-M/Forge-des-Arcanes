# Architecture et règles d’extension

## Couches
- `domain` : modèles et règles, sans Swing ni accès disque.
- `application` : catalogues et cas d’usage ; orchestre le domaine sans dessiner d’écran.
- `content` : définitions concrètes, une classe par contenu.
- `infrastructure` : chargement des ressources et sauvegardes locales.
- `ui` : navigation et panneaux Swing. Les écrans ne calculent pas les dégâts.

Les objets de domaine sont immuables quand possible. Les comportements variables sont fournis par des interfaces/stratégies, sans gros `switch` central.

## Ajouter un monstre
1. Créer une classe sous `content/enemy/<monde>/` qui implémente `EnemyArchetype`.
2. Définir ses statistiques, son rôle, sa couleur et son `EnemyBrain`.
3. L’ajouter au `DefaultGameCatalog`.
4. Référencer son identifiant dans le `WorldDefinition`.

Un ennemi qui réutilise un comportement existant ne demande pas de modifier le moteur. Pour une nouvelle IA, créer une classe qui implémente `EnemyBrain` puis la fournir à l’ennemi.

## Ajouter un élément ou une forme
Créer une classe sous `content/spell/element/` ou `content/spell/shape/`, implémenter l’interface de domaine correspondante, puis l’enregistrer au catalogue. Un sort est une composition d’éléments : aucune classe par paire ou trio n’est nécessaire.

## Ajouter une classe jouable
Créer une définition dédiée sous `content/characterclass/`, puis l’ajouter au catalogue. Les bonus d’une classe ne filtrent pas les éléments.

## Ajouter un skin
Créer les ressources dans `assets/skins/<id>/` et une définition dédiée sous `content/skin/`. Les skins ne portent aucune règle de combat.

## Ajouter un écran
Créer son panneau sous `ui/screen/`, puis ajouter la route dans `ui/MainWindow`. Les dépendances sont passées au constructeur plutôt que cachées dans des singletons.
