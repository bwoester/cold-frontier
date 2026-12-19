---
status: under-discussion
type: game-design
---
# Frontend Design Vision

**Project goal — stated by the project owner on 2026-11-30.** This document describes the intended player experience and visual identity, not the current implementation or an agreed frontend architecture.

## Heritage: IceWars

Stay true to the original IceWars theme from a layout perspective. Preserve its recognisable browser strategy game heritage while modernising navigation, presentation and interaction. The specific historical layout elements to retain should be identified through reference material and design exploration rather than assumed from the current prototype.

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

## Current prototype versus target

The Vue prototype contains early explorations of the starfield, HoloCards, navigation variants and shared layouts. These are useful references, not an accepted design system. Whether they meet the vision, and which parts to retain, must be evaluated separately through rendered examples and usability review. No existing component is automatically approved or rejected by this document.

Use the [published component catalogue](https://bwoester.github.io/cold-frontier/storybook/) to inspect individual states. For example, compare **Frosthafen**, **Ohne Eckakzente** and **Ohne Titel** under **Kolonie → HoloCard**. Compare each variant with Frosthafen to assess the corner accents and heading independently. These examples leave the choice of game client and visual design open.

## Proposed next steps

Compare representative screens with identical mock colony data, including normal operations and shortages. Explore the original IceWars layout references, navigation, resource displays and holographic treatments. Use the results to agree on a visual direction before extracting reusable components, design tokens and reference pages. See [current browser checks](../automated-verification.md#project-site-checks) for the distinction between tested behavior and visual review.

## Open questions

- Which specific IceWars layout and navigation patterns should be retained or modernised?
- How prominent should holographic cards, transparency and animation be across different screens?
- What information density and navigation patterns work best on desktop and smaller screens?
- How should the public-facing area and the in-game interface share a visual identity?
- How should we validate usability and consistency across new screens?

No frontend framework, CSS framework, component library, colour values, layout dimensions or implementation approach is decided here.
