// Seeing the structure of code. Three helps for reading brackets:
//   1. every pair of brackets has a colour by its depth, so a pair can be found by colour;
//   2. the form around the cursor (and the one around that) is shaded, and its two brackets are marked;
//   3. a panel under the editor says what the form is: where you are (defn > let > if), and what
//      its parts are, each with a role ("test", "then", "else"). Hover a part to see it in the code,
//      click it to select it.
// One switch (#structure) turns them off; the browser remembers it.
// The reading of forms is Paredit.parse (paredit.js). In Node the functions can be tested (module.exports).
const courseStructure = (() => {
  const P = typeof Paredit !== 'undefined' ? Paredit : require('./paredit.js');
  const OPEN = '([{', CLOSE = ')]}';
  const COLOURS = 6; // cm-rb0 .. cm-rb5, see style.css

  // --- 1. colours by depth --------------------------------------------------------------------
  // The brackets of a text, as [{i: index, d: depth}] in text order. They come from the parsed forms,
  // so a bracket in a string, a comment or a character literal is not one, and a closing bracket has
  // the depth of its opening one. (CodeMirror overlays cannot carry the depth from line to line.)
  function brackets(text) {
    const out = [];
    (function walk(node, d) {
      for (const c of node.children) {
        if (c.type !== 'list') continue;
        out.push({ i: c.open, d });
        if (c.closed) out.push({ i: c.close, d });
        walk(c, d + 1);
      }
    })(P.parse(text), 0);
    return out.sort((x, y) => x.i - y.i);
  }

  // The same for a block of code that CodeMirror.runMode has already coloured: brackets are the
  // spans with the class cm-bracket (strings and comments are other spans, so they are skipped).
  function colorBlock(code) {
    let depth = 0;
    for (const s of code.querySelectorAll('.cm-bracket')) {
      const c = s.textContent;
      if (OPEN.includes(c)) s.classList.add('cm-rb' + (depth++ % COLOURS));
      else if (CLOSE.includes(c)) { if (depth > 0) depth--; s.classList.add('cm-rb' + (depth % COLOURS)); }
    }
  }

  // --- 2 and 3. which form is it, and what are its parts --------------------------------------
  const HELP = {
    'if': 'picks one of two things, by a test',
    'if-not': 'picks one of two things, by a test (the opposite of if)',
    'if-let': 'names a value, and picks by whether it is truthy',
    'when': 'runs its body only when the test is true',
    'when-not': 'runs its body only when the test is false',
    'let': 'gives names to values, then runs its body with them',
    'loop': 'like let, and recur jumps back to here',
    'for': 'builds a sequence: one result for each combination of the bindings',
    'doseq': 'does something for each item (for its effects)',
    'defn': 'defines a named function',
    'def': 'gives a name to a value',
    'fn': 'builds a function',
    'cond': 'tests in order; the first true test gives the result',
    'case': 'compares one value with constants',
    '->': 'puts the value in as the first argument of each step',
    '->>': 'puts the value in as the last argument of each step',
    'try': 'runs its body, and catches errors',
    'and': 'the first falsey value, or else the last one',
    'or': 'the first truthy value, or else the last one',
  };
  const LET_LIKE = new Set(['let', 'loop', 'with-open', 'binding', 'if-let', 'when-let', 'if-some', 'when-some']);
  const DEFS = new Set(['defn', 'defn-', 'defmacro']);

  // For the parts of a call of `head`: a function from the number of the part to its role.
  function rolesFor(head, args, text) {
    const pick = (list, rest) => (i) => (i < list.length ? list[i] : rest);
    const isStr = (a) => a && a.type === 'string';
    const headOfForm = (a) => (a && a.type === 'list' && a.children[0] && a.children[0].type === 'atom') ? text.slice(a.children[0].start, a.children[0].end) : null;
    switch (head) {
      case 'if': case 'if-not': return pick(['test', 'then', 'else'], 'extra');
      case 'if-let': case 'if-some': return pick(['binding', 'then', 'else'], 'extra');
      case 'when': case 'when-not': return pick(['test'], 'body');
      case 'when-let': case 'when-some': return pick(['binding'], 'body');
      case 'let': case 'loop': case 'doseq': case 'for': case 'binding': case 'with-open': return pick(['bindings'], 'body');
      case 'def': return pick(['name', 'value'], 'extra');
      case 'defn': case 'defn-': case 'defmacro': {
        const roles = ['name'];
        let j = 1;
        if (isStr(args[j]) && args.length > 2) { roles.push('docstring'); j++; }
        if (args[j]) roles.push('params');
        return pick(roles, 'body');
      }
      case 'fn': {
        const named = args[0] && args[0].type === 'atom';
        return pick(named ? ['name', 'params'] : ['params'], 'body');
      }
      case 'cond': return (i) => (i % 2 === 0 ? 'test' : 'result');
      case 'case': return (i) => (i === 0 ? 'expression' : (i === args.length - 1 && args.length % 2 === 0 ? 'default' : (i % 2 === 1 ? 'match' : 'result')));
      case '->': case '->>': return (i) => (i === 0 ? 'value' : 'step');
      case 'try': return (i) => { const h = headOfForm(args[i]); return h === 'catch' || h === 'finally' ? h : 'body'; };
      default: return (i) => 'arg ' + (i + 1);
    }
  }

  const isSymbolText = (s) => !/^([:"\\]|-?\d|\^|#)/.test(s);

  // What a list is: {kind, head, open}. kind: call | keyword-call | computed-call | vector | map | set |
  // quoted | short-fn | empty.
  function describe(text, list) {
    const char = list.char;
    const prefix = text.slice(list.start, list.open);
    if (prefix.includes('#') && char === '{') return { kind: 'set' };
    if (prefix.includes('#') && char === '(') return { kind: 'short-fn' };
    if (prefix.includes("'")) return { kind: 'quoted' };
    if (char === '[') return { kind: 'vector' };
    if (char === '{') return { kind: 'map' };
    const first = list.children[0];
    if (!first) return { kind: 'empty' };
    if (first.type === 'atom') {
      const t = text.slice(first.start, first.end);
      if (t.startsWith(':')) return { kind: 'keyword-call', head: t };
      if (isSymbolText(t)) return { kind: 'call', head: t };
    }
    return { kind: 'computed-call' };
  }

  const squash = (s, max = 46) => { const t = s.replace(/\s+/g, ' ').trim(); return t.length > max ? t.slice(0, max - 1) + '…' : t; };

  function labelOf(text, list, d) {
    const kids = list.children;
    const t = (n) => (n ? text.slice(n.start, n.end) : '');
    switch (d.kind) {
      case 'call': {
        if ((d.head === 'defn' || d.head === 'defn-' || d.head === 'def' || d.head === 'defmacro' || d.head === 'defmulti') && kids[1] && kids[1].type === 'atom') return d.head + ' ' + t(kids[1]);
        return d.head;
      }
      case 'keyword-call': return '(' + d.head + ' …)';
      case 'computed-call': return '( (…) …)';
      case 'vector': return '[ … ]';
      case 'map': return '{ … }';
      case 'set': return '#{ … }';
      case 'quoted': return "'( … )";
      case 'short-fn': return '#( … )';
      default: return '( )';
    }
  }

  // The parts of the innermost form, as {role, text, start, end}. `parent` is the form around it (or null).
  function partsOf(text, list, d, parent, parentDesc) {
    const kids = list.children;
    const row = (role, n) => ({ role, text: squash(text.slice(n.start, n.end)), start: n.start, end: n.end });
    switch (d.kind) {
      case 'call': {
        const args = kids.slice(1);
        const role = rolesFor(d.head, args, text);
        return [row('function', kids[0])].concat(args.map((a, i) => row(role(i), a)));
      }
      case 'keyword-call': return [row('key', kids[0])].concat(kids.slice(1).map((a, i) => row(i === 0 ? 'map' : 'default', a)));
      case 'computed-call': return [row('function', kids[0])].concat(kids.slice(1).map((a, i) => row('arg ' + (i + 1), a)));
      case 'map': return kids.map((a, i) => row(i % 2 === 0 ? 'key' : 'value', a));
      case 'set': return kids.map((a) => row('item', a));
      case 'vector': {
        let role = () => 'item';
        if (parent && parentDesc.kind === 'call') {
          const idx = parent.children.indexOf(list) - 1;
          const pargs = parent.children.slice(1);
          const r = rolesFor(parentDesc.head, pargs, text)(idx);
          if (r === 'params') role = () => 'param';
          else if (LET_LIKE.has(parentDesc.head) && idx === 0) role = (i) => (i % 2 === 0 ? 'name' : 'value');
        }
        if (parent && parentDesc.kind === 'call' && (parentDesc.head === 'for' || parentDesc.head === 'doseq') && parent.children.indexOf(list) === 2) {
          // for/doseq: name and collection alternate, :when/:while/:let have a condition
          const out = [];
          let k = 0;
          while (k < kids.length) {
            const t = text.slice(kids[k].start, kids[k].end);
            if (t === ':when' || t === ':while' || t === ':let') {
              out.push(row('modifier', kids[k]));
              if (kids[k + 1]) out.push(row('condition', kids[k + 1]));
              k += 2;
            } else {
              out.push(row('name', kids[k]));
              if (kids[k + 1]) out.push(row('collection', kids[k + 1]));
              k += 2;
            }
          }
          return out;
        }
        return kids.map((a, i) => row(role(i, a), a));
      }
      case 'short-fn': return kids.map((a, i) => row(i === 0 ? 'function' : 'arg ' + i, a));
      case 'quoted': return kids.map((a) => row('item', a));
      default: return [];
    }
  }

  // text and cursor -> { crumbs: [{label, start, end}], form: {kind, head, summary, help, parts, start, open, close, end} | null }
  function info(text, p) {
    const root = P.parse(text);
    const chain = [];
    let cur = root;
    for (;;) {
      const inner = cur.children.find((c) => c.type === 'list' && c.open < p && p <= (c.closed ? c.close + 1 : c.close));
      if (!inner) break;
      chain.push(inner);
      cur = inner;
    }
    const descs = chain.map((l) => describe(text, l));
    const crumbs = chain.map((l, i) => ({ label: labelOf(text, l, descs[i]), start: l.start, end: l.end }));
    if (!chain.length) return { crumbs, form: null };
    const i = chain.length - 1;
    const list = chain[i], d = descs[i];
    const parts = partsOf(text, list, d, chain[i - 1] || null, descs[i - 1] || null);
    const n = list.children.length;
    const plural = (k, w) => k + ' ' + w + (k === 1 ? '' : 's');
    let summary;
    switch (d.kind) {
      case 'call': summary = 'A call of ' + d.head + ', with ' + plural(n - 1, 'argument'); break;
      case 'keyword-call': summary = 'A keyword used as a function: it looks itself up in a map'; break;
      case 'computed-call': summary = 'A call where the function is itself a form'; break;
      case 'vector': summary = 'A vector of ' + plural(n, 'item'); break;
      case 'map': summary = 'A map of ' + plural(Math.ceil(n / 2), 'entry').replace('entrys', 'entries'); break;
      case 'set': summary = 'A set of ' + plural(n, 'item'); break;
      case 'quoted': summary = 'A quoted list: data, not a call'; break;
      case 'short-fn': summary = 'A short function: % is its argument'; break;
      default: summary = 'An empty pair of brackets';
    }
    return {
      crumbs,
      form: { kind: d.kind, head: d.head, summary, help: d.kind === 'call' ? (HELP[d.head] || null) : null, parts,
              start: list.start, open: list.open, close: list.closed ? list.close : null, end: list.end },
    };
  }

  // --- the editor -----------------------------------------------------------------------------
  function attach(cm) {
    const panel = document.createElement('div');
    panel.className = 'structure-panel';
    cm.getWrapperElement().after(panel);
    let marks = [], bmarks = [], hover = null;
    const pos = (i) => cm.posFromIndex(i);
    const select = (s, e) => { cm.setSelection(pos(s), pos(e)); cm.focus(); };
    const mark = (s, e, cls) => cm.markText(pos(s), pos(e), { className: cls });
    const el = (tag, cls, text) => { const x = document.createElement(tag); if (cls) x.className = cls; if (text != null) x.textContent = text; return x; };

    function update() {
      marks.forEach((m) => m.clear());
      marks = [];
      const text = cm.getValue();
      const p = cm.indexFromPos(cm.getCursor());
      const r = info(text, p);
      const inner = r.crumbs[r.crumbs.length - 1], outer = r.crumbs[r.crumbs.length - 2];
      if (outer) marks.push(mark(outer.start, outer.end, 'cm-form-out'));
      if (inner) marks.push(mark(inner.start, inner.end, 'cm-form-in'));
      if (r.form) {
        marks.push(mark(r.form.open, r.form.open + 1, 'cm-form-edge'));
        if (r.form.close != null) marks.push(mark(r.form.close, r.form.close + 1, 'cm-form-edge'));
      }
      panel.textContent = '';
      panel.hidden = !r.form && !cm.hasFocus();
      if (!r.form) {
        panel.appendChild(el('p', 'empty', 'Put the cursor inside brackets ( ) [ ] { } to see the parts of that form.'));
        return;
      }
      const crumbs = el('p', 'crumbs');
      crumbs.appendChild(el('span', 'label', 'You are in: '));
      r.crumbs.forEach((c, i) => {
        if (i) crumbs.appendChild(el('span', 'sep', ' › '));
        const a = el('a', i === r.crumbs.length - 1 ? 'crumb here' : 'crumb', c.label);
        a.href = '#';
        a.onclick = (e) => { e.preventDefault(); select(c.start, c.end); };
        crumbs.appendChild(a);
      });
      panel.appendChild(crumbs);
      panel.appendChild(el('p', 'summary', r.form.summary + (r.form.help ? ' – it ' + r.form.help : '') + '.'));
      if (r.form.parts.length) {
        const ol = el('ol', 'parts');
        r.form.parts.forEach((part) => {
          const li = el('li');
          li.appendChild(el('span', 'role', part.role));
          li.appendChild(el('code', null, part.text));
          li.onmouseenter = () => { if (hover) hover.clear(); hover = mark(part.start, part.end, 'cm-form-hover'); };
          li.onmouseleave = () => { if (hover) { hover.clear(); hover = null; } };
          li.onclick = () => { if (hover) { hover.clear(); hover = null; } select(part.start, part.end); };
          ol.appendChild(li);
        });
        panel.appendChild(ol);
      }
    }
    function paintBrackets() {
      cm.operation(() => {
        bmarks.forEach((m) => m.clear());
        bmarks = brackets(cm.getValue()).map((b) => mark(b.i, b.i + 1, 'cm-rb' + (b.d % COLOURS)));
      });
    }
    cm.on('cursorActivity', update);
    cm.on('focus', update);
    cm.on('blur', update);
    cm.on('changes', () => { paintBrackets(); update(); });
    paintBrackets();
    update();
  }

  // --- the switch -----------------------------------------------------------------------------
  if (typeof document !== 'undefined') {
    const box = document.getElementById('structure');
    const on = localStorage.getItem('structure') !== 'off';
    document.body.classList.toggle('no-structure', !on);
    if (box) {
      box.checked = on;
      box.onchange = () => {
        localStorage.setItem('structure', box.checked ? 'on' : 'off');
        document.body.classList.toggle('no-structure', !box.checked);
      };
    }
  }

  return { attach, colorBlock, info, brackets };
})();

if (typeof module !== 'undefined') module.exports = courseStructure;
