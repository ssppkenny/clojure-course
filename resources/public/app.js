(() => {
  // --- code colouring -------------------------------------------------------------------------
  // Code blocks in the lessons, hints and solutions are coloured with the same Clojure mode as the
  // editor. The text stays as it is; the colouring only adds spans.
  function highlight(code) {
    const pre = code.parentElement;
    if (pre && pre.tagName === 'PRE') pre.classList.add('cm-s-default');
    CodeMirror.runMode(code.textContent, 'clojure', code);
    courseStructure.colorBlock(code);
  }
  function highlightAll(root) {
    for (const c of root.querySelectorAll('pre > code.language-clojure')) highlight(c);
  }
  highlightAll(document);

  // --- the exercises --------------------------------------------------------------------------
  for (const sec of document.querySelectorAll('section.exercise')) init(sec);

  function init(sec) {
    const base = sec.dataset.base;
    const $ = (cls) => sec.querySelector('.' + cls);
    const textarea = sec.querySelector('textarea.code'), out = $('output');
    const draftKey = 'draft:' + base;
    textarea.value = localStorage.getItem(draftKey) ?? textarea.value;

    // the editor: Clojure colours, matching brackets, and brackets that close themselves
    const editor = CodeMirror.fromTextArea(textarea, {
      mode: 'clojure',
      indentUnit: 2, tabSize: 2, indentWithTabs: false, smartIndent: true,
      matchBrackets: { afterCursor: true },
      autoCloseBrackets: '()[]{}""',
      viewportMargin: Infinity,
      extraKeys: {
        'Tab': (cm) => cm.somethingSelected() ? cm.indentSelection('add') : cm.replaceSelection('  ', 'end'),
        'Shift-Tab': (cm) => cm.indentSelection('subtract'),
        'Ctrl-Enter': () => send('check'),
        'Cmd-Enter': () => send('check'),
        'Shift-Enter': () => send('run'),
      },
    });
    editor.on('change', () => localStorage.setItem(draftKey, editor.getValue()));
    courseParinfer.attach(editor);
    courseStructure.attach(editor);

    async function send(kind) {
      out.innerHTML = '<p>Running…</p>';
      try {
        const r = await fetch(`/api/${kind}/${base}`, { method: 'POST', body: editor.getValue() });
        out.innerHTML = await r.text();
        if (kind === 'check' && out.querySelector('.pass')) $('badge').hidden = false;
      } catch (e) { out.textContent = 'Request failed: ' + e; }
    }
    $('run').onclick = () => send('run');
    $('check').onclick = () => send('check');
    $('steps').onclick = () => send('steps');
    $('reset').onclick = () => {
      if (confirm('Throw away your code and restore the starter?')) {
        editor.setValue(textarea.dataset.starter);
        localStorage.removeItem(draftKey);
      }
    };

    let shown = 0;
    const total = Number(sec.dataset.hints);
    $('hint').onclick = async () => {
      if (shown >= total) return;
      const r = await fetch(`/api/hint/${base}/${shown}`);
      const li = document.createElement('li');
      li.innerHTML = await r.text();
      highlightAll(li);
      $('hint-list').appendChild(li);
      shown++;
      $('hint-count').textContent = `${shown} of ${total}`;
      if (shown >= total) {
        $('hint').disabled = true;
        const n = $('hint-note');
        if (n) n.hidden = false;
      }
    };
    $('solution').onclick = async () => {
      const r = await fetch(`/api/solution/${base}`);
      const pre = document.createElement('pre');
      const code = document.createElement('code');
      code.className = 'language-clojure';
      code.textContent = await r.text();
      pre.appendChild(code);
      $('solution-box').replaceChildren(pre);
      highlight(code);
    };
  }
})();
