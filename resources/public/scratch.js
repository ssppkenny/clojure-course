// The Scratchpad: one editor; Run shows every expression with its result.
(() => {
  const textarea = document.querySelector('.scratch textarea.code');
  const out = document.querySelector('.scratch .output');
  textarea.value = localStorage.getItem('scratch') ?? textarea.dataset.example;

  const editor = CodeMirror.fromTextArea(textarea, {
    mode: 'clojure', indentUnit: 2, tabSize: 2, indentWithTabs: false, smartIndent: true,
    matchBrackets: { afterCursor: true },
    viewportMargin: Infinity,
    extraKeys: {
      'Tab': (cm) => cm.somethingSelected() ? cm.indentSelection('add') : cm.replaceSelection('  ', 'end'),
      'Shift-Tab': (cm) => cm.indentSelection('subtract'),
      'Shift-Enter': () => send('run'),
      'Ctrl-Enter': () => send('run'),
      'Cmd-Enter': () => send('run'),
    },
  });
  editor.on('change', () => localStorage.setItem('scratch', editor.getValue()));
  courseParinfer.attach(editor);
  courseStructure.attach(editor);
  editor.focus();

  async function send(kind) {
    out.innerHTML = '<p>Running…</p>';
    try {
      const r = await fetch(`/api/scratch/${kind}`, { method: 'POST', body: editor.getValue() });
      out.innerHTML = await r.text();
      for (const code of out.querySelectorAll('pre > code.language-clojure')) {
        code.parentElement.classList.add('cm-s-default');
        CodeMirror.runMode(code.textContent, 'clojure', code);
        courseStructure.colorBlock(code);
      }
    } catch (e) { out.textContent = 'Request failed: ' + e; }
  }

  document.querySelector('.scratch .run').onclick = () => send('run');
  document.querySelector('.scratch .steps').onclick = () => send('steps');
  document.querySelector('.scratch .clear').onclick = () => {
    if (confirm('Empty the Scratchpad?')) { editor.setValue(''); localStorage.setItem('scratch', ''); out.innerHTML = ''; }
    editor.focus();
  };
})();
