// A small structural-editing engine for the key drill. It works on plain text and a cursor index and
// follows Cursive's commands (slurp, barf, splice, raise, split, join, kill, wrap, move over forms),
// with the shortcuts of Cursive's default keymap on Linux. Keys are matched by physical key (event.code),
// so the drill works whatever keyboard layout is active.
//
// Everything is a function from (text, cursor) to {text, cursor}, or null when the command doesn't apply.
// Loaded in the page as `Paredit`, and by Node (module.exports) for the self-test.
const Paredit = (() => {
  const OPEN = '([{';
  const CLOSE = ')]}';
  const PAIR = { '(': ')', '[': ']', '{': '}' };
  const isWs = (c) => c === ' ' || c === '\t' || c === '\n' || c === '\r' || c === ',';
  const WORD_END = '()[]{}";';

  // --- reading forms --------------------------------------------------------------------------
  // Every node has start/end (end is exclusive). A list also has open (index of its opening bracket,
  // which differs from start when there is a reader prefix such as ' or #), close (index of the
  // closing bracket) and children. start includes the prefix.
  function parse(text) {
    const n = text.length;
    let i = 0;
    const trivia = () => {
      for (;;) {
        while (i < n && isWs(text[i])) i++;
        if (text[i] === ';') { while (i < n && text[i] !== '\n') i++; } else return;
      }
    };
    function form() {
      const start = i;
      for (;;) {
        const c = text[i];
        if (c === "'" || c === '`' || c === '~' || c === '@' || c === '^') { i++; continue; }
        if (c === '#') { i++; if (text[i] === '?') i++; continue; }
        break;
      }
      if (i >= n || isWs(text[i]) || CLOSE.includes(text[i])) return { type: 'atom', start, end: i };
      const c = text[i];
      if (OPEN.includes(c)) {
        const node = { type: 'list', start, open: i, char: c, children: [], closed: false };
        i++;
        for (;;) {
          trivia();
          if (i >= n) break;
          if (CLOSE.includes(text[i])) {
            if (text[i] === PAIR[c]) { node.closed = true; node.close = i; i++; break; }
            i++; // a closing bracket of another kind: ignore it
            continue;
          }
          node.children.push(form());
        }
        if (!node.closed) node.close = n;
        node.end = i;
        return node;
      }
      if (c === '"') {
        i++;
        while (i < n && text[i] !== '"') { if (text[i] === '\\') i++; i++; }
        if (i < n) i++;
        return { type: 'string', start, end: Math.min(i, n) };
      }
      const wordStart = i;
      while (i < n && !isWs(text[i]) && !WORD_END.includes(text[i])) { if (text[i] === '\\') i++; i++; }
      if (i === wordStart) i++;
      return { type: 'atom', start, end: Math.min(i, n) };
    }
    const root = { type: 'root', start: 0, open: -1, close: n, end: n, children: [], closed: true };
    for (;;) {
      trivia();
      if (i >= n) break;
      if (CLOSE.includes(text[i])) { i++; continue; }
      root.children.push(form());
    }
    return root;
  }

  // The nodes from the root down to the innermost list that holds the cursor (open < cursor <= close).
  function chainAt(root, p) {
    const chain = [root];
    for (;;) {
      const cur = chain[chain.length - 1];
      const inner = cur.children.find((c) => c.type === 'list' && c.open < p && p <= c.close);
      if (!inner) return chain;
      chain.push(inner);
    }
  }

  function context(text, p) {
    const root = parse(text);
    const chain = chainAt(root, p);
    const list = chain[chain.length - 1];
    return { root, list, parent: chain[chain.length - 2] || null, inList: list.type === 'list' && list.closed };
  }

  const insideWord = (list, p) => list.children.find((k) => k.type !== 'list' && k.start < p && p < k.end);
  const onlySpace = (s) => /^[\s,]*$/.test(s);

  // --- commands -------------------------------------------------------------------------------
  function slurpForward(text, p) {
    const c = context(text, p);
    if (!c.inList) return null;
    const L = c.list;
    const next = c.parent.children[c.parent.children.indexOf(L) + 1];
    if (!next) return null;
    return { text: text.slice(0, L.close) + text.slice(L.close + 1, next.end) + text[L.close] + text.slice(next.end), cursor: p };
  }

  function barfForward(text, p) {
    const c = context(text, p);
    if (!c.inList) return null;
    const L = c.list;
    const last = L.children[L.children.length - 1];
    if (!last) return null;
    const prev = L.children[L.children.length - 2];
    const q = prev ? prev.end : L.open + 1;
    let out = text.slice(0, q) + text[L.close] + text.slice(q, L.close) + text.slice(L.close + 1);
    let cursor = p > q ? p + 1 : p;
    if (!prev && !isWs(text[q])) { // "(foo)" gives "() foo", not "()foo"
      out = out.slice(0, q + 1) + ' ' + out.slice(q + 1);
      if (cursor > q) cursor++;
    }
    return { text: out, cursor };
  }

  function slurpBackward(text, p) {
    const c = context(text, p);
    if (!c.inList) return null;
    const L = c.list;
    const prev = c.parent.children[c.parent.children.indexOf(L) - 1];
    if (!prev) return null;
    const token = text.slice(L.start, L.open + 1); // the opening bracket and its prefix
    return { text: text.slice(0, prev.start) + token + text.slice(prev.start, L.start) + text.slice(L.open + 1), cursor: p };
  }

  function barfBackward(text, p) {
    const c = context(text, p);
    if (!c.inList) return null;
    const L = c.list;
    const first = L.children[0];
    if (!first) return null;
    const token = text.slice(L.start, L.open + 1);
    const nextStart = L.children[1] ? L.children[1].start : L.close;
    const head = text.slice(L.open + 1, first.end);
    const newNext = L.start + head.length + 1 + token.length; // where the old text at nextStart now sits
    let cursor;
    if (p <= first.end) cursor = L.start + (p - (L.open + 1));
    else if (p >= nextStart) cursor = newNext + (p - nextStart);
    else cursor = newNext;
    return { text: text.slice(0, L.start) + head + ' ' + token + text.slice(nextStart), cursor };
  }

  function splice(text, p) {
    const c = context(text, p);
    if (!c.inList) return null;
    const L = c.list;
    return {
      text: text.slice(0, L.start) + text.slice(L.open + 1, L.close) + text.slice(L.end),
      cursor: p - (L.open + 1 - L.start),
    };
  }

  function raise(text, p) {
    const c = context(text, p);
    if (!c.inList || !c.parent || c.parent.type !== 'list' || !c.parent.closed) return null;
    const L = c.list;
    const P = c.parent;
    return { text: text.slice(0, P.start) + text.slice(L.start, L.end) + text.slice(P.end), cursor: P.start + (p - L.start) };
  }

  function split(text, p) {
    const c = context(text, p);
    if (!c.inList || insideWord(c.list, p)) return null;
    const L = c.list;
    const left = text.slice(L.open + 1, p).replace(/[\s,]+$/, '');
    const right = text.slice(p, L.close).replace(/^[\s,]+/, '');
    const token = text.slice(L.start, L.open + 1);
    const close = text[L.close];
    return {
      text: text.slice(0, L.open + 1) + left + close + ' ' + token + right + close + text.slice(L.end),
      cursor: L.open + 1 + left.length + 1,
    };
  }

  function join(text, p) {
    const c = context(text, p);
    const kids = c.list.children;
    const before = kids.filter((k) => k.end <= p).pop();
    const after = kids.find((k) => k.start >= p);
    if (!before || !after || before.type !== 'list' || after.type !== 'list') return null;
    if (!before.closed || !after.closed || text[before.open] !== text[after.open]) return null;
    if (after.start !== after.open || !onlySpace(text.slice(before.end, after.start))) return null;
    const sep = before.children.length && after.children.length ? ' ' : '';
    return { text: text.slice(0, before.close) + sep + text.slice(after.open + 1), cursor: before.close };
  }

  // Cuts from the cursor to the end of the list (this drill only handles a list that ends on the same line).
  function kill(text, p) {
    const c = context(text, p);
    if (!c.inList) return null;
    const L = c.list;
    if (insideWord(L, p) && insideWord(L, p).type === 'string') return null;
    if (text.slice(p, L.close).includes('\n')) return null;
    return { text: text.slice(0, p) + text.slice(L.close), cursor: p };
  }

  // Wraps the form after the cursor (or the word the cursor is in); with nothing there, inserts an empty pair.
  const wrap = (open, close) => (text, p) => {
    const c = context(text, p);
    const kids = c.list.children;
    const target = insideWord(c.list, p) || kids.find((k) => k.start >= p && onlySpace(text.slice(p, k.start)));
    if (!target) return { text: text.slice(0, p) + open + close + text.slice(p), cursor: p + 1 };
    return {
      text: text.slice(0, target.start) + open + text.slice(target.start, target.end) + close + text.slice(target.end),
      cursor: target.start + 1,
    };
  };

  function forward(text, p) {
    const L = context(text, p).list;
    const word = insideWord(L, p);
    if (word) return { text, cursor: word.end };
    let q = p;
    while (q < text.length && isWs(text[q])) q++;
    const next = L.children.find((k) => k.start === q);
    if (next) return { text, cursor: next.end };
    if (L.type === 'list' && L.closed && q === L.close) return { text, cursor: L.close + 1 };
    return null;
  }

  function backward(text, p) {
    const L = context(text, p).list;
    const word = insideWord(L, p);
    if (word) return { text, cursor: word.start };
    let q = p;
    while (q > 0 && isWs(text[q - 1])) q--;
    const prev = L.children.find((k) => k.end === q);
    if (prev) return { text, cursor: prev.start };
    if (L.type === 'list' && q === L.open + 1) return { text, cursor: L.start };
    return null;
  }

  // --- the key map (Cursive's default keymap on Linux) -----------------------------------------
  const cmd = (label, keys, code, mods, run) => ({ label, keys, code, ctrl: !!mods.ctrl, alt: !!mods.alt, shift: !!mods.shift, run });
  const COMMANDS = {
    'forward': cmd('Move forward over a form', 'Ctrl+Right', 'ArrowRight', { ctrl: 1 }, forward),
    'backward': cmd('Move backward over a form', 'Ctrl+Left', 'ArrowLeft', { ctrl: 1 }, backward),
    'slurp-forward': cmd('Slurp forward', 'Alt+Shift+K', 'KeyK', { alt: 1, shift: 1 }, slurpForward),
    'barf-forward': cmd('Barf forward', 'Alt+Shift+J', 'KeyJ', { alt: 1, shift: 1 }, barfForward),
    'slurp-backward': cmd('Slurp backward', 'Ctrl+Alt+J', 'KeyJ', { ctrl: 1, alt: 1 }, slurpBackward),
    'barf-backward': cmd('Barf backward', 'Ctrl+Alt+K', 'KeyK', { ctrl: 1, alt: 1 }, barfBackward),
    'splice': cmd('Splice', 'Alt+S', 'KeyS', { alt: 1 }, splice),
    'raise': cmd('Raise', 'Alt+R', 'KeyR', { alt: 1 }, raise),
    'split': cmd('Split', 'Alt+Shift+S', 'KeyS', { alt: 1, shift: 1 }, split),
    'join': cmd('Join', 'Ctrl+Shift+S', 'KeyS', { ctrl: 1, shift: 1 }, join),
    'kill': cmd('Kill', 'Alt+D', 'KeyD', { alt: 1 }, kill),
    'wrap-paren': cmd('Wrap with ( )', 'Ctrl+Shift+9', 'Digit9', { ctrl: 1, shift: 1 }, wrap('(', ')')),
    'wrap-square': cmd('Wrap with [ ]', 'Ctrl+[', 'BracketLeft', { ctrl: 1 }, wrap('[', ']')),
    'wrap-curly': cmd('Wrap with { }', 'Ctrl+Shift+[', 'BracketLeft', { ctrl: 1, shift: 1 }, wrap('{', '}')),
    'wrap-quotes': cmd('Wrap with " "', "Ctrl+Shift+'", 'Quote', { ctrl: 1, shift: 1 }, wrap('"', '"')),
  };

  // --- the same commands on Vim keys ----------------------------------------------------------
  // The keys of vim-sexp-mappings-for-regular-people (Tim Pope), which IdeaVim can map to Cursive's actions.
  // [Vim keys, Cursive action id]. \ is the leader. Vim has no key for the commands without keys here:
  // for those the Cursive shortcut stays.
  const EXTRA = {
    'slurp-forward': ['>)', 'slurp-forwards'], 'barf-forward': ['<)', 'barf-forwards'],
    'slurp-backward': ['<(', 'slurp-backwards'], 'barf-backward': ['>(', 'barf-backwards'],
    'splice': ['dsf', 'splice'], 'raise': ['\\o', 'raise'],
    'wrap-paren': ['cse(', 'wrap-paren'], 'wrap-square': ['cse[', 'wrap-square'],
    'wrap-curly': ['cse{', 'wrap-curly'], 'wrap-quotes': ['cse"', 'wrap-quotes'],
    'split': [null, 'split'], 'join': [null, 'join'], 'kill': [null, 'kill'],
    'forward': [null, 'forward'], 'backward': [null, 'backward'],
  };
  for (const [name, [vim, action]] of Object.entries(EXTRA)) { COMMANDS[name].vim = vim; COMMANDS[name].action = ':cursive.actions.paredit/' + action; }

  // A typed key as the character it makes on a US keyboard (by physical key, so the layout doesn't matter)
  const SHIFTED = { Digit1: '!', Digit2: '@', Digit3: '#', Digit4: '$', Digit5: '%', Digit6: '^', Digit7: '&', Digit8: '*', Digit9: '(', Digit0: ')',
    Minus: '_', Equal: '+', BracketLeft: '{', BracketRight: '}', Backslash: '|', Semicolon: ':', Quote: '"', Comma: '<', Period: '>', Slash: '?', Backquote: '~' };
  const PLAIN = { Minus: '-', Equal: '=', BracketLeft: '[', BracketRight: ']', Backslash: '\\', Semicolon: ';', Quote: "'", Comma: ',', Period: '.', Slash: '/', Backquote: '`' };
  function charOf(e) {
    if (e.ctrlKey || e.altKey || e.metaKey) return null;
    const m = /^Key([A-Z])$/.exec(e.code);
    if (m) return e.shiftKey ? m[1] : m[1].toLowerCase();
    if (/^Digit[0-9]$/.test(e.code)) return e.shiftKey ? SHIFTED[e.code] : e.code[5];
    return (e.shiftKey ? SHIFTED : PLAIN)[e.code] || null;
  }
  // The other way round: which key (and Shift) types a character
  function codeOf(ch) {
    if (/[a-z]/.test(ch)) return { code: 'Key' + ch.toUpperCase(), shift: false };
    if (/[A-Z]/.test(ch)) return { code: 'Key' + ch, shift: true };
    if (/[0-9]/.test(ch)) return { code: 'Digit' + ch, shift: false };
    for (const [code, c] of Object.entries(PLAIN)) if (c === ch) return { code, shift: false };
    for (const [code, c] of Object.entries(SHIFTED)) if (c === ch) return { code, shift: true };
    return null;
  }
  // What the characters typed so far mean: a command, the start of one, or nothing
  function vimStep(typed) {
    const hit = Object.keys(COMMANDS).find((n) => COMMANDS[n].vim === typed);
    if (hit) return { status: 'run', command: hit };
    if (Object.values(COMMANDS).some((c) => c.vim && c.vim.startsWith(typed))) return { status: 'wait' };
    return { status: 'none' };
  }
  // The lines for ~/.ideavimrc: the Vim keys call Cursive's actions
  const ideavimrc = () => Object.values(COMMANDS).filter((c) => c.vim)
    .map((c) => `nmap ${c.vim.replace(/^\\/, '<Leader>')} <Action>(${c.action})`).join('\n');

  const commandFor = (e) => Object.keys(COMMANDS).find((name) => {
    const c = COMMANDS[name];
    return e.code === c.code && !!e.ctrlKey === c.ctrl && !!e.altKey === c.alt && !!e.shiftKey === c.shift && !e.metaKey;
  }) || null;

  const apply = (name, text, cursor) => COMMANDS[name].run(text, cursor);

  // "(foo |bar)" -> {text: "(foo bar)", cursor: 5}; cursor is null when there is no marker
  function fromMarked(s) {
    const i = s.indexOf('|');
    return i < 0 ? { text: s, cursor: null } : { text: s.slice(0, i) + s.slice(i + 1), cursor: i };
  }

  // Is the state the card's goal? The text must match, and the cursor too when the goal marks one.
  const reaches = (state, goal) => state.text === goal.text && (goal.cursor === null || state.cursor === goal.cursor);

  return { COMMANDS, apply, commandFor, fromMarked, reaches, parse, charOf, codeOf, vimStep, ideavimrc };
})();

if (typeof module !== 'undefined') module.exports = Paredit;
