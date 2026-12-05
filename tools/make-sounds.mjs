// Synthesises the game's sounds as 16-bit mono WAV files. Run: node tools/make-sounds.mjs
import { writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const RATE = 22050;
const out = fileURLToPath(new URL('../app/src/main/res/raw/', import.meta.url));

/** notes: [frequency Hz, start s, length s] */
function render(name, notes, volume = 0.6) {
  const seconds = Math.max(...notes.map(([, start, length]) => start + length));
  const samples = new Float64Array(Math.ceil(seconds * RATE));
  for (const [freq, start, length] of notes) {
    const first = Math.floor(start * RATE);
    for (let i = 0; i < length * RATE && first + i < samples.length; i++) {
      const t = i / RATE;
      const envelope = Math.min(1, t / 0.005) * Math.pow(1 - t / length, 2);
      const wave = Math.sin(2 * Math.PI * freq * t) + 0.25 * Math.sin(4 * Math.PI * freq * t);
      samples[first + i] += (wave / 1.25) * envelope * volume;
    }
  }
  const data = Buffer.alloc(samples.length * 2);
  samples.forEach((s, i) => data.writeInt16LE(Math.round(Math.max(-1, Math.min(1, s)) * 32767), i * 2));
  const header = Buffer.alloc(44);
  header.write('RIFF', 0);
  header.writeUInt32LE(36 + data.length, 4);
  header.write('WAVEfmt ', 8);
  header.writeUInt32LE(16, 16);
  header.writeUInt16LE(1, 20);
  header.writeUInt16LE(1, 22);
  header.writeUInt32LE(RATE, 24);
  header.writeUInt32LE(RATE * 2, 28);
  header.writeUInt16LE(2, 32);
  header.writeUInt16LE(16, 34);
  header.write('data', 36);
  header.writeUInt32LE(data.length, 40);
  writeFileSync(out + name + '.wav', Buffer.concat([header, data]));
}

render('place', [[220, 0, 0.09]]);
render('clear', [[523.25, 0, 0.18], [659.25, 0.06, 0.18], [783.99, 0.12, 0.26]], 0.45);
render('combo', [[659.25, 0, 0.12], [987.77, 0.07, 0.12], [1318.5, 0.14, 0.3]], 0.45);
