# Prompt 00 — Audit du projet existant

Copie ce prompt dans Gemini Agent dans Android Studio.

---

Tu vas travailler sur mon application universitaire **Next Gig**.

Le projet vient d'être créé avec le modèle **Empty Views Activity**. Pour cette première tâche, je ne veux pas encore développer de fonctionnalité métier.

Lis d'abord `AI_INSTRUCTIONS.md`, `PROJECT.md`, `ARCHITECTURE.md` et `ROADMAP.md` s'ils sont présents.

## Contraintes
- Android natif.
- Java uniquement.
- XML Android Views uniquement.
- Français, arabe et anglais à terme.
- Application destinée à la Tunisie.
- Aucun Kotlin et aucun Jetpack Compose.

## Travail demandé
1. Inspecte la structure actuelle du projet.
2. Identifie le nom du package, la classe Activity de démarrage, le layout associé, `minSdk`, `targetSdk`, la version de Java, Gradle et Android Gradle Plugin.
3. Vérifie les dépendances déjà présentes.
4. Identifie les fichiers qu'il faudra modifier pour préparer le multilingue et le RTL.
5. Vérifie si le projet compile actuellement, si tu peux lancer une compilation.
6. Ne modifie aucun fichier pour le moment.

## Réponse attendue
Présente :
- la structure actuelle ;
- les versions et configurations détectées ;
- les éventuels problèmes ;
- un plan minimal de modifications pour la Phase 0.

Attends ma validation avant de modifier le projet.
