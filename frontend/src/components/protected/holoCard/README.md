# HoloCard

Use [HoloCard.vue](HoloCard.vue) for a holographic panel with an optional
title and body content in the default slot. See [Frosthafen](HoloCard.stories.ts)
for controls and a comparison with a neutral background.

```vue
<HoloCard title="Bauaufträge" accent="top">
  <p>Wohnkomplex · In Warteschlange</p>
</HoloCard>
```

Omit `title` for a body without a heading or brackets. The `accent` prop
selects the highlighted corners. It accepts `all` (default), `none`, `top`,
`bottom`, `left` and `right`. Use the [shared presentation](../../../../README.md#shared-presentation)
for typography, spacing, surface color and glow. The parent supplies the
background. Avoid an opaque wrapper around the card.
