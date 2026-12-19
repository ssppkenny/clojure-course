// Self-test of the structural-editing engine (resources/public/paredit.js) and of the key drill's cards.
//   node test/js/paredit-test.mjs deck.json     (lein test writes the deck as JSON and runs this)
// Exits with 1 and prints every failure.
import { createRequire } from 'node:module';
import fs from 'node:fs';
const Paredit = createRequire(import.meta.url)('../../resources/public/paredit.js');

let failures = 0;
const fail = (msg) => { failures++; console.log('FAIL  ' + msg); };
const run = (commands, marked) => {
  let s = Paredit.fromMarked(marked);
  for (const c of commands) {
    const r = Paredit.apply(c, s.text, s.cursor);
    if (!r) return null;
    s = r;
  }
  return s;
};
const show = (s) => (s ? JSON.stringify(s.text) : 'nothing happened');

// --- the engine, on cases that the deck does not cover ---------------------------------------
const cases = [
  // [command, before, expected text]
  ['slurp-forward', '(a |b) [c d] e', '(a b [c d]) e'],
  ['slurp-forward', '(a (b |c)) d', null],                 // nothing after the inner list, inside its parent
  ['slurp-forward', '(a (b |c) d)', '(a (b c d))'],
  ['slurp-forward', '(a |b) "x y" z', '(a b "x y") z'],
  ['slurp-forward', "(a |b) 'c d", "(a b 'c) d"],
  ['slurp-forward', '(a |b)', null],
  ['barf-forward', '(a |b)', '(a) b'],
  ['barf-forward', '(|a)', '() a'],
  ['barf-forward', '(a (b |c d))', '(a (b c) d)'],
  ['barf-forward', '()', null],
  ['slurp-backward', 'x (a |b)', '(x a b)'],
  ['slurp-backward', '(|a)', null],
  ['barf-backward', '(|a)', 'a ()'],
  ['barf-backward', '(a |b)', 'a (b)'],
  ['splice', '(a [|b c] d)', '(a b c d)'],
  ['splice', '(|a)', 'a'],
  ['splice', '(a #(|b c))', '(a b c)'],
  ['raise', '(a [|b c] d)', '[b c]'],
  ['raise', '(|a b)', null],
  ['split', '(a |b)', '(a) (b)'],
  ['split', '[a b| c]', '[a b] [c]'],
  ['split', '(a "x| y")', null],
  ['join', '[a] |[b]', '[a b]'],
  ['join', '() |(a)', '(a)'],
  ['join', '(a) |[b]', null],
  ['kill', '(a |b (c d))', '(a )'],
  ['kill', '(a (b |c) d)', '(a (b ) d)'],
  ['wrap-paren', '|a b', '(a) b'],
  ['wrap-paren', '(x ab|c d)', '(x (abc) d)'],
  ['wrap-paren', '(x |)', '(x ())'],
  ['wrap-square', '(f |(a b) c)', '(f [(a b)] c)'],
  ['wrap-quotes', '(f |x)', '(f "x")'],
  ['forward', '(a |"x y" b)', '(a "x y" b)'],
  ['forward', '(a "x| y" b)', '(a "x y" b)'],
  ['forward', '(a b)|', null],
  ['backward', '|(a b)', null],
  ['backward', '(|a b)', '(a b)'],
];
for (const [command, before, expected] of cases) {
  const got = run([command], before);
  const ok = expected === null ? got === null : got !== null && got.text === expected;
  if (!ok) fail(`${command} on ${before}: expected ${expected === null ? 'nothing' : JSON.stringify(expected)}, got ${show(got)}`);
}

// cursor results of the movement commands
for (const [command, before, after] of [
  ['forward', '(a |"x y" b)', '(a "x y"| b)'],
  ['forward', '(a "x| y" b)', '(a "x y"| b)'],
  ['backward', '(|a b)', '|(a b)'],
  ['backward', '(a "x| y" b)', '(a |"x y" b)'],
]) {
  const got = run([command], before);
  const want = Paredit.fromMarked(after);
  if (!got || got.text !== want.text || got.cursor !== want.cursor) fail(`${command} on ${before}: cursor ${got && got.cursor}, wanted ${want.cursor}`);
}

