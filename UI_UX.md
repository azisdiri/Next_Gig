# Spécifications UI/UX — Next Gig

## 1. Direction visuelle

Créer une identité contemporaine inspirée de la scène musicale live : expressive, lisible et adaptée à une utilisation mobile.

Piste visuelle initiale :
- thème sombre possible, mais conserver un contraste élevé ;
- couleur d'accent vive utilisée avec modération ;
- cartes d'événements avec titre, artiste, date et ville ;
- typographie claire ;
- composants cohérents entre les écrans.

Ne pas copier l'interface d'une application existante. Les images et données temporaires doivent être clairement considérées comme des contenus de démonstration.

## 2. Navigation initiale

La première étape doit rester minimale :
- écran d'accueil / découverte ;
- écran de connexion ou d'inscription temporaire, sans backend à ce stade ;
- écran de profil ou menu de navigation ;
- écran de détail d'événement de démonstration.

Gemini doit d'abord examiner l'Activity créée par le modèle « Empty Views Activity » et proposer la modification minimale nécessaire.

## 3. Écrans métier prévus

### Public
- Découverte des concerts.
- Recherche et filtres.
- Détail d'un concert.
- Profil d'artiste.
- Profil d'un lieu.
- Favoris.
- Mes réservations.

### Musicien
- Tableau de bord.
- Profil artiste/groupe.
- Opportunités et invitations.
- Mes concerts.

### Propriétaire de lieu
- Tableau de bord.
- Profil de l'établissement.
- Création/modification d'événement.
- Gestion des candidatures et réservations.

### Administration
- Liste des comptes, lieux et événements à modérer.

## 4. États d'interface à prévoir

Pour les écrans qui chargent des données :
- chargement ;
- contenu disponible ;
- liste vide ;
- erreur et possibilité de réessayer ;
- absence de connexion, lorsque le mode hors ligne sera implémenté.

## 5. Accessibilité et langues

- Tous les textes visibles doivent provenir des ressources Android.
- Les mises en page doivent fonctionner en français, anglais et arabe.
- Les vues doivent respecter le sens de lecture RTL en arabe.
- Utiliser `start` / `end` plutôt que `left` / `right` lorsque c'est pertinent.
- Éviter les textes intégrés dans les images.
- Vérifier les écrans avec des textes plus longs en français et en arabe.
