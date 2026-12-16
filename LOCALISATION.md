# Internationalisation et langues — Next Gig

## 1. Langues requises

L'application doit prendre en charge :
- français (`fr`) ;
- anglais (`en`) ;
- arabe (`ar`).

Prévoir l'anglais comme langue de base dans `res/values/strings.xml`, puis les traductions dans :
- `res/values-fr/strings.xml`
- `res/values-ar/strings.xml`

Si le projet utilise une configuration Android plus récente pour les langues par application, l'assistant doit vérifier la compatibilité avant de l'ajouter. Ne pas modifier le `minSdk` uniquement pour cette fonctionnalité sans justification.

## 2. Règles obligatoires

- Aucun texte destiné à l'utilisateur ne doit être codé en dur dans Java ou XML.
- Utiliser `@string/...` dans les layouts et `getString(R.string...)` en Java.
- Les trois fichiers doivent contenir les mêmes clés.
- Ne pas traduire les noms de marque ou les noms propres sans raison.
- Les formats de date, heure et nombres doivent respecter la langue et la locale.
- Ne pas utiliser de drapeaux nationaux pour représenter une langue.

## 3. Arabe et RTL

- Déclarer le support RTL dans le manifeste (`android:supportsRtl="true"`) après inspection.
- Utiliser `start` et `end` au lieu de `left` et `right` dans les layouts.
- Vérifier l'alignement, les icônes directionnelles, les marges et la navigation en RTL.
- Ne pas inverser automatiquement les éléments qui ne doivent pas l'être (par exemple les chiffres, certains identifiants ou contenus musicaux).
- Tester au minimum un écran principal en français, anglais et arabe.

## 4. Sélecteur de langue

La préférence de langue pourra être ajoutée dans les paramètres. Pour le premier socle, il suffit de préparer correctement les ressources et de vérifier que le système Android peut afficher les traductions selon la langue de l'appareil.

Ne pas construire un sélecteur de langue personnalisé avant que la base multilingue soit fonctionnelle.
