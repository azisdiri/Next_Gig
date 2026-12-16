# Gemini Agent Prompt — Phase 6A: Maps and Venue Locations

You are working on the existing Android Studio project **Next Gig**.

Your task is to implement Phase 6A according to `PHASE_6A_SPEC.md`.

## 1. Mandatory project constraints

- Java only. Do not introduce Kotlin.
- Android Views and XML layouts only.
- Preserve the existing project architecture.
- Keep the existing English, French, and Arabic localization.
- Preserve RTL support.
- Do not rewrite unrelated Activities, models, or repository code.
- Do not break favorites, event navigation, or profile screens.
- Do not introduce paid APIs or mandatory subscriptions.
- Do not hardcode secret API keys.
- Do not implement Phase 6B features.

Read these files before making changes:

- `docs/PROJECT.md`
- `docs/ARCHITECTURE.md`
- `docs/UI_UX.md`
- `docs/LOCALISATION.md`
- `docs/DATA_MODEL.md`
- `docs/ROADMAP.md`
- `docs/AI_INSTRUCTIONS.md`
- `PHASE_6A_SPEC.md`

Also inspect the actual source files, especially:

- `Venue.java`
- `EventRepository.java`
- `VenueProfileActivity.java`
- `activity_venue_profile.xml`
- `AndroidManifest.xml`
- Existing Gradle files
- English, French, and Arabic string resources

Do not assume the documentation perfectly reflects the current implementation. The source code is authoritative.

## 2. Step 1 — Audit the existing implementation

Before editing anything:

1. Inspect the Venue model and its coordinate getters.
2. Inspect how VenueProfileActivity receives and resolves venue IDs.
3. Inspect the current venue profile layout.
4. Verify how the repository supplies demo venues.
5. Inspect the project's current Gradle configuration and minimum Android SDK.
6. Verify whether the existing demo venues have valid coordinates.

Report any compatibility issues before proceeding.

Do not replace existing model constructors or remove existing fields.

## 3. Step 2 — Select and validate the mapping technology

Investigate MapLibre Native Android as the preferred candidate.

Verify the following using current official documentation:

- Latest stable compatible Android SDK version.
- Maven Central dependency.
- Java API compatibility.
- XML `MapView` integration.
- Required Android lifecycle callbacks.
- Initialization requirements.
- Map style provider and URL.
- Whether the style provider requires an API key.
- Usage limits, licensing, and attribution requirements.

Important:

MapLibre is a map-rendering library, not a map-data provider. Select a suitable map style/tile provider separately.

Do not use an undocumented endpoint or assume a free provider permits unlimited production usage.

Do not use osmdroid as the default solution because its original repository is archived.

### Stop before implementation

Present a short technical proposal containing:

- Selected SDK and version.
- Selected style/tile provider.
- Gradle dependency.
- Whether an API key is necessary.
- Relevant usage limitations.
- Attribution requirements.

If no suitable provider can be verified, explain the issue and propose alternatives instead of silently choosing an unreliable service.

Wait for approval before adding the dependency or modifying project files.

## 4. Step 3 — Implement the venue map

After approval:

Add an interactive map section to `VenueProfileActivity`.

Requirements:

- Use the existing Venue latitude and longitude.
- Display a marker at the correct coordinates.
- Center the map camera on the venue.
- Support zoom and pan gestures.
- Preserve the current profile information and visual hierarchy.
- Give the map a reasonable height so it does not dominate the profile.
- Include visible map attribution.

Do not create fake coordinates or use hardcoded coordinates as replacements for missing data.

### Coordinate validation

Handle all cases:

- Valid coordinates: display map and marker.
- Missing coordinates: display a localized location-unavailable message.
- Invalid coordinates: do not create a marker.
- Do not crash when a venue has no coordinates.

Check coordinate validity before passing values to the map SDK.

## 5. Step 4 — External map navigation

Add a localized button such as "Open in Maps".

Use an Android `geo:` URI constructed from the actual venue coordinates.

Use an appropriate Android Intent and handle the case where no compatible application is installed.

Do not request location permissions.

Do not request the user's GPS position.

## 6. Step 5 — Lifecycle and reliability

Implement the map SDK lifecycle correctly.

For MapLibre, verify and handle the required callbacks, including:

- onCreate
- onStart
- onResume
- onPause
- onStop
- onSaveInstanceState
- onLowMemory
- onDestroy

Follow the current SDK documentation rather than copying an outdated example.

Handle style and tile loading failures gracefully.

The rest of the venue profile must remain usable when the map cannot load.

Avoid memory leaks and duplicate initialization.

## 7. Step 6 — Localization

Add appropriate strings to all three existing language resources:

- English
- French
- Arabic

Potential strings include:

- Location
- Open in Maps
- Location unavailable
- Map could not be loaded

Translate naturally rather than using automatic literal translations.

Check Arabic RTL alignment.

Do not hardcode user-facing text.

## 8. Step 7 — Build and inspect

Run:

`app:assembleDebug`

Fix compilation errors and resource errors.

Inspect warnings related to the new implementation.

Do not claim manual tests have passed unless you actually performed them on a running app.

## 9. Final report

Provide:

1. SDK and provider selected, including version.
2. Dependency added.
3. Explanation of map-data provider limitations.
4. Files created and modified.
5. Map lifecycle implementation.
6. Coordinate validation behavior.
7. External map navigation behavior.
8. Localization changes.
9. Gradle build result.
10. Manual testing checklist.

Clearly identify any remaining limitations.

## 10. Strict stopping condition

After completing Phase 6A, stop.

Do not implement artist images, venue images, video teasers, event map discovery, GPS tracking, or booking changes.

Wait for the user's review and manual test results before proceeding to Phase 6B.