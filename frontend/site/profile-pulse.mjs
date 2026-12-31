// Manual Chromium experiment. Keep timings out of CI. See site/README.md.
import assert from 'node:assert/strict'
import { chromium } from '@playwright/test'

const [base, baseline] = process.argv.slice(2)
const trace = process.env.TRACE === '1'
const browser = await chromium.launch({
  executablePath: process.env.CHROMIUM,
  args: ['--disable-gpu'],
})
const viewport = { width: 390, height: 844 }
const page = await browser.newPage({ viewport, reducedMotion: 'no-preference' })
const cdp = await page.context().newCDPSession(page)
const duration = 15000

async function metrics() {
  const { metrics } = await cdp.send('Performance.getMetrics')
  return Object.fromEntries(metrics.map(({ name, value }) => [name, value]))
}

// Count trace events separately so tracing doesn't inflate the timing samples.
async function startTrace() {
  const counts = {}
  function collect({ value }) {
    for (const { name } of value) counts[name] = (counts[name] ?? 0) + 1
  }
  cdp.on('Tracing.dataCollected', collect)
  await cdp.send('Tracing.start', {
    categories: 'devtools.timeline,disabled-by-default-devtools.timeline.frame',
  })
  return async () => {
    const complete = new Promise((resolve) => cdp.once('Tracing.tracingComplete', resolve))
    await cdp.send('Tracing.end')
    await complete
    cdp.off('Tracing.dataCollected', collect)
    return Object.fromEntries(
      ['Paint', 'Layerize', 'Commit', 'DrawFrame'].map((key) => [key, counts[key] ?? 0]),
    )
  }
}

async function sample(mode, scrolling, sheet) {
  await sheet.evaluate((tag, mode) => {
    tag.sheet.disabled = mode !== 'before'
    for (const group of document.querySelectorAll('.emergency-light')) {
      group.classList.toggle('frosthafen-pulse', mode === 'before')
      group.classList.toggle('holo-pulse', mode === 'after')
    }
    window.scrollTo(0, 0)
  }, mode)
  await page.waitForTimeout(1000)
  // Never poll computed styles during the measurement.
  const animations = await page
    .locator('.emergency-light')
    .evaluateAll((groups) =>
      groups.flatMap((el) =>
        el.getAnimations({ subtree: true }).map((a) => a.effect.pseudoElement),
      ),
    )
  assert.deepEqual(
    animations,
    { steady: [], before: [null, null], after: Array(5).fill('::before') }[mode],
  )
  const stop = trace && (await startTrace())
  const start = await metrics()
  const frames = await page.evaluate(
    ({ scrolling, duration }) => {
      if (!scrolling) return new Promise((resolve) => setTimeout(resolve, duration))
      const distance = document.documentElement.scrollHeight - innerHeight
      const frames = []
      return new Promise((resolve) => {
        const start = performance.now()
        function step(t) {
          frames.push(t)
          scrollTo(0, (distance * (1 - Math.cos(((t - start) * Math.PI) / 1250))) / 2)
          if (t - start < duration) requestAnimationFrame(step)
          else resolve(frames)
        }
        requestAnimationFrame(step)
      })
    },
    { scrolling, duration },
  )
  const end = await metrics()
  const delta = (k) => end[k] - start[k]
  const gaps = frames
    ?.slice(1)
    .map((t, i) => t - frames[i])
    .sort((a, b) => a - b)
  return trace
    ? stop()
    : {
        ms: Math.round(1000 * delta('Timestamp')),
        taskMs: Math.round(1000 * delta('TaskDuration')),
        styleMs: Math.round(1000 * delta('RecalcStyleDuration')),
        styles: delta('RecalcStyleCount'),
        layouts: delta('LayoutCount'),
        raf: frames?.length,
        p95GapMs: gaps && Number(gaps[Math.floor(gaps.length * 0.95)].toFixed(1)),
      }
}

try {
  await cdp.send('Performance.enable')
  await page.goto(
    new URL('iframe.html?viewMode=story&id=kolonie-frosthafen--lager-puls', base).href,
  )
  await page.locator('.holo-pulse').first().waitFor()
  assert.equal(await page.locator('dl[aria-label="Ressourcen"] progress').count(), 12)
  await page.locator('.stars').waitFor()
  const sheet = await page.addStyleTag(
    baseline ? { path: baseline } : { content: '/* no historical baseline */' },
  )
  console.log({ chromium: browser.version(), viewport, duration, trace })
  // Rotate order across runs to distribute warm-up and load effects.
  const modes = baseline ? ['steady', 'before', 'after'] : ['steady', 'after']
  for (let run = 1; run <= (trace ? 1 : 3); run++) {
    for (const scrolling of process.env.SCROLL_ONLY === '1' ? [true] : [false, true]) {
      for (const mode of modes) {
        console.log(
          JSON.stringify({ run, scrolling, mode, ...(await sample(mode, scrolling, sheet)) }),
        )
      }
    }
    modes.push(modes.shift())
  }
} finally {
  await browser.close()
}
