# Architecture technique — Next Gig

## 1. Contraintes

- Application Android native.
- Langage : **Java uniquement**.
- Interface : **XML Android Views**.
- IDE : Android Studio.
- Ne pas utiliser Kotlin, Jetpack Compose ou des fichiers `.kt`.
- Conserver le système de build et les versions déjà présents dans le projet, sauf nécessité démontrée.

## 2. Architecture visée

Pour un projet universitaire de taille modérée, adopter une séparation simple des responsabilités :

- `ui` : Activities, Fragments, adapters et composants d'interface.
- `data` : sources de données et repositories.
- `model` : objets métier Java.
- `util` : constantes et utilitaires.
- `res` : layouts, drawables, couleurs, thèmes et traductions.

Ne pas introduire une architecture complexe ou de nombreuses bibliothèques sans justification.

## 3. Organisation indicative

Adapter les noms au package réel du projet :

```text
app/src/main/
├── java/<package>/
│   ├── ui/
│   │   ├── MainActivity.java
│   │   ├── home/
│   │   ├── events/
│   │   ├── artists/
│   │   ├── venues/
│   │   └── profile/
│   ├── model/
│   ├── data/
│   │   ├── local/
│   │   ├── remote/
│   │   └── repository/
│   └── util/
└── res/
    ├── layout/
    ├── drawable/
    ├── mipmap/
    ├── values/
    ├── values-fr/
    ├── values-ar/
    └── ...
```

Cette structure est indicative. Ne pas déplacer `MainActivity` ni renommer le package avant d'avoir inspecté le projet et expliqué les changements.

## 4. Données locales et distantes

Architecture envisagée pour les phases suivantes :

- SQLite (ou une couche d'accès SQLite en Java) pour les données locales exigées par le projet.
- Firebase Authentication pour l'authentification, si retenu après vérification des exigences et de la configuration.
- Cloud Firestore comme base distante, si compatible avec le cahier des charges.
- Firebase Storage pour les images, si nécessaire.

Ne pas ajouter Firebase à la première étape. Commencer par un projet qui compile, les ressources multilingues et la navigation de base. La stratégie de synchronisation locale/distante sera conçue avant d'implémenter les écritures de données.

## 5. Cartographie — phase ultérieure

La carte n'est pas à développer dans le socle initial. Prévoir simplement que les lieux pourront posséder :
- une adresse textuelle ;
- une ville et un gouvernorat ;
- une latitude ;
- une longitude.

OpenStreetMap est une source de données cartographiques, pas à lui seul un SDK Android complet. Organic Maps est principalement une application de navigation et ne doit pas être supposé fournir une API intégrable sans vérification. Au moment d'ajouter la carte, comparer des solutions compatibles Android et leurs conditions d'utilisation (par exemple MapLibre avec une source de tuiles autorisée). Respecter les règles d'attribution et les limites d'utilisation des fournisseurs.

## 6. Principes de qualité

- Une classe doit avoir une responsabilité claire.
- Éviter les gros fichiers Activity qui contiennent toute la logique.
- Ne pas coder les textes visibles directement dans les fichiers Java ou XML : utiliser `strings.xml`.
- Ne pas stocker de secrets privés ou de clés serveur dans l'application Android.
- Valider les entrées utilisateur.
- Gérer les états de chargement, erreur et absence de données.
- Compiler et tester après chaque étape.
