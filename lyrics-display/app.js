const DELAY_MS = 2000;
const lineEl = document.getElementById('line');
const numEl = document.getElementById('num');
const progressEl = document.getElementById('progress');
const playBtn = document.getElementById('play');
let lines = [];
let index = 0;
let timer = null;

function render() {
  lineEl.textContent = lines[index] ?? '';
  if (lines.length === 0) { numEl.textContent = ''; progressEl.textContent = ''; return; }
  numEl.textContent = `#${index + 1}`;
  progressEl.textContent = `Line ${index + 1} of ${lines.length}`;
}

function next() {
  if (index < lines.length - 1) { index++; render(); return true; }
  return false;
}

function prev() {
  if (index > 0) { index--; render(); }
}

function stop() {
  clearInterval(timer);
  timer = null;
  playBtn.textContent = 'Play';
}

function togglePlay() {
  if (timer) return stop();
  if (index >= lines.length - 1) { index = 0; render(); } // restart from the top
  playBtn.textContent = 'Pause';
  timer = setInterval(() => { if (!next()) stop(); }, DELAY_MS);
}

document.getElementById('next').addEventListener('click', () => { stop(); next(); });
document.getElementById('prev').addEventListener('click', () => { stop(); prev(); });
playBtn.addEventListener('click', togglePlay);

fetch('lyrics.txt')
  .then(r => r.text())
  .then(text => {
    lines = text.split('\n').map(l => l.trim()).filter(Boolean);
    render();
  })
  .catch(() => { lineEl.textContent = 'Could not load lyrics.txt (serve via http, not file://).'; });
