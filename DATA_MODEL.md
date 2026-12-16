# DATA_MODEL.md — Next Gig

## 1. Objectif

Définir les principales entités métier de Next Gig et leurs relations.

La première implémentation utilise des données locales fictives en mémoire. Aucune base de données distante ou locale n'est intégrée à cette étape.

## 2. Entités principales

### Artist
Représente un musicien ou un groupe.

- `id` : identifiant unique
- `name` : nom de l'artiste ou du groupe
- `description` : biographie ou présentation
- `genres` : genres musicaux

### Venue
Représente un établissement accueillant des concerts.

- `id` : identifiant unique
- `name` : nom du lieu
- `address` : adresse
- `city` : ville
- `governorate` : gouvernorat
- `latitude` : latitude (facultative)
- `longitude` : longitude (facultative)
- `capacity` : capacité maximale

Les coordonnées seront utilisées ultérieurement pour l'intégration des cartes.

### Event
Représente un concert ou un événement musical.

- `id` : identifiant unique
- `title` : titre de l'événement
- `description` : description
- `artistId` : identifiant de l'artiste
- `venueId` : identifiant du lieu
- `genre` : genre musical
- `startTimeMillis` : date et heure de début, sous forme de timestamp
- `priceTnd` : prix indicatif en dinars tunisiens

## 3. Relations

- Un artiste peut participer à plusieurs événements.
- Un lieu peut accueillir plusieurs événements.
- Un événement référence un artiste et un lieu à l'aide de leurs identifiants.

## 4. Gestion des données pour la Phase 2

Créer un `EventRepository` qui fournit :

- La liste des événements de démonstration.
- La liste des événements à venir.
- La recherche d'un événement par identifiant.
- L'accès aux artistes et aux lieux associés.

Les données restent en mémoire pendant l'exécution de l'application. Elles ne sont pas persistées après fermeture.

## 5. Données de démonstration

Utiliser plusieurs événements fictifs situés dans différentes villes tunisiennes.

Les données doivent être clairement identifiées comme données de démonstration. Ne pas présenter de faux événements comme des événements réels.

## 6. Évolutions futures

Les entités suivantes seront ajoutées dans des phases ultérieures :

- `User` : utilisateur et rôle.
- `Reservation` : réservation d'une place.
- `Favorite` : événement ou artiste enregistré en favori.

Une base de données et un backend pourront remplacer le repository local sans nécessiter une réécriture complète de l'interface.