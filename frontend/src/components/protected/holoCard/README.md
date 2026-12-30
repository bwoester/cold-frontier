# HoloCard

Use [HoloCard.vue](HoloCard.vue) for a holographic panel with an optional
title and body content in the default slot. See [Frosthafen](HoloCard.stories.ts)
for controls and a comparison with a neutral background.

```vue
<HoloCard title="Bauaufträge" accent="top">
  <p>Wohnkomplex · In Warteschlange</p>
</HoloCard>
```

Pass `title` for a centred caption with `cf-label` tracking and the compact
type size. The frame and the space below the title both use `--cf-pad`.
Place adjacent cards in a group with `gap-inset` to separate their glows.
Omit `title` for a compact `--cf-gap` frame without a heading or brackets,
as in the encyclopedia where the content already supplies its own padding.

The `accent` prop selects the highlighted corners. It accepts `all` (default),
`none`, `top`, `bottom`, `left` and `right`.
Use the [shared presentation](../../../../README.md#shared-presentation)
for typography, spacing, surface color and glow. The parent supplies the
background. Avoid an opaque wrapper around the card.

## Local lighting

Set `--cf-holo-light` and `--cf-holo-strength` once on a common ancestor.
The parent decides when to change the light. Each card resolves the inputs
(defaults `--cf-ice` and 45%) to local design roles for its entire subtree.
An unframed sibling keeps the document palette.

- Inherit text or use `text-foreground`, `text-muted`, `cf-label` and
  `text-accent`. SVG icons use `currentColor`. Avoid literal hues and
  `text-ice` for neutral information.
- Use `border-line`, `cf-inset`, `game-meter` and `game-action`. Their
  surfaces, outlines and controls resolve the same roles through any
  number of nested components. No slot selectors or state props are needed.
- Keep semantic roles separate. Positive rates, deficits, selection and
  keyboard focus keep their colours. Mapping `--cf-accent` locally leaves
  the base `--cf-ice` and the roles based on it intact.

In [Design System → HoloCard Playground](http://localhost:6006/?path=/story/design-system--holo-card-playground)
compare two siblings with a reference outside their parent. Select **Attack**
and set strength to **100%** for peak red. Strength controls the glow.
At zero the outline and highlights remain. **Auto** uses the card's actual
padding with or without a title. The other choices use the shared spacing
steps. Scanline visibility, pulse and period are local story experiments.
Reduced motion keeps the light steady. **Zurücksetzen** restores the story
defaults.

## Composition

For a group of related measurements, wrap the whole group once. The existing
[ResourcePanel](../ResourcePanel.vue) owns its quiet insets and status colours.

```vue
<HoloCard>
  <ResourcePanel :resources="resources" />
</HoloCard>
```

Use `flush` for an edge-to-edge image. The inner wrapper clips its corners
without cutting off the halo. A positioned `cf-illustration` layer paints
the inherited scanlines and tint over the image. Keep the caption on a
separate layer and place any interactive controls clear of the clipped edge.

```vue
<HoloCard flush>
  <ColonyPanorama :colony="colony" />
</HoloCard>
```

See [composing displays](../../../../README.md#composing-displays) for the
panorama and resource comparisons and the titleless encyclopedia example.
