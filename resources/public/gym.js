// One round in the Gym: show the cards one at a time; a missed card comes back a few cards later.
(() => {
  function highlight(code) {
    code.parentElement.classList.add('cm-s-default');
    CodeMirror.runMode(code.textContent, 'clojure', code);
  }
  const highlightAll = (root) => root.querySelectorAll('pre > code.language-clojure').forEach(highlight);
  highlightAll(document);

  const queue = [...document.querySelectorAll('section.card')];
  const total = queue.length;
  const missedOnce = new Set();
  const position = document.querySelector('.position');
  let at = 0;

  function show() {
    const sec = queue[at];
    if (!sec) {
      position.hidden = true;
      document.querySelector('.done').hidden = false;
      document.querySelector('.score').textContent =
        `${total - missedOnce.size} of ${total} right without a miss.`;
      return;
    }
    position.textContent = `Card ${at + 1} of ${queue.length}`;
    sec.hidden = false;
    start(sec);
  }

  // (re)starts a card: a card that comes back begins empty again
  function start(sec) {
    const $ = (cls) => sec.querySelector('.' + cls);
    const base = sec.dataset.card;
    let missed = false, passed = false, busy = false;
    $('output').innerHTML = '';
    $('peeked').innerHTML = '';
    $('next').hidden = true;

    if (!sec.editor) {
      sec.editor = CodeMirror.fromTextArea($('code'), {
        mode: 'clojure', indentUnit: 2, tabSize: 2,
        matchBrackets: { afterCursor: true },
        autoCloseBrackets: '()[]{}""',
        viewportMargin: Infinity,
      });
      courseParinfer.attach(sec.editor);
    }
    const editor = sec.editor;
    editor.setValue('');
    editor.setOption('extraKeys', {
      'Enter': () => (passed ? next() : check()),
      'Shift-Enter': (cm) => cm.replaceSelection('\n'),
      'Ctrl-Enter': () => (passed ? next() : check()),
    });
    editor.refresh();
    editor.focus();

    const miss = () => {
      if (!missed) { missed = true; missedOnce.add(sec); }
      $('next').hidden = false;
    };

    async function check() {
      if (busy) return;
      busy = true;
      $('output').innerHTML = '<p>Running…</p>';
      try {
        const r = await fetch(`/api/gym/check/${base}${missed ? '?retry=1' : ''}`,
                              { method: 'POST', body: editor.getValue() });
        $('output').innerHTML = await r.text();
        const verdict = $('output').querySelector('[data-verdict]')?.dataset.verdict;
        if (verdict === 'fail') miss();
        if (verdict === 'pass') { passed = true; $('next').hidden = false; }
      } catch (e) { $('output').textContent = 'Request failed: ' + e; }
      busy = false;
    }

    function next() {
      // missed just now: ask again three cards later
      if (missed) queue.splice(at + 4, 0, sec);
      sec.hidden = true;
      at++;
      show();
    }

    $('check').onclick = check;
    $('next').onclick = next;
    sec.querySelectorAll('.peek').forEach((b) => {
      b.onclick = async () => {
        const r = await fetch(`/api/gym/peek/${base}/${b.dataset.what}`, { method: 'POST' });
        $('peeked').innerHTML = await r.text();
        highlightAll($('peeked'));
        miss();
        editor.focus();
      };
    });
  }

  show();
})();
