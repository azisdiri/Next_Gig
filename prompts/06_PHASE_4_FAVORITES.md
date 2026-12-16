# Phase 4 — Gestion des favoris

## Contexte du projet

Tu travailles sur **Next Gig**, une application Android développée en Java et XML pour découvrir et gérer des concerts en Tunisie.

Avant toute modification, lis attentivement les fichiers suivants à la racine du projet :

- `README.md`
- `PROJECT.md`
- `ARCHITECTURE.md`
- `DATA_MODEL.md`
- `AI_INSTRUCTIONS.md`
- `ROADMAP.md`

Consulte également le code existant, notamment `EventRepository`, `EventAdapter`, `HomeFragment`, `ExploreFragment`, `FavoritesFragment` et `EventDetailActivity`.

Les phases précédentes sont terminées et testées :
- Phase 0 : internationalisation FR / AR / EN.
- Phase 1 : navigation principale.
- Phase 2 : modèles Java et données locales de démonstration.
- Phase 3 : recherche et filtres.

## Objectif

Implémenter un système de favoris fonctionnel et persistant.

L'utilisateur doit pouvoir enregistrer un concert en favori, le retirer de ses favoris et retrouver ses concerts enregistrés après avoir fermé puis relancé l'application.

## Contraintes techniques obligatoires

- Java uniquement.
- Android XML Views uniquement.
- Ne pas utiliser Kotlin, Jetpack Compose ou Flutter.
- Ne pas ajouter de dépendance externe.
- Utiliser SQLite avec `SQLiteOpenHelper`.
- Conserver l'architecture et les conventions déjà présentes.
- Réutiliser `EventRepository` pour récupérer les informations des concerts.
- Ne pas dupliquer les informations des événements dans la base SQLite.
- Maintenir la compatibilité FR / AR / EN et RTL.
- Ne pas implémenter Firebase, authentification, synchronisation cloud, paiements ou réservations.

## 1. Persistance SQLite

Créer une classe dédiée à la gestion des favoris, par exemple `FavoriteRepository` ou `FavoriteDatabaseHelper`, selon l'architecture existante.

La base doit contenir une table `favorites` avec :

- `event_id` : identifiant du concert, clé unique ou clé primaire.
- `created_at` : date d'ajout du favori, facultative.

Fonctionnalités nécessaires :

- Ajouter un concert aux favoris.
- Supprimer un concert des favoris.
- Vérifier si un concert est déjà favori.
- Récupérer tous les identifiants des concerts favoris.
- Gérer proprement les erreurs SQLite.

Éviter les doublons grâce à une contrainte d'unicité.

Les favoris doivent survivre à la fermeture et au redémarrage de l'application.

## 2. Cartes des concerts

Modifier `EventAdapter` et `item_event.xml` pour ajouter un bouton en forme de cœur sur chaque carte.

Comportement :

- Cœur vide : concert non enregistré.
- Cœur rempli : concert enregistré.
- Un clic ajoute ou retire le concert des favoris.
- L'icône doit refléter immédiatement le nouvel état.

Le bouton cœur ne doit pas déclencher l'ouverture de `EventDetailActivity`.

Ajouter des descriptions accessibles localisées pour le bouton.

## 3. Synchronisation entre les écrans

Les favoris doivent rester cohérents dans :

- Accueil.
- Explorer.
- Favoris.

Lorsqu'un utilisateur ajoute ou retire un favori depuis une carte, les autres écrans doivent afficher le bon état lorsqu'ils deviennent visibles.

Choisir une solution simple et fiable, adaptée à l'architecture actuelle. Par exemple, recharger les données dans `onResume()` lorsque cela suffit.

Éviter d'introduire une architecture complexe ou une nouvelle bibliothèque uniquement pour cette fonctionnalité.

## 4. Écran Favoris

Remplacer le contenu temporaire de `FavoritesFragment` par une liste réelle des concerts enregistrés.

Comportement :

- Charger les identifiants depuis SQLite.
- Retrouver les objets `Event` correspondants via `EventRepository`.
- Afficher les concerts avec le même `EventAdapter` utilisé dans Accueil et Explorer.
- Permettre de retirer un concert directement depuis cet écran.
- Mettre à jour la liste immédiatement après suppression.

Si aucun favori n'existe, afficher un état vide avec un message explicatif localisé.

Ne pas afficher de faux concerts ni de contenu statique.

## 5. Détails du concert

Si cela s'intègre proprement à l'interface existante, ajouter également un bouton cœur dans `EventDetailActivity`.

Il doit utiliser exactement le même système de persistance que les cartes.

Ne pas modifier le fonctionnement actuel de la navigation vers les détails.

## 6. Internationalisation

Ajouter toutes les nouvelles chaînes dans :

- `res/values/strings.xml`
- `res/values-fr/strings.xml`
- `res/values-ar/strings.xml`

Traduire notamment :

- Ajouter aux favoris.
- Retirer des favoris.
- Aucun favori enregistré.
- Les concerts que vous enregistrez apparaîtront ici.

Ne pas introduire de texte visible codé en dur dans les layouts ou les classes Java.

Vérifier que les boutons et les icônes restent correctement positionnés en RTL.

## 7. Gestion des cas particuliers

Vérifier notamment :

- L'ajout répété du même concert ne crée pas de doublon.
- La suppression d'un favori fonctionne correctement.
- Un concert inconnu ou supprimé du repository ne provoque pas de crash.
- Une liste vide est correctement affichée.
- L'état des cœurs est correct après navigation entre les onglets.
- Les favoris restent présents après redémarrage de l'application.

## 8. Hors périmètre

Ne pas implémenter :

- Comptes utilisateurs.
- Firebase ou backend.
- Synchronisation entre appareils.
- Réservations.
- Paiements.
- Cartes ou GPS.
- Notifications.
- Nouvelles fonctionnalités de recherche.

## 9. Validation

Après l'implémentation :

1. Vérifier que le projet compile avec `app:assembleDebug`.
2. Corriger les erreurs de compilation.
3. Vérifier que les anciennes fonctionnalités fonctionnent toujours.
4. Fournir un résumé des fichiers créés et modifiés.
5. Expliquer brièvement l'architecture SQLite choisie.
6. Fournir une liste de tests manuels à effectuer.

Ne déclare pas la phase terminée avant que les tests manuels soient effectués.

**Important :** commence par analyser le code existant. Ne réécris pas les composants qui fonctionnent déjà. Effectue uniquement les modifications nécessaires à cette phase.