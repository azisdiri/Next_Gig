# Phase 5 — Artist and Venue Profiles

## 1. Objective

Develop dedicated profile screens for artists, bands, and music venues in Next Gig.

The goal is to make events more informative and visually engaging while preparing the application architecture for future map integration, artist photos, and music/video teasers.

The application targets the Tunisian music and events scene.

## 2. Existing project context

The application currently uses:

- Java.
- Android Studio.
- XML layouts and Android Views.
- Bottom navigation: Home, Explore, Favorites, Profile.
- `Artist`, `Venue`, and `Event` models.
- `EventRepository` for demo data.
- `EventDetailActivity` for event details.
- SQLite persistence for favorites.
- English, French, and Arabic localization, including RTL support.

These features must remain functional.

## 3. Functional requirements

### 3.1 Artist and band profiles

Each artist profile should display:

- Artist or band name.
- Profile image.
- Biography or description.
- Music genres.
- City.
- Optional additional information if already supported by the existing model.

Users must be able to open an artist profile from an event's details.

### 3.2 Venue profiles

Each venue profile should display:

- Venue name.
- Venue image.
- Description.
- Full address.
- City.
- Geographic coordinates (latitude and longitude), when available.

Users must be able to open a venue profile from an event's details.

### 3.3 Event integration

The existing event details screen should provide clearly identifiable, clickable artist and venue sections.

- Selecting the artist opens the corresponding artist profile.
- Selecting the venue opens the corresponding venue profile.
- Existing event information and favorite functionality must remain intact.

### 3.4 Images

Prepare the application to display:

- Artist and band photographs.
- Venue photographs.
- Event posters, where applicable.

For this phase:

- Use local demo images stored in Android resources.
- Provide appropriate placeholder images when an image is unavailable.
- Avoid downloading random images from external URLs.
- Do not require an external image service or API.

The data structure should allow image references