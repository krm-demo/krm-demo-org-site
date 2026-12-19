// The videos of the cross-section of the stacks in the article golden-frogs: the three devices of
// site/projects/golden-frogs/section-devices.js, one video per device and family of skins (light, dark),
// 480 frames (16 s at 30 fps), N going 2 -> 89 -> 2, so the last frame runs into the first.
//
//   npm i playwright   (or any Playwright with Chromium), ffmpeg on the PATH
//   node scripts/golden_section_videos.js [/tmp/frames]
//
// writes site/projects/golden-frogs/section-<portal|drafting|carriage>-<light|dark>.mp4
const { chromium } = require('playwright');
const { execFileSync } = require('child_process');
const fs = require('fs'), path = require('path');

const ROOT = path.resolve(__dirname, '..'), DIR = path.join(ROOT, 'site/projects/golden-frogs');
const TMP = process.argv[2] || '/tmp/golden-section-frames', FRAMES = 480;

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage();
  await page.setContent('<canvas width="900" height="960"></canvas>');
  await page.addScriptTag({ path: path.join(DIR, 'section-devices.js') });
  for (const skin of ['light', 'dark']) {
    for (let d = 0; d < 3; d++) {
      const name = await page.evaluate(d => window.SectionDevices.NAMES[d], d);
      fs.rmSync(TMP, { recursive: true, force: true }); fs.mkdirSync(TMP, { recursive: true });
      for (let i = 0; i < FRAMES; i++) {
        const url = await page.evaluate(([skin, d, t]) => {
          const D = window.SectionDevices, c = document.querySelector('canvas'), g = c.getContext('2d');
          D.skin(skin); g.fillStyle = skin === 'dark' ? '#14181f' : '#ffffff'; g.fillRect(0, 0, D.W, D.H);
          D.draw[d](g, D.at(t));
          return c.toDataURL('image/png');
        }, [skin, d, i / FRAMES]);
        fs.writeFileSync(path.join(TMP, `f${String(i).padStart(4, '0')}.png`), Buffer.from(url.split(',')[1], 'base64'));
      }
      const out = path.join(DIR, `section-${name}-${skin}.mp4`);
      execFileSync('ffmpeg', ['-loglevel', 'error', '-y', '-framerate', '30', '-i', path.join(TMP, 'f%04d.png'),
        '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '24', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', out]);
      console.log(out);
    }
  }
  await browser.close();
})();
