# Gemini Agent Prompt — Phase 5 Implementation

You are working on **Next Gig**, an Android application for discovering music events in Tunisia.

Your task is to implement **Phase 5 — Artist and Venue Profiles**, following the requirements in `PHASE_5_SPEC.md`.

Project root:

`C:/Users/aziz/AndroidStudioProjects/NextGig/`

## 1. Mandatory first step: inspect the project

Before writing or modifying code, inspect:

- `Artist.java`
- `Venue.java`
- `Event.java`
- `EventRepository.java`
- `EventDetailActivity.java`
- `activity_event_detail.xml`
- Existing navigation and Activity structure.
- Existing drawable and mipmap resources.
- English, French, and Arabic string resources.

Understand the existing implementation before making decisions.

Do not assume constructors, field names, package names, or navigation patterns. Use the actual project structure.

First, report a short implementation plan based on what you find. Then proceed with implementation.

## 2. Implementation tasks

### Task A — Extend the models

Inspect `Artist` and `Venue`.

Add only the fields needed for the new profile functionality.

Artist information should support:

- Biography or description.
- Profile image reference.
- City, if not already available.

Venue information should support:

- Description.
- Image reference.
- Latitude.
- Longitude.

Important:

- Preserve existing constructors and methods when possible.
- If constructors need to change, update all usages.
- Geographic coordinates must be optional.
- Avoid breaking existing demo events.
- Use a consistent image-reference strategy that can later support both local resources and remote URLs.

### Task B — Update demo data

Extend `EventRepository` with realistic Tunisian demo information.

Include:

- Multiple artists and bands.
- Different music genres.
- Artists from different Tunisian cities.
- Multiple venues.
- Realistic venue descriptions and addresses.
- Geographic coordinates for venues where possible.

Do not invent image URLs.

Use local image resources for the current implementation. If suitable images are unavailable, use attractive placeholders and clearly structured image references.

Keep all existing event IDs and relationships intact.

### Task C — Create Artist Profile screen

Create an Artist Profile Activity or use the existing navigation architecture if a better pattern already exists.

The screen should display:

- Artist image.
- Artist or band name.
- Genres.
- City.
- Biography.

Use a clean, modern layout consistent with the existing application.

Handle missing data gracefully.

### Task D — Create Venue Profile screen

Create a Venue Profile Activity or use the existing navigation architecture.

The screen should display:

- Venue image.
- Venue name.
- Description.
- Address.
- City.

Prepare the screen for a future map section, but do not render a map yet.

If coordinates exist, keep them accessible through the model. If they do not exist, the screen must still work normally.

### Task E — Integrate profiles into event details

Modify the existing event details screen.

The artist section must be clickable and open the correct artist profile.

The venue section must be clickable and open the correct venue profile.

Pass stable IDs through Intent extras rather than passing entire model objects.

Preserve:

- Existing event information.
- Favorite functionality.
- Existing navigation behavior.
- Existing booking placeholder behavior.

### Task F — Images and placeholders

Use local Android drawable resources.

Requirements:

- Display artist and venue images.
- Use appropriate placeholders when an image is missing.
- Avoid broken-image states.
- Keep image dimensions and cropping consistent.
- Add accessibility descriptions.

Do not add an image-loading library unless the existing project genuinely requires one.

Do not download random images or invent external URLs.

### Task G — Localization and RTL

Add all new visible strings to:

- `res/values/strings.xml`
- `res/values-fr/strings.xml`
- `res/values-ar/strings.xml`

Do not hardcode user-facing text in Java or XML.

Verify that layouts use RTL-compatible positioning and alignment.

## 3. Strict scope restrictions

Do NOT implement:

- Maps or map SDKs.
- GPS or location permissions.
- Music playback.
- Video playback.
- Online image loading.
- Backend or Firebase.
- Authentication.
- Booking or payment systems.
- New bottom navigation tabs.

These are planned for future phases.

The objective is to establish a solid profile system, not to implement the entire application at once.

## 4. Code quality requirements

- Java only.
- XML layouts only.
- No Kotlin.
- No Jetpack Compose.
- Follow existing package conventions.
- Reuse existing repository patterns.
- Avoid unnecessary dependencies.
- Avoid duplicated data.
- Handle null values safely.
- Keep Activities and models reasonably separated.
- Do not remove existing working features.

## 5. Validation

After implementation:

1. Run `app:assembleDebug`.
2. Fix all compilation errors.
3. Inspect resource references and localization files.
4. Verify all Activity declarations in `AndroidManifest.xml`.
5. Verify that all profile navigation uses valid IDs.
6. Check that existing favorites and event navigation remain intact.

Do not claim manual tests have passed unless they have actually been performed.

## 6. Final report

Provide:

1. Files created.
2. Files modified.
3. Changes to models and repository.
4. How artist and venue navigation works.
5. How images and placeholders work.
6. How coordinates are stored.
7. Build result.
8. Manual test checklist.
9. Known limitations.

**Important:** Do not move on to Phase 6. Stop after Phase 5 is implemented and validated.