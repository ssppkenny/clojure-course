// One round of a key drill: each card shows a text with a cursor, and a goal. The learner presses the
// editing keys (see paredit.js) in a read-only editor; the card is done when the text is the goal.
// A card is a miss when the keys have been used up without reaching the goal, or when the keys were shown.
(() => {
  const P = Paredit;
  const highlightAll = (root) => root.querySelectorAll('pre > code.language-clojure').forEach((code) => {
    code.parentElement.classList.add('cm-s-default');
    CodeMirror.runMode(code.textContent, 'clojure', code);
  });
  highlightAll(document);

  const queue = [...document.querySelectorAll('section.card')];
  const total = queue.length;
  const missedOnce = new Set();
  const position = document.querySelector('.position');
  let at = 0;

  const vimBox = document.getElementById('vimkeys');
  vimBox.checked = localStorage.getItem('courseVimKeys') !== 'no'; // on unless switched off
  vimBox.onchange = () => localStorage.setItem('courseVimKeys', vimBox.checked ? 'yes' : 'no');
  const vimMode = () => vimBox.checked;
  document.querySelector('.ideavimrc').textContent = P.ideavimrc();

  const send = (sec, result) => fetch(`/api/gym/result/${sec.dataset.card}`, { method: 'POST', body: result });

  function show() {
    const sec = queue[at];
    if (!sec) {
      position.hidden = true;
      const done = document.querySelector('.done');
      done.hidden = false;
      done.querySelector('.score').textContent = `${total - missedOnce.size} of ${total} right without a miss.`;
      const esc = (t) => t.replace(/&/g, '&amp;').replace(/</g, '&lt;');
      const rows = Object.values(P.COMMANDS).map((c) => `<tr><td>${c.label}</td><td>${esc(c.keys)}</td><td>${c.vim ? esc(c.vim) : ''}</td></tr>`);
      done.querySelector('.cheatsheet').innerHTML = `<table><tr><th>Command</th><th>Cursive</th><th>Vim</th></tr>${rows.join('')}</table>`;
      return;
    }
    position.textContent = `Card ${at + 1} of ${queue.length}`;
    sec.hidden = false;
    start(sec);
  }

  function start(sec) {
    const $ = (cls) => sec.querySelector('.' + cls);
    const before = P.fromMarked(sec.dataset.before);
    const goal = P.fromMarked(sec.dataset.after);
    const steps = sec.dataset.commands.split(',');
    // a card that was missed earlier in the round comes back once: that second go records nothing
    const retry = missedOnce.has(sec);
    let missed = false, passed = false, presses = 0;

    if (!sec.editor) {
      sec.editor = CodeMirror($('stage'), {
        mode: 'clojure', readOnly: true, matchBrackets: { afterCursor: true }, viewportMargin: Infinity,
      });
      sec.editor.getWrapperElement().addEventListener('keydown', (e) => sec.onKey(e), true);
    }
    const editor = sec.editor;
    const say = (text, cls) => { $('output').innerHTML = ''; const p = document.createElement('p'); p.textContent = text; if (cls) p.className = cls; $('output').append(p); };
    const state = () => ({ text: editor.getValue(), cursor: editor.indexFromPos(editor.getCursor()) });
    const put = (s) => { editor.setValue(s.text); editor.setCursor(editor.posFromIndex(s.cursor)); };
    const miss = () => { if (!missed) { missed = true; if (!retry) { missedOnce.add(sec); send(sec, 'miss'); } } };

    function reset() {
      presses = 0;
      typed = '';
      put(before);
      $('output').innerHTML = '';
      editor.refresh();
      editor.focus();
    }

    function next() {
      // missed just now: ask again three cards later
      if (missed && !retry) queue.splice(at + 4, 0, sec);
      sec.hidden = true;
      at++;
      show();
    }

    // the keys of a command: in Vim mode the Vim keys, where Vim has some, else the Cursive shortcut
    const keysOf = (name) => (vimMode() && P.COMMANDS[name].vim) || P.COMMANDS[name].keys;
    let typed = ''; // Vim keys typed so far, while they may still become a command

    // one attempt: a command (or null for keys that mean nothing), and what to call it
    function attempt(name, what) {
      presses++;
      const r = name && P.apply(name, ...Object.values(state()));
      if (r) put(r);
      if (r && P.reaches(r, goal)) {
        passed = true;
        if (!missed && !retry) send(sec, 'hit');
        say(`Right: ${steps.map((s) => P.COMMANDS[s].label + ' (' + keysOf(s) + ')').join(', then ')}.`, 'ok');
        $('next').hidden = false;
      } else if (presses >= steps.length) {
        miss();
        say(`${what}: ${r ? 'not the goal yet' : 'nothing happens here'}. Start again, or show the keys.`, 'error');
        $('next').hidden = false;
      } else {
        say(what + (r ? '' : ': nothing happens here'));
      }
    }

    sec.onKey = (e) => {
      if (passed) {
        if (e.key === 'Enter' && !e.ctrlKey && !e.altKey && !e.metaKey && !e.shiftKey) { e.preventDefault(); next(); }
        return;
      }
      if (vimMode()) {
        if (e.key === 'Escape') { typed = ''; return; }
        const ch = P.charOf(e);
        if (ch) {
          e.preventDefault();
          e.stopPropagation();
          typed += ch;
          let step = P.vimStep(typed);
          if (step.status === 'none') { typed = ch; step = P.vimStep(typed); } // a wrong start: the last key may begin a command
          if (step.status === 'wait') { say(typed + ' ...'); return; }
          const seq = typed;
          typed = '';
          attempt(step.status === 'run' ? step.command : null, step.status === 'run' ? `${P.COMMANDS[step.command].label} (${seq})` : `${seq} is no command`);
          return;
        }
      }
      const name = P.commandFor(e);
      if (!name || (vimMode() && P.COMMANDS[name].vim)) return; // in Vim mode only the commands Vim has no keys for
      e.preventDefault();
      e.stopPropagation();
      attempt(name, P.COMMANDS[name].label);
    };

    $('again').onclick = reset;
    $('next').onclick = next;
    $('peek').onclick = () => {
      miss();
      $('peeked').innerHTML = '';
      steps.forEach((s) => {
        const p = document.createElement('p');
        p.textContent = `${P.COMMANDS[s].label}: ${keysOf(s)}`;
        $('peeked').append(p);
      });
      editor.focus();
    };
    $('peeked').innerHTML = '';
    $('next').hidden = true;
    reset();
  }

  show();
})();
