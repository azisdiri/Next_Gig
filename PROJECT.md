# Présentation du projet — Next Gig

## 1. Contexte

La découverte des concerts et la mise en relation entre artistes et établissements peuvent être difficiles, notamment lorsque les informations sont dispersées sur plusieurs réseaux sociaux et pages web.

Next Gig vise à centraliser les événements musicaux en Tunisie dans une application mobile.

## 2. Objectif général

Concevoir et développer une application Android permettant de publier, découvrir et gérer des concerts, tout en respectant les exigences pédagogiques du projet universitaire.

## 3. Public cible et rôles

### 3.1 Public / mélomanes
- Créer un compte et se connecter.
- Découvrir les concerts.
- Rechercher et filtrer les événements.
- Consulter les détails d'un concert et son lieu.
- Ajouter des événements aux favoris.
- Effectuer une réservation lorsque celle-ci est proposée.

### 3.2 Musiciens et groupes
- Créer un profil d'artiste ou de groupe.
- Présenter une biographie, un genre musical et des liens multimédias.
- Consulter les opportunités de concerts.
- Proposer leur candidature à un établissement ou répondre à une invitation.
- Consulter leurs événements à venir.

### 3.3 Propriétaires de lieux
- Créer un profil d'établissement : café, restaurant, bar, salle ou espace culturel.
- Décrire le lieu et ses coordonnées.
- Publier et gérer des événements.
- Consulter les demandes de participation des artistes.
- Consulter les réservations associées à leurs événements.

### 3.4 Administrateur
Rôle de gestion de la plateforme : modération des comptes, lieux et événements, traitement des signalements. Ce rôle peut être limité à une interface de démonstration si le temps du projet est réduit.

## 4. Périmètre géographique

La première version cible la Tunisie. Les villes, gouvernorats, adresses et coordonnées doivent être modélisés de manière à pouvoir être étendus ultérieurement.

Ne pas inventer de lieux ou de concerts réels. Pour les tests, utiliser des données fictives clairement identifiées comme telles.

## 5. Fonctionnalités principales envisagées

- Inscription, connexion et déconnexion.
- Gestion du profil selon le rôle.
- Consultation et recherche de concerts.
- Filtres par ville, date et genre musical.
- Création et modification d'événements par les utilisateurs autorisés.
- Favoris.
- Réservations gratuites dans le périmètre initial.
- Notifications et rappels, si le temps le permet.
- Affichage cartographique des lieux dans une phase ultérieure.

## 6. Règles métier initiales

- Un événement possède un lieu, une date/heure de début et un statut.
- Un événement publié doit avoir les informations minimales nécessaires : titre, artiste ou organisateur, lieu, date et description.
- Seul le propriétaire ou gestionnaire autorisé peut modifier un événement.
- Un utilisateur ne peut pas réserver au-delà de la capacité disponible.
- Les réservations doivent avoir un statut (par exemple : en attente, confirmée, annulée).
- Les autorisations doivent être vérifiées côté serveur lorsque le backend sera intégré ; masquer un bouton dans l'application ne constitue pas une protection suffisante.

## 7. Hors périmètre de la première étape

Ne pas développer immédiatement :
- paiement en ligne ;
- messagerie instantanée ;
- streaming audio ;
- recommandations algorithmiques ;
- cartographie et géolocalisation ;
- interface d'administration complète.

Ces éléments pourront être ajoutés après validation du socle.
