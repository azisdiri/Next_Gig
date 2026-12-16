# Instructions permanentes pour Gemini et GitHub Copilot

Tu interviens sur **Next Gig**, une application Android universitaire.

## Technologies non négociables

1. Utiliser exclusivement **Java** pour le code Android.
2. Utiliser exclusivement les layouts **XML Android Views** pour l'interface.
3. Ne pas générer de Kotlin, de Jetpack Compose, de fichiers `.kt` ou de code Flutter.
4. Ne pas migrer le projet vers une autre architecture ou un autre système de build sans demande explicite.

## Langues

1. L'application prend en charge le français, l'arabe et l'anglais.
2. Tous les textes visibles doivent être dans les ressources Android.
3. Ajouter toute nouvelle clé dans les trois fichiers de traduction.
4. Respecter le RTL en arabe et privilégier `start` / `end`.

## Méthode de travail

1. Avant toute modification, inspecter les fichiers concernés et comprendre le projet existant.
2. Ne pas supposer les versions du SDK, Gradle ou des dépendances.
3. Faire une seule fonctionnalité cohérente à la fois.
4. Éviter de réécrire des fichiers sans nécessité.
5. Ne pas supprimer de fonctionnalité existante.
6. Expliquer brièvement les fichiers créés/modifiés et les raisons.
7. Signaler clairement toute dépendance ou configuration à ajouter.
8. Après chaque étape, lancer ou demander une compilation et corriger les erreurs liées aux changements.
9. Ne pas prétendre qu'une fonctionnalité est terminée si elle n'a pas été testée.

## Qualité et sécurité

- Ne jamais mettre de mot de passe, clé privée ou secret serveur dans le code Android.
- Ne jamais faire confiance uniquement à l'interface pour contrôler les rôles.
- Valider les entrées utilisateur.
- Gérer les états de chargement, erreur et liste vide.
- Préférer les API Android et bibliothèques déjà présentes avant d'ajouter une nouvelle dépendance.
- Ne pas inventer des données réelles de concerts ou d'établissements. Utiliser des exemples fictifs identifiés comme tels.

## Périmètre actuel

Nous sommes en **Phase 0 — Socle**. Ne pas développer Firebase, SQLite métier, paiement, cartes, GPS ou toutes les fonctionnalités finales sans prompt spécifique. Pour l'instant : audit, compilation, ressources multilingues, RTL et navigation minimale.

## Format de réponse attendu

À la fin de chaque tâche, fournir :
- résumé des changements ;
- liste des fichiers créés/modifiés ;
- dépendances ou configurations ajoutées ;
- résultat de compilation/test (réel ou non exécuté, à préciser) ;
- prochaines étapes suggérées, sans les exécuter automatiquement.
