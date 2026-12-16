# Phase 2 — Modèle de données et contenu dynamique

Tu travailles sur le projet Android **Next Gig**, une application de découverte et de gestion de concerts en Tunisie.

## Contexte technique obligatoire

- Java uniquement.
- Android XML Views uniquement.
- Package : `com.example.nextgig`.
- Architecture Android actuelle basée sur `MainActivity`, des Fragments et `EventDetailActivity`.
- Conserver les dépendances existantes autant que possible.
- Conserver la compatibilité avec les ressources multilingues FR/AR/EN.
- Respecter le support RTL arabe.
- Ne pas utiliser Kotlin, Jetpack Compose ou Flutter.

Consulte d'abord `README.md`, `PROJECT.md`, `ARCHITECTURE.md`, `DATA_MODEL.md`, `ROADMAP.md` et `AI_INSTRUCTIONS.md` lorsqu'ils existent.

## Objectif

Remplacer les contenus de concerts codés individuellement dans les layouts par un véritable modèle de données Java et un repository local.

## Étape 1 — Modèles Java

Créer les classes suivantes dans un package approprié :

- `Artist`
- `Venue`
- `Event`

Utiliser des attributs privés, des constructeurs et des getters nécessaires.

Respecter les champs décrits dans `DATA_MODEL.md`.

Pour les dates, utiliser un timestamp en millisecondes (`long startTimeMillis`).

Les coordonnées géographiques de `Venue` doivent être facultatives (`Double`).

## Étape 2 — Repository

Créer `EventRepository`.

Il doit fournir au minimum :

- `getAllEvents()`
- `getUpcomingEvents()`
- `getEventById(String id)`
- L'accès aux artistes et aux lieux associés.

Le repository doit contenir plusieurs événements fictifs dans différentes villes tunisiennes : Tunis, Sousse, Sfax, Hammamet, Nabeul, Bizerte, etc.

Utiliser des données clairement identifiées comme fictives ou de démonstration.

Prévoir des dates de démonstration futures calculées dynamiquement afin que les événements ne deviennent pas immédiatement obsolètes.

Aucune base de données, API ou connexion Internet n'est nécessaire.

## Étape 3 — Écran Accueil

Remplacer le concert codé individuellement par une liste de concerts générée à partir du repository.

Afficher plusieurs événements avec leurs informations principales :

- Titre
- Artiste
- Lieu et ville
- Date

Conserver le style visuel général déjà présent.

## Étape 4 — Écran Explorer

Afficher les événements provenant du même repository.

Ne pas implémenter encore la recherche ou les filtres fonctionnels. Ils seront traités dans une étape ultérieure.

## Étape 5 — Détails d'un événement

Modifier la navigation vers `EventDetailActivity` :

- Transmettre l'identifiant de l'événement avec un Intent.
- Récupérer l'événement correspondant depuis le repository.
- Afficher ses véritables informations.
- Gérer proprement un identifiant absent ou inconnu.

Ne plus utiliser des valeurs fixes pour remplir l'écran de détail.

## Contraintes importantes

- Ne pas modifier inutilement la navigation existante.
- Ne pas supprimer les traductions existantes.
- Ajouter les nouvelles chaînes d'interface dans les trois fichiers `strings.xml`.
- Ne pas traduire artificiellement les noms propres des artistes et des lieux.
- Ne pas implémenter Firebase, SQLite, Room, authentification, paiements, réservations réelles ou cartes.
- Ne pas ajouter de dépendance sans nécessité.
- Éviter de dupliquer les mêmes données dans plusieurs Fragments.
- Garder le code simple et compréhensible pour un étudiant qui apprend Android Java.

## Validation

À la fin :

1. Exécuter `app:assembleDebug`.
2. Vérifier que les quatre onglets fonctionnent toujours.
3. Vérifier que Home et Explore utilisent le même repository.
4. Vérifier que chaque événement ouvre les bons détails.
5. Vérifier les ressources FR/AR/EN.
6. Vérifier que le support RTL n'a pas été cassé.

Ne commence pas les fonctionnalités de la phase suivante.

Présente un résumé des fichiers créés et modifiés, des fonctionnalités réalisées, des limitations restantes et du résultat de compilation.