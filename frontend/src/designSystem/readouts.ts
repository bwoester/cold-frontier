import { onMounted, onUnmounted, shallowRef, watch, type Ref } from 'vue'
import { useRoute } from 'vue-router'
import { buildingRoles } from './examples'

// Read the rendered examples in the story iframe, including responsive utilities.
export function useReadouts(guide: Ref<HTMLElement | null>) {
  const styles = shallowRef<Record<string, CSSStyleDeclaration>>({})
  const motion = matchMedia('(prefers-reduced-motion: reduce)')

  function measure() {
    const root = guide.value!
    const samples: Record<string, CSSStyleDeclaration> = {}
    root.querySelectorAll<HTMLElement>('[data-sample]').forEach((element) => {
      // Keep the last dashboard example when the embedded game switches to fleets.
      const from = element.dataset.from
      const source = from && root.querySelector(`#Interaktion ${from}`)
      if (source) {
        const style = getComputedStyle(source)
        for (const key of [
          'fontFamily',
          'fontSize',
          'fontWeight',
          'fontVariantNumeric',
          'lineHeight',
          'letterSpacing',
          'textTransform',
          'textDecorationLine',
          'textUnderlineOffset',
          'color',
        ] as const) {
          element.style[key] = style[key]
        }
      }
      samples[element.dataset.sample!] = getComputedStyle(element)
    })
    for (const selector of [
      ...Object.keys(buildingRoles),
      '.stars',
      'nav .game-link',
      'nav .game-link svg',
      'dl svg',
      '.game-warning svg',
      '.card-title',
    ]) {
      const element = root.querySelector(selector)
      if (element) samples[selector] = getComputedStyle(element)
    }
    samples.root = getComputedStyle(document.documentElement)
    styles.value = samples
  }

  const route = useRoute()
  watch(() => route.name, measure, { flush: 'post' })
  const overrides = new MutationObserver(measure)
  onMounted(() => {
    measure()
    overrides.observe(document.documentElement, { attributes: true, attributeFilter: ['style'] })
    window.addEventListener('resize', measure)
    motion.addEventListener('change', measure)
  })
  onUnmounted(() => {
    overrides.disconnect()
    window.removeEventListener('resize', measure)
    motion.removeEventListener('change', measure)
  })
  return styles
}

// Let the browser resolve both the OKLCH palette and CSS rgb() to 8-bit sRGB.
const pixel = document.createElement('canvas').getContext('2d', { willReadFrequently: true })!

function channels(color: string) {
  pixel.clearRect(0, 0, 1, 1)
  pixel.fillStyle = color
  pixel.fillRect(0, 0, 1, 1)
  return pixel.getImageData(0, 0, 1, 1).data
}

export function swatchValue(color?: string) {
  if (!color) return ''
  const rgba = channels(color)
  // Keep the original channels for translucent swatches (canvas premultiplies alpha).
  if (rgba[3] !== 255) return color
  return '#' + Array.from(rgba.slice(0, 3), (n) => n.toString(16).padStart(2, '0')).join('')
}

// WCAG relative luminance. Translucent surfaces need a known backdrop.
function luminance(color: string) {
  const rgba = channels(color)
  if (rgba[3] !== 255) return
  const [r, g, b] = Array.from(rgba, (n) => {
    const c = n / 255
    return c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4
  })
  return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

export function contrast(style?: CSSStyleDeclaration) {
  if (!style || style.backgroundImage !== 'none') return
  const a = luminance(style.color)
  const b = luminance(style.backgroundColor)
  if (a === undefined || b === undefined) return
  return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05)
}
