---
status: under-discussion
type: game-design
---
# Frontend Design Vision

**Project goal — stated by the project owner on 2026-11-30.** This document describes the intended player experience and visual identity, not the current implementation or an agreed frontend architecture.

## Heritage: IceWars

Stay true to the original IceWars theme from a layout perspective. Preserve its recognisable browser strategy game heritage while modernising navigation, presentation and interaction. The [navigation review](https://github.com/bwoester/cold-frontier/pull/293) settled on the Cold Frontier layout with alternating groups. Colony links start on the left, military links on the right, and communication links on the left again. Icons follow the same edge as their labels. The grouping carries the IceWars reference into the integrated sidebar and the collapsible phone menu.

## Atmosphere: Cold, deep space

Cold Frontier should feel like deep space: cold, vast and distant. Deep blues and whites evoke ice and snow. A starfield with very subtle twinkling contributes to the atmosphere. The goal is a recognisable visual identity rather than a generic dark dashboard.

## Futuristic interface

Holographic cards (HoloCards) and the starfield are intentional parts of the visual direction. Futuristic details should convey advanced technology without overwhelming the information being presented. The precise balance of transparency, highlights, motion and other effects remains open.

## Modern usability

The interface must also be genuinely user-friendly, modern, easy to navigate and efficient to use. The visual identity should support, not compete with, the player's ability to understand information and perform actions.

## Proposed design principles

These are working interpretations for exploration, not additional accepted requirements:

- Use a restrained industrial science-fiction interface as the primary direction, with subtle immersive holographic accents.
- Make the overall interface atmospheric while keeping everyday controls and information calm, legible and predictable.
- Preserve blue and white as the defining atmospheric palette, while allowing distinct semantic colours for important states.
- Use motion purposefully; keep the starfield twinkle subtle and explore reduced-motion support.
- Prefer consistent navigation and reusable visual patterns over page-specific styling.
- Evaluate information density, accessibility, responsiveness and repeated management tasks alongside visual appeal.
- Let the humorous advisors complement the visual identity; see [Narrative Tone](../personas/overall-tone.md).

## Current prototype

Open **Kolonie → Frosthafen** in the [component catalogue](https://bwoester.github.io/cold-frontier/storybook/). The overview places the colony name and stocks on one continuous display, followed by any supply warning, the projected panorama, construction and fleets. Fine dividers and aligned figures keep related readings together. Open **Flotten verwalten** for the compact resource grid and fleet table. All figures are illustrative.

The first shared styles use a system font, tabular figures and a common spacing scale. A HoloCard sets the local light for labels, icons, readings, dividers and meters. Positive hourly rates follow that light. Zero uses muted text. Deficits and supply warnings remain amber.

Compare **Normalbetrieb**, **Wasserknappheit** and both **Angriffsalarm** stories. A siren and the colony name identify an attack above the stocks. All four displays turn red. The pulsing example varies only the glow around the edges. Reduced motion keeps the light steady and stops the starfield twinkle. The [examples](../../frontend/README.md#design-system-inventory) define no attack or notification mechanics.

Compare **Frosthafen** under **Kolonie → HoloCard** and **Kolonie → ResourcePanel**, and **Iron Mine** under **Encyclopedia → Buildings**, with their **Neutral** stories. Check legibility and information density on phones and desktops. The static encyclopedia uses the same card on a plain page. See [the presentation review](https://github.com/bwoester/cold-frontier/issues/191) and [browser checks](../automated-verification.md#project-site-checks).

## Open questions

- How prominent should holographic cards, transparency and animation be across different screens?
- What information density and navigation patterns work best on desktop and smaller screens?
- How should the public-facing area and the in-game interface share a visual identity?
- How should we validate usability and consistency across new screens?

No frontend framework, CSS framework, component library, colour values, layout dimensions or implementation approach is decided here.
