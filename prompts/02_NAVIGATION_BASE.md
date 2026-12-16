# Prompt 02 — Première interface et navigation minimale

À utiliser après la validation du multilingue.

---

Lis `AI_INSTRUCTIONS.md`, `UI_UX.md` et `LOCALISATION.md`.

Je veux maintenant une première interface fonctionnelle pour Next Gig, sans backend et sans données réelles.

## Objectif
Transformer l'écran de départ en une base visuelle simple et propre pour une application de découverte de concerts en Tunisie.

## Contraintes
- Java et XML uniquement.
- Réutilise l'Activity et le layout existants lorsque c'est raisonnable.
- Tous les textes viennent des ressources FR/AR/EN.
- Préserve le support RTL.
- N'ajoute pas Firebase, SQLite, API, carte ou dépendance externe à cette étape.

## Écrans minimaux
1. Accueil / Découvrir : titre Next Gig et quelques événements fictifs clairement indiqués comme exemples.
2. Détail d'un événement fictif.
3. Profil / menu simple ou écran de connexion temporaire.

Mets en place une navigation Android simple et compréhensible. N'ajoute pas de bibliothèque de navigation si les composants Android existants suffisent.

## Design
- Interface moderne liée à la musique live.
- Hiérarchie visuelle claire.
- Contraste et lisibilité.
- Composants XML réutilisables si cela simplifie réellement le code.
- Prévoir des textes assez longs pour vérifier les traductions.

## Validation
- Compile et corrige les erreurs.
- Vérifie que l'accueil s'ouvre.
- Vérifie que la navigation entre les écrans fonctionne.
- Signale les éléments encore temporaires.

Ne commence pas l'authentification ni la base de données. Termine par un résumé des fichiers créés/modifiés.