// --- the keys ---------------------------------------------------------------------------------
const key = (code, mods = {}) => ({ code, ctrlKey: !!mods.ctrl, altKey: !!mods.alt, shiftKey: !!mods.shift, metaKey: !!mods.meta });
const keyCases = [
  [key('KeyK', { alt: true, shift: true }), 'slurp-forward'],
  [key('KeyK', { ctrl: true, alt: true }), 'barf-backward'],
  [key('KeyJ', { alt: true, shift: true }), 'barf-forward'],
  [key('KeyJ', { ctrl: true, alt: true }), 'slurp-backward'],
  [key('KeyS', { alt: true }), 'splice'],
  [key('KeyS', { alt: true, shift: true }), 'split'],
  [key('KeyS', { ctrl: true, shift: true }), 'join'],
  [key('KeyR', { alt: true }), 'raise'],
  [key('KeyD', { alt: true }), 'kill'],
  [key('Digit9', { ctrl: true, shift: true }), 'wrap-paren'],
  [key('BracketLeft', { ctrl: true }), 'wrap-square'],
  [key('BracketLeft', { ctrl: true, shift: true }), 'wrap-curly'],
  [key('Quote', { ctrl: true, shift: true }), 'wrap-quotes'],
  [key('ArrowRight', { ctrl: true }), 'forward'],
  [key('ArrowLeft', { ctrl: true }), 'backward'],
  [key('KeyK'), null],                                   // a plain letter is not a command
  [key('KeyK', { alt: true }), null],                    // a modifier too few
  [key('KeyK', { alt: true, shift: true, ctrl: true }), null], // a modifier too many
  [key('KeyK', { alt: true, shift: true, meta: true }), null], // Super belongs to the window manager
];
for (const [event, want] of keyCases) {
  const got = Paredit.commandFor(event);
  if (got !== want) fail(`key ${JSON.stringify(event)}: expected ${want}, got ${got}`);
}
const shortcuts = Object.entries(Paredit.COMMANDS).map(([n, c]) => c.keys + ' ' + n);
if (new Set(Object.values(Paredit.COMMANDS).map((c) => [c.code, c.ctrl, c.alt, c.shift].join())).size !== Object.keys(Paredit.COMMANDS).length)
  fail('two commands share one key: ' + shortcuts.join(', '));

// --- the cards ----------------------------------------------------------------------------------
const deckFile = process.argv[2];
let cardCount = 0;
if (deckFile) {
  const deck = JSON.parse(fs.readFileSync(deckFile, 'utf8'));
  const ids = new Set();
  for (const card of deck.cards) {
    cardCount++;
    const name = `card ${card.id}`;
    if (ids.has(card.id)) fail(`${name}: duplicate id`);
    ids.add(card.id);
    for (const field of ['task', 'before', 'after', 'commands']) if (!card[field] || !card[field].length) fail(`${name}: no ${field}`);
    if (!card.before || !card.before.includes('|')) { fail(`${name}: the start has no cursor marker`); continue; }
    const unknown = card.commands.filter((c) => !Paredit.COMMANDS[c]);
    if (unknown.length) { fail(`${name}: unknown command ${unknown}`); continue; }
    const goal = Paredit.fromMarked(card.after);
    const end = run(card.commands, card.before);
    if (!end || !Paredit.reaches(end, goal)) fail(`${name}: ${card.commands} on ${card.before} gives ${show(end)}, wanted ${card.after}`);
    // the card must drill its own command: no other single command, and no shorter run, may reach the goal
    for (const other of Object.keys(Paredit.COMMANDS)) {
      if (other === card.commands[0]) continue;
      const r = run([other], card.before);
      if (r && Paredit.reaches(r, goal)) fail(`${name}: ${other} also reaches the goal`);
    }
    for (let n = 1; n < card.commands.length; n++) {
      const r = run(card.commands.slice(0, n), card.before);
      if (r && Paredit.reaches(r, goal)) fail(`${name}: ${n} key presses are enough, not ${card.commands.length}`);
    }
    if (card.before.replace('|', '') === Paredit.fromMarked(card.after).text && goal.cursor === null) fail(`${name}: nothing to do`);
  }
}

console.log(failures ? `${failures} FAILED` : `ok: ${cases.length} engine cases, ${keyCases.length} key cases, ${cardCount} cards`);
process.exit(failures ? 1 : 0);
