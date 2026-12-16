# Next Gig — Documentation du projet

**Version :** 0.1 — cadrage initial  
**Plateforme :** Android  
**Pays cible :** Tunisie  
**Langues :** français, arabe et anglais  
**Technologies imposées :** Java et XML (Android Views)

## Objectif

Next Gig est une application Android qui met en relation :
- les musiciens et groupes qui souhaitent annoncer leurs concerts ;
- les propriétaires de cafés, restaurants, bars et autres lieux qui accueillent des concerts ;
- le public qui souhaite découvrir des événements musicaux en Tunisie.

Cette première version de la documentation prépare le socle du projet. Elle ne demande pas encore d'implémenter les cartes, le paiement ou toutes les fonctionnalités métier.

## Ordre de travail

1. Auditer le projet Android Studio existant.
2. Définir une structure Java/XML simple et cohérente.
3. Mettre en place les ressources multilingues (français, anglais, arabe).
4. Créer une navigation de base et des écrans temporaires.
5. Vérifier la compilation et le comportement RTL.
6. Ajouter ensuite l'authentification, les profils, les événements, les réservations, les bases de données et enfin la cartographie.

## Fichiers

- `PROJECT.md` : vision, périmètre et acteurs.
- `ARCHITECTURE.md` : organisation technique.
- `UI_UX.md` : principes d'interface et écrans.
- `LOCALISATION.md` : règles FR/AR/EN et RTL.
- `DATA_MODEL.md` : modèle de données envisagé.
- `ROADMAP.md` : phases de réalisation.
- `AI_INSTRUCTIONS.md` : règles permanentes pour les assistants IA.
- `prompts/` : prompts à envoyer à Gemini ou Copilot dans l'ordre.

## Consigne importante

Les assistants doivent d'abord examiner le projet existant et ses versions de Gradle/Android Gradle Plugin/SDK. Ils ne doivent pas remplacer arbitrairement les fichiers de configuration ni migrer le projet vers Kotlin ou Jetpack Compose.
