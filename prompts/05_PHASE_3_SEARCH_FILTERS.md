# Phase 3 — Recherche et filtres fonctionnels

## 1. Objectif

Rendre l'écran **Explorer** de Next Gig réellement fonctionnel en ajoutant la recherche de concerts et les filtres par genre musical et par ville.

Cette phase doit utiliser exclusivement les données locales déjà présentes dans `EventRepository`.

L'objectif est d'améliorer les fonctionnalités existantes sans modifier inutilement l'architecture ou commencer les phases suivantes.

## 2. Documentation à consulter

Avant toute modification, lire les documents suivants s'ils existent :

- `README.md`
- `PROJECT.md`
- `ARCHITECTURE.md`
- `DATA_MODEL.md`
- `ROADMAP.md`
- `UI_UX.md`
- `AI_INSTRUCTIONS.md`

Inspecter également l'implémentation actuelle de :

- `ExploreFragment.java`
- `EventRepository.java`
- `EventAdapter.java`
- `fragment_explore.xml`
- `item_event.xml`
- Les fichiers `strings.xml` des trois langues.

Ne pas supposer que les fichiers correspondent exactement à une architecture théorique : inspecter le code réel avant de commencer.

## 3. Fonctionnalités à implémenter

### A. Recherche

Ajouter une recherche dynamique permettant de trouver un événement à partir de :

- Son titre.
- Le nom de l'artiste associé.

La recherche doit être insensible à la casse pour les langues qui utilisent des majuscules et minuscules.

Les résultats doivent se mettre à jour pendant la saisie, sans nécessiter un bouton de validation.

### B. Filtre par genre musical

Permettre à l'utilisateur de sélectionner un genre musical.

Les genres disponibles doivent être dérivés des événements présents dans le repository, et non d'une liste arbitraire indépendante des données.

Prévoir une option permettant de ne pas appliquer de filtre de genre (« Tous »).

### C. Filtre par ville

Permettre à l'utilisateur de sélectionner une ville.

Les villes disponibles doivent être dérivées des lieux associés aux événements du repository.

Prévoir également une option « Toutes ».

### D. Combinaison des filtres

Les filtres doivent fonctionner simultanément.

Exemple :

- Recherche : « jazz »
- Genre : « Jazz »
- Ville : « Tunis »

Les résultats doivent satisfaire les trois critères.

Un critère non sélectionné ne doit pas limiter les résultats.

### E. Réinitialisation

Ajouter une action visible « Effacer les filtres » ou équivalent.

Cette action doit :

- Vider le champ de recherche.
- Réinitialiser le genre.
- Réinitialiser la ville.
- Réafficher tous les événements.

### F. État vide

Lorsqu'aucun événement ne correspond aux critères, afficher un message explicite et traduit.

Ne pas laisser simplement une liste vide sans explication.

## 4. Architecture et implémentation

- Conserver Java et XML Android Views.
- Conserver l'architecture actuelle basée sur `EventRepository`.
- Conserver le `RecyclerView` et `EventAdapter`.
- Ne pas créer un deuxième repository.
- Ne pas dupliquer les données des événements dans `ExploreFragment`.
- Ajouter une méthode de filtrage dans le repository si cela améliore la séparation des responsabilités.
- La logique de recherche et de filtrage doit être centralisée et cohérente.
- Mettre à jour l'adaptateur avec les résultats filtrés sans recréer inutilement toute l'interface.
- Éviter les traitements inutiles à chaque frappe.
- Ne pas introduire de dépendances supplémentaires.

## 5. Interface utilisateur

Adapter l'écran Explorer existant plutôt que de le reconstruire entièrement.

L'interface doit rester simple, lisible et cohérente avec le design actuel.

Prévoir :

- Un champ de recherche.
- Une section de filtres par genre.
- Une section de filtres par ville.
- Une action pour réinitialiser les filtres.
- La liste des événements.
- Un état vide lorsque nécessaire.

Utiliser les composants Material déjà disponibles dans le projet lorsque cela est pertinent.

Les filtres doivent rester utilisables sur les petits écrans et ne pas provoquer de débordement horizontal.

## 6. Internationalisation

Maintenir les trois langues :

- Anglais : `values/strings.xml`
- Français : `values-fr/strings.xml`
- Arabe : `values-ar/strings.xml`

Toute nouvelle chaîne visible doit être ajoutée dans les trois fichiers.

Respecter le support RTL existant.

Ne pas coder directement les textes visibles dans les fichiers Java ou XML.

## 7. Limites strictes de cette phase

Ne pas implémenter :

- Firebase ou un backend.
- SQLite, Room ou une autre base de données.
- Authentification ou inscription.
- Réservations réelles.
- Paiements.
- Cartes ou GPS.
- Nouveaux rôles ou tableaux de bord.
- De nouvelles fonctionnalités non demandées.

Les données restent locales et en mémoire.

## 8. Validation obligatoire

Après l'implémentation :

1. Exécuter `app:assembleDebug`.
2. Corriger les erreurs de compilation éventuelles.
3. Vérifier que Home et Explorer utilisent toujours le même repository.
4. Vérifier que la recherche trouve les événements par titre et par artiste.
5. Vérifier les filtres par genre et par ville.
6. Vérifier leur combinaison.
7. Vérifier la réinitialisation complète.
8. Vérifier l'état vide.
9. Vérifier que l'ouverture des détails d'un événement fonctionne toujours.
10. Vérifier les ressources anglaises, françaises et arabes.

## 9. Rapport final

À la fin, fournir :

- Les fichiers créés et modifiés.
- Les fonctionnalités réellement implémentées.
- Les éventuels problèmes rencontrés.
- Le résultat de `app:assembleDebug`.
- Les tests qui restent à effectuer manuellement.

Ne pas déclarer une fonctionnalité terminée si elle n'a pas été implémentée et vérifiée.

**Important : implémenter uniquement la Phase 3. Ne pas commencer la Phase 4.**