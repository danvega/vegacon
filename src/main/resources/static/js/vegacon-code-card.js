// <vegacon-code-card> — animated code card for the VegaCon hero.
// Attributes: speed (number, default 1), loop (default on; loop="false" to play once), show-run (default on; show-run="false" hides jshell lines).
// Data attributes (VegaCon fills these from the database): city, from, to (yyyy-mm-dd), cfp (OPEN, CLOSED, or NOT_OPEN).
// Events: "cfp-open" (detail: {open: boolean}) fires when the jshell output shows/hides — use it to glow the CFP badge.
// It only reports open: true when cfp is OPEN, so a closed CFP never glows.
// Respects prefers-reduced-motion (renders the final state, no animation).
(() => {
  const C = { c: '#64748b', k: '#7dd3fc', t: '#ffffff', d: '#e2e8f0', s: '#fde68a', g: '#86efac', r: '#fca5a5' };
  // The code to type, built from the element's data so it always matches the page.
  const source = (city, from, to, cfp) => {
    const state = cfp === 'OPEN' ? 'g' : 'r';
    return [
    [['// vegacon.dev', 'c']],
    [['public', 'k'], [' ', 'd'], ['record', 'k'], [' ', 'd'], ['VegaCon', 't'], ['(', 'd']],
    [['  String ', 'd'], ['city', 'd', 0], [',', 'd']],
    [['  LocalDate ', 'd'], ['from', 'd', 1], [',', 'd']],
    [['  LocalDate ', 'd'], ['to', 'd', 2], [',', 'd']],
    [['  Cfp ', 'd'], ['cfp', 'd', 3]],
    [[') {}', 'd']],
    [],
    [['var', 'k'], [' event = ', 'd'], ['new', 'k'], [' VegaCon(', 'd']],
    [['  ', 'd'], ['"' + city + '"', 's', 0], [',', 'd']],
    [['  ', 'd'], [from, 's', 1], [', ', 'd'], [to, 's', 2], [',', 'd']],
    [['  ', 'd'], ['Cfp.' + cfp, state, 3]],
    [[');', 'd']],
    [],
    [['jshell> ', 'c'], ['event.cfp()', 'd']],
    [['$1 ==> ', 'c'], [cfp, state]],
    ];
  };
  const PAIR_MS = 650, HL = 'rgba(125,211,252,.22)';

  class VegaconCodeCard extends HTMLElement {
    static get observedAttributes() { return ['speed', 'loop', 'show-run', 'city', 'from', 'to', 'cfp']; }
    connectedCallback() {
      this.root = this.attachShadow ? (this.shadowRoot || this.attachShadow({ mode: 'open' })) : this;
      this.root.innerHTML = `
        <style>
          :host{display:block}
          .card{position:relative;background:#0f172a;border-radius:12px;padding:34px 30px 30px;box-sizing:border-box;box-shadow:0 1px 2px rgba(15,23,42,.12),0 12px 28px -6px rgba(15,23,42,.28)}
          .code{font-family:'JetBrains Mono',ui-monospace,monospace;font-size:14.5px;line-height:1.8;overflow:hidden}
          .ln{display:flex;min-height:1.8em;align-items:center}
          .tk{white-space:pre;border-radius:3px;transition:background .25s ease}
          .caret{display:inline-block;width:8px;height:1.15em;background:#7dd3fc}
          button{position:absolute;top:12px;right:12px;width:28px;height:28px;border:0;border-radius:6px;background:transparent;color:#64748b;font-size:15px;cursor:pointer}
          button:hover{background:#1e293b;color:#e2e8f0}
        </style>
        <div class="card"><button title="Replay" aria-label="Replay animation">↻</button><div class="code" aria-label="Java code sample"></div></div>`;
      this.codeEl = this.root.querySelector('.code');
      this.root.querySelector('button').onclick = () => this.replay();
      this.caret = document.createElement('span'); this.caret.className = 'caret';
      this.build();
      this.reduced = matchMedia('(prefers-reduced-motion: reduce)').matches;
      this.t0 = performance.now();
      this.render(this.reduced ? this.sch.holdEnd : 0);
      if (!this.reduced) this.raf = requestAnimationFrame(this.tick);
    }
    disconnectedCallback() { cancelAnimationFrame(this.raf); }
    attributeChangedCallback() { if (this.codeEl) { this.build(); this.replay(); } }
    replay() { this.t0 = performance.now(); if (this.reduced) this.render(this.sch.holdEnd); }

    get speed() { return parseFloat(this.getAttribute('speed')) || 1; }
    get loop() { return this.getAttribute('loop') !== 'false'; }
    get showRun() { return this.getAttribute('show-run') !== 'false'; }
    get cfp() { return (this.getAttribute('cfp') || 'OPEN').toUpperCase(); }

    build() {
      const cd = 32 / this.speed, nl = 140 / this.speed, showRun = this.showRun;
      let t = 500, pairsStart = 0, outShown = 0;
      this.codeEl.textContent = '';
      const SRC = source(this.getAttribute('city') || 'Cleveland, OH', this.getAttribute('from') || '2027-06-08',
        this.getAttribute('to') || '2027-06-10', this.cfp);
      this.lines = SRC.map((line, li) => {
        if (li === 13) { pairsStart = t + 400; t = pairsStart + PAIR_MS * 4 + 300; }
        const el = document.createElement('div'); el.className = 'ln';
        if (li >= 13 && !showRun) el.style.display = 'none';
        let indent = true;
        const toks = line.map(([text, k, pair]) => {
          const times = [];
          for (const ch of text) {
            if (li === 15) { times.push(t); continue; }
            if (!(indent && ch === ' ')) { indent = false; t += cd; }
            times.push(t);
          }
          const span = document.createElement('span'); span.className = 'tk';
          span.style.color = C[k]; if (k === 't') span.style.fontWeight = 700;
          el.appendChild(span);
          return { text, pair, times, span, n: -1 };
        });
        if (li === 14) t += 500;
        if (li === 15) outShown = t;
        t += line.length ? nl : nl / 2;
        this.codeEl.appendChild(el);
        return { el, toks, start: toks.length ? toks[0].times[0] : Infinity };
      });
      this.codeEl.style.minHeight = showRun ? '28.8em' : '23.4em';
      const typeEnd = this.lines[12].toks.at(-1).times.at(-1);
      const holdEnd = (showRun ? outShown : pairsStart + PAIR_MS * 4) + 3200;
      this.allTimes = this.lines.flatMap(l => l.toks.flatMap(k => k.times));
      this.sch = { pairsStart, outShown, typeEnd, holdEnd, total: holdEnd + 700, showRun, run14: this.lines[14].start };
    }

    tick = (now) => {
      let t = now - this.t0;
      if (t > this.sch.total) { if (this.loop) { this.t0 = now; t = 0; } else t = this.sch.holdEnd; }
      this.render(t);
      this.raf = requestAnimationFrame(this.tick);
    };

    render(t) {
      const s = this.sch;
      const pi = t >= s.pairsStart && t < s.pairsStart + PAIR_MS * 4 ? Math.floor((t - s.pairsStart) / PAIR_MS) : -1;
      let caretLine = -1;
      this.lines.forEach((l, li) => {
        l.toks.forEach(k => {
          const n = k.times.filter(x => x <= t).length;
          if (n !== k.n) { k.span.textContent = k.text.slice(0, n); k.n = n; }
          k.span.style.background = k.pair !== undefined && k.pair === pi ? HL : 'transparent';
        });
        const start = li === 0 ? 0 : l.start;
        if (t >= start - 1 && li !== 7 && li !== 13 && li !== 15) caretLine = li;
      });
      if (t >= s.typeEnd + 120 && t < s.run14 - 200) caretLine = 12;
      if (s.showRun && t >= s.outShown) caretLine = -1;
      if (caretLine >= 0) this.lines[caretLine].el.appendChild(this.caret); else this.caret.remove();
      const typing = this.allTimes.some(x => x > t - 90 && x <= t);
      this.caret.style.opacity = typing || Math.floor(t / 530) % 2 === 0 ? 1 : 0;
      this.codeEl.style.opacity = t > s.holdEnd ? Math.max(0, 1 - (t - s.holdEnd) / 500) : 1;
      const open = this.cfp === 'OPEN' && (s.showRun ? t >= s.outShown && t < s.holdEnd : pi === 3);
      if (open !== this.open) { this.open = open; this.dispatchEvent(new CustomEvent('cfp-open', { detail: { open }, bubbles: true })); }
    }
  }
  if (!customElements.get('vegacon-code-card')) customElements.define('vegacon-code-card', VegaconCodeCard);
})();
