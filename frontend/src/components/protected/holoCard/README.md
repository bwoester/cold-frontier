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

The card derives its fine outline, curved highlights, inner and outer glow,
scanlines and title from one light colour. Direct slot children using
`border-line`, `game-meter` or `game-action` pick up the same light. Keep
figures, semantic statuses and the focus outline in their shared roles.

The default uses `--cf-ice` at 45% light strength. When a group needs a
different light, set `--cf-holo-light` to a shared colour and
`--cf-holo-strength` to a percentage on the common parent. Leave the reason
for the change with the parent. The card supplies the geometry and falloff.

In [Design System → HoloCard Playground](http://localhost:6006/?path=/story/design-system--holo-card-playground)
compare two siblings with a reference outside their parent. Select **Attack**
and set strength to **100%** for peak red. Strength controls the glow.
At zero the outline and highlights remain. **Auto** uses the card's actual
padding with or without a title. The other choices use the shared spacing
steps. Scanline visibility, pulse and period are local story experiments.
Reduced motion keeps the light steady. **Zurücksetzen** restores the story
defaults.

For a group of related measurements, wrap the whole group once. The existing
[ResourcePanel](../ResourcePanel.vue) owns its quiet insets and status colours.

```vue
<HoloCard>
  <ResourcePanel :resources="resources" />
</HoloCard>
```

See [composing displays](../../../../README.md#composing-displays) for the
panorama and resource comparisons and the titleless encyclopedia example.
