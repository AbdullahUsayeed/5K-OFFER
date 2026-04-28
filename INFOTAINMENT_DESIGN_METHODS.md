# Infotainment Design Methods (Large LHD Display)

## Professional Principles Used in Automotive HMI

1. Keep visual hierarchy map-first and task-first.
Primary driving context (map + guidance) should own most pixels. Secondary tasks (media, apps, vehicle details) should stay compact and glanceable.

2. Place high-frequency controls in driver reach zone.
For left-hand-drive cars, driver interaction is easier toward the left side and lower-middle zones of the center display. Put search, media quick actions, and app drawer trigger there.

3. Reduce cognitive load with stable layout anchors.
Key controls should not move between states. Drivers build muscle memory quickly when map controls and primary cards keep fixed positions.

4. Use restrained color and contrast.
Avoid neon gradients and saturated color blocks across the whole UI. Keep a calm dark base, one primary accent, and one support accent.

5. Prioritize glanceability.
Use short labels, larger numerals for speed/ETA, and chips/cards with strong shape contrast so information is readable in under 500 ms.

6. Motion should explain state, not decorate.
Animations should indicate transitions and focus changes, with short durations and no constant attention-grabbing effects.

7. Build with progressive disclosure.
Show essentials first. Keep deep actions in swipe-up drawer or expanded panels so the main screen remains clean while driving.

8. Ensure touch target safety.
Use larger hit targets (at least ~48dp), spacing between tap zones, and avoid placing dangerous actions close together.

9. Keep failure behavior graceful.
If Spotify or external apps cannot launch in lock mode, preserve a clear in-app fallback message and keep map flow uninterrupted.

10. Validate with real-world context.
Test in daylight/night, vibration, steering posture, and while scanning between road and display.

## Practical Tricks Professionals Use

1. Edge anchoring: put persistent actions near edges, not center clutter.
2. Visual rhythm: consistent paddings and card radii across screens.
3. One "hero region": one large dominant surface (map) plus small supporting cards.
4. Touch funnels: avoid tiny icon-only taps; pair icon with text chip.
5. Contrast ladder: primary text > secondary text > muted metadata.
6. Progressive paneling: mini card -> expanded drawer -> full app.
7. State labeling: always show mode labels like "Full Map" or current provider.
8. Reach-aware placement: put frequent taps near driver side in LHD.
9. Glare control: dark surfaces with limited bright highlights.
10. Recovery path: one-tap close/return for overlays and drawers.

## Recommended Tesla-Like Layout for Your Big Display (LHD)

- Left rail (about 32% width): driver-side quick interactions
- Right hero map (about 68% width): primary navigation and context
- Hidden bottom nav in fullscreen map mode
- Two-finger swipe-up app drawer from bottom

Desktop wide layout model:

- Left column top: destination quick launch
- Left column middle: media panel
- Left column bottom: vehicle stats
- Right panel full-height: live map + provider switch + Spotify mini overlay

Fullscreen navigation mode:

- Full map surface
- Exit button at top-left (driver-friendly)
- Map provider switch remains visible
- Spotify mini overlay pinned near lower-left of map

## What Was Updated in This Project

1. Dual map provider support with in-map switch button (OSM default, Google optional).
2. Wide-screen layout adjusted to LHD ergonomics (controls left, map dominant right).
3. Fullscreen map mode now hides bottom navigation.
4. Two-finger swipe-up app drawer added.
5. Spotify mini overlay appears inside map region.
6. Color palette softened for lower visual fatigue.

## Next Visual Polish Pass (Recommended)

1. Add a thin top status rail (time/network/drive mode) to improve premium structure.
2. Normalize card elevations/borders across all screens.
3. Replace heavy gradients with subtle textured backgrounds on only one focal surface.
4. Add day/night adaptive contrast profile.
5. Tune typography scale for big displays (larger numerals, tighter metadata).
