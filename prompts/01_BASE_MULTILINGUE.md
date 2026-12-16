# Prompt 01 — Préparer les langues et le RTL

À utiliser après validation de l'audit.

---

Lis `AI_INSTRUCTIONS.md` et `LOCALISATION.md`.

Prépare le socle multilingue de Next Gig dans le projet Android existant.

## Contraintes
- Java uniquement.
- XML Android Views uniquement.
- Ne change pas les versions Gradle ou SDK sans nécessité démontrée.
- Ne crée pas de sélecteur de langue personnalisé pour le moment.

## Travail
1. Crée ou complète les ressources de chaînes pour anglais, français et arabe :
   - `res/values/strings.xml` (anglais par défaut) ;
   - `res/values-fr/strings.xml` ;
   - `res/values-ar/strings.xml`.
2. Les trois fichiers doivent avoir exactement les mêmes clés.
3. Prépare un petit ensemble de chaînes utiles : nom de l'application, bienvenue, découvrir, événements, artistes, lieux, profil, paramètres, connexion, inscription, retour, chargement, erreur et liste vide.
4. Active le support RTL dans le manifeste si nécessaire.
5. Dans les layouts concernés, privilégie `start` et `end` au lieu de `left` et `right`.
6. Ne code aucun texte utilisateur directement dans Java ou XML.
7. N'ajoute aucune dépendance pour cette tâche.

## Validation
- Vérifie que les ressources XML sont valides.
- Vérifie que les trois langues ont les mêmes clés.
- Compile le projet.
- Indique comment sélectionner l'arabe dans les paramètres Android pour tester le RTL.

Ne développe pas encore les écrans métier. Résume les fichiers modifiés et attends mon prochain prompt.
