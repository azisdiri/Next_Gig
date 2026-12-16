# Phase 6A — Maps and Venue Locations

## 1. Objective

Integrate interactive maps into Next Gig so users can see where concerts take place in Tunisia.

This phase focuses exclusively on venue locations and maps. Artist photography, venue photography, and video teasers belong to Phase 6B.

## 2. Existing project context

- Android Studio project: Next Gig.
- Language: Java.
- UI: Android Views with XML layouts.
- Existing models: `Artist`, `Venue`, `Event`.
- Data source: `EventRepository`.
- Venue coordinates are already stored as optional `latitude` and `longitude` fields.
- Venue profiles are implemented in `VenueProfileActivity`.
- Languages: English, French, Arabic.
- RTL support is already implemented.

## 3. Technology

Investigate MapLibre Native Android as the preferred map-rendering library.

Requirements:
- Compatible with Java and Android Views/XML.
- Open-source library.
- No mandatory paid subscription.
- No hardcoded secret API keys.
- A map style/tile provider with documented usage conditions.
- Proper map attribution.
- Avoid deprecated or archived libraries.

The map-rendering SDK and the map-data provider must be evaluated separately.

Before implementation, verify:
- Current stable SDK version.
- Gradle dependency and repository requirements.
- Map style URL and provider availability.
- API-key requirements.
- Usage limits and attribution requirements.
- Whether the selected provider permits this type of application use.

Do not assume that OpenStreetMap's public tile servers are an unrestricted production tile service.

## 4. Features

### 4.1 Map on venue profile

Add an interactive map section to `VenueProfileActivity`.

The map should:
- Display the venue's geographical location.
- Center the camera on the venue coordinates.
- Display a marker at the venue.
- Support zooming, panning, and basic map gestures.
- Include visible map attribution.
- Have a reasonable fixed height within the profile layout.

### 4.2 Coordinates handling

Use the existing `Venue` latitude and longitude fields.

Rules:
- Valid coordinates: display the map and marker.
- Missing coordinates: display a localized unavailable-location message.
- Invalid coordinates: do not crash or attempt to display a marker.
- Never invent coordinates for a venue.

### 4.3 External navigation

Add an action allowing users to open the venue's location in an external map application.

Use an Android geographical URI (`geo:`) with the venue's actual coordinates.

If no compatible application is available, provide a graceful fallback.

Do not request device location permission in this phase.

### 4.4 Map lifecycle

Handle the map component's Android lifecycle correctly.

Ensure that:
- Map initialization happens before the map view is created.
- Lifecycle callbacks are forwarded correctly.
- Activity recreation does not break the map.
- The map does not leak resources after leaving the profile.

### 4.5 Offline and network behavior

The app must not crash when:
- Internet connectivity is unavailable.
- Map tiles or styles fail to load.
- The map provider is temporarily unavailable.

Display a localized fallback message and retain the rest of the venue profile.

Offline map downloads are not required in this phase.

## 5. Localization

Add all new strings to:
- `values/strings.xml`
- `values-fr/strings.xml`
- `values-ar/strings.xml`

Check Arabic RTL layout and the alignment of map-related controls.

Do not hardcode user-facing text in Java or XML.

## 6. Out of scope

Do not implement:
- Artist or venue photographs.
- Video teasers.
- User GPS tracking.
- Location permissions.
- Turn-by-turn navigation.
- Route calculation.
- Offline map downloads.
- Backend services.
- Booking or payment changes.
- A complete map-based event discovery screen.

These features can be considered separately.

## 7. Acceptance criteria

- [ ] Venue profiles display a map when valid coordinates exist.
- [ ] Correct markers appear at the stored venue coordinates.
- [ ] Users can zoom and pan.
- [ ] Users can open the location in an external map application.
- [ ] Missing or invalid coordinates are handled gracefully.
- [ ] Map loading failures do not break the profile screen.
- [ ] Map attribution is visible.
- [ ] No paid API subscription is required for the selected setup.
- [ ] English, French, and Arabic strings are present.
- [ ] RTL behavior is correct.
- [ ] Existing event, favorite, and profile functionality remains intact.
- [ ] Gradle debug build succeeds.

## 8. Implementation approach

1. Inspect the existing project and verify the current architecture.
2. Research and validate the map SDK and provider.
3. Present the proposed dependency and provider before modifying files.
4. Implement the map in the venue profile.
5. Add external map navigation.
6. Add localization and fallback handling.
7. Build the project.
8. Report modified files, dependencies, provider limitations, and manual tests.

Do not begin Phase 6B until Phase 6A has been reviewed and manually tested.