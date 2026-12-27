// Browser test of the course pages: drives headless Chromium through the Chrome DevTools Protocol
// (Node 22+, no packages) and uses the editor, the buttons and the keys like a learner.
//
//   COURSE_PROGRESS=/tmp/test-progress.edn lein run 8101        # a server whose progress file is a scratch one
//   node test/browser/editor-test.mjs http://127.0.0.1:8101     # then this
//
// It marks exercises as solved, so never point it at a server that uses your real progress.edn.
// Environment: CHROMIUM (the browser to use, default "chromium"), SHOT (path for a screenshot).
import { spawn } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const BASE = process.argv[2] || 'http://127.0.0.1:8101';
const PROFILE = fs.mkdtempSync(path.join(os.tmpdir(), 'course-browser-test-'));
const SHOT = process.env.SHOT;
const PORT = 9333;
const chrome = spawn(process.env.CHROMIUM || 'chromium',
  ['--headless=new', '--no-sandbox', '--disable-gpu', `--remote-debugging-port=${PORT}`,
   `--user-data-dir=${PROFILE}`, '--window-size=1100,1400', 'about:blank'], { stdio: 'ignore' });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

let targets;
for (let i = 0; i < 60; i++) {
  try { targets = await (await fetch(`http://127.0.0.1:${PORT}/json/list`)).json(); if (targets.length) break; } catch {}
  await sleep(250);
}
const page = targets.find((t) => t.type === 'page');
const ws = new WebSocket(page.webSocketDebuggerUrl);
await new Promise((r) => ws.addEventListener('open', r));
let id = 0; const pending = new Map(); const events = [];
ws.addEventListener('message', (ev) => {
  const m = JSON.parse(ev.data);
  if (m.id && pending.has(m.id)) { const p = pending.get(m.id); pending.delete(m.id); m.error ? p.rej(new Error(JSON.stringify(m.error))) : p.res(m.result); }
  else if (m.method) events.push(m);
});
const send = (method, params = {}) => new Promise((res, rej) => { const i = ++id; pending.set(i, { res, rej }); ws.send(JSON.stringify({ id: i, method, params })); });
const ev = async (expression) => {
  const r = await send('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true });
  if (r.exceptionDetails) throw new Error('page error: ' + JSON.stringify(r.exceptionDetails.exception?.description || r.exceptionDetails));
  return r.result.value;
};
await send('Page.enable'); await send('Runtime.enable'); await send('Log.enable');

let passed = 0, failed = 0;
const check = (name, ok, detail = '') => { (ok ? passed++ : failed++); console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${ok ? '' : '   <-- ' + detail}`); };
const waitFor = async (expr, ms = 20000) => { const t0 = Date.now(); while (Date.now() - t0 < ms) { if (await ev(expr)) return true; await sleep(150); } return false; };
const load = async (path) => { events.length = 0; await send('Page.navigate', { url: BASE + path }); await waitFor('document.readyState === "complete"'); await sleep(300); };
const key = async (k, extra = {}) => { await send('Input.dispatchKeyEvent', { type: 'keyDown', key: k, ...extra }); await send('Input.dispatchKeyEvent', { type: 'keyUp', key: k, ...extra }); };
const typeText = async (s) => { for (const ch of s) { await send('Input.dispatchKeyEvent', { type: 'keyDown', key: ch, text: ch, unmodifiedText: ch }); await send('Input.dispatchKeyEvent', { type: 'keyUp', key: ch }); } };
const CM = (n) => `document.querySelectorAll('section.exercise')[${n}].querySelector('.CodeMirror').CodeMirror`;
const focus = async (n, text = '') => { await ev(`(() => { const cm = ${CM(n)}; cm.setValue(${JSON.stringify(text)}); cm.focus(); cm.setCursor(cm.lineCount(), 0); })()`); await sleep(100); };
const value = (n) => ev(`${CM(n)}.getValue()`);

// ---------------------------------------------------------------------------------------------
await load('/lesson/clojure/01-hello-clojure');
const errors = events.filter((e) => e.method === 'Runtime.exceptionThrown'
  || (e.method === 'Runtime.consoleAPICalled' && e.params.type === 'error')
  || (e.method === 'Log.entryAdded' && e.params.entry.level === 'error'));
check('page loads with no JavaScript errors and no failed requests', errors.length === 0, JSON.stringify(errors.map((e) => e.params).slice(0, 2)).slice(0, 300));
check('every exercise has an editor (7 on this page)', (await ev(`document.querySelectorAll('.CodeMirror').length`)) === 7);
check('the plain textarea is hidden behind it', await ev(`getComputedStyle(document.querySelector('textarea.code')).display === 'none'`));

// --- colours
const tokens = await ev(`[...document.querySelectorAll('section.exercise')[0].querySelectorAll('.CodeMirror-line span[class*="cm-"]')].map(s => s.className.replace('cm-','') + ':' + s.textContent).slice(0, 8)`);
check('the starter code in the editor is coloured', tokens.length >= 3, JSON.stringify(tokens));
console.log('      first tokens:', JSON.stringify(tokens));
const staticBlocks = await ev(`document.querySelectorAll('.theory pre code.language-clojure span[class*="cm-"]').length`);
check('code blocks in the lesson text are coloured too', staticBlocks > 50, String(staticBlocks));
check('and their text is unchanged', await ev(`document.querySelector('.theory pre code.language-clojure').textContent.trim() === '(println "Hello, Clojure!")'`));

// --- bracket matching
await ev(`(() => { const cm = ${CM(0)}; cm.setValue('(a [b] c)'); cm.focus(); cm.setCursor({line: 0, ch: 0}); })()`); await sleep(150);
check('matching brackets are highlighted: ( and its )', (await ev(`document.querySelectorAll('.CodeMirror-matchingbracket').length`)) === 2);
await ev(`${CM(0)}.setCursor({line: 0, ch: 3})`); await sleep(150);
check('the pair [ ] next to the cursor is highlighted', (await ev(`[...document.querySelectorAll('.CodeMirror-matchingbracket')].map(e => e.textContent).join('')`)) === '[]');
await ev(`${CM(0)}.setValue('(a ]'); ${CM(0)}.setCursor({line: 0, ch: 0})`); await sleep(150);
check('an unmatched bracket is flagged', (await ev(`document.querySelectorAll('.CodeMirror-nonmatchingbracket').length`)) >= 1);

// --- typing with brackets that close themselves
await focus(0); await typeText('(foo [1 2])');
check('typing ( [ ] ) gives balanced brackets, with no doubled closers', (await value(0)) === '(foo [1 2])', JSON.stringify(await value(0)));
await focus(0); await typeText('(str "hi")');
check('a " closes itself and typing the closing " goes over it', (await value(0)) === '(str "hi")', JSON.stringify(await value(0)));
await focus(0); await typeText("'(1 2)");
check("the quote character ' does not pair up (it is Clojure's quote)", (await value(0)) === "'(1 2)", JSON.stringify(await value(0)));

// --- Parinfer
await focus(0); await typeText('(defn f [x');
check('Parinfer closes what you open', (await value(0)) === '(defn f [x])', JSON.stringify(await value(0)));
await focus(0); await typeText('(let [a 1'); await key('Enter', { code: 'Enter', windowsVirtualKeyCode: 13, text: '\r' });
await typeText('b 2]'); await key('Enter', { code: 'Enter', windowsVirtualKeyCode: 13, text: '\r' });
await typeText('(+ a b'); await sleep(200);
check('indented lines stay inside the form, and the closers follow',
  /^\(let \[a 1\n +b 2\]\n +\(\+ a b\)\)$/.test(await value(0)), JSON.stringify(await value(0)));
await ev(`document.getElementById('parinfer').click()`);
await focus(0); await typeText('(a');
check('with Parinfer off the brackets still close themselves', (await value(0)) === '(a)', JSON.stringify(await value(0)));
await ev(`document.getElementById('parinfer').click()`);

// --- structure: colours by depth, the form at the cursor, the parts panel
await ev(`(() => { const cm = ${CM(0)}; cm.setValue('(defn f [x]\\n  (if (pos? x) x (- x)))'); cm.focus(); cm.setCursor({line: 1, ch: 6}); })()`); await sleep(200);
check('brackets are coloured by depth', (await ev(`new Set([...document.querySelectorAll('section.exercise')[0].querySelectorAll('[class*="cm-rb"]')].map(e => e.className.match(/cm-rb\\d/)[0])).size`)) === 3);
check('a bracket and its pair have the same colour', (await ev(`(() => { const e = [...document.querySelectorAll('section.exercise')[0].querySelectorAll('.CodeMirror-line .cm-bracket')]; return e[0].className.match(/cm-rb\\d/)[0] === e[e.length - 1].className.match(/cm-rb\\d/)[0]; })()`)));
check('the form around the cursor is shaded', (await ev(`document.querySelectorAll('section.exercise')[0].querySelectorAll('.cm-form-in').length`)) >= 1);
const panelText = await ev(`document.querySelectorAll('section.exercise')[0].querySelector('.structure-panel').textContent`);
check('the panel names the form and its parts', panelText.includes('defn f') && panelText.includes('You are in') , panelText);
await ev(`document.querySelectorAll('section.exercise')[0].querySelector('.structure-panel .parts li').dispatchEvent(new MouseEvent('click', {bubbles: true}))`); await sleep(100);
check('a click on a part selects it in the editor', (await ev(`${CM(0)}.getSelection()`)) === 'if', await ev(`${CM(0)}.getSelection()`));
await ev(`document.getElementById('structure').click()`); await sleep(100);
check('the Structure switch turns the colours and the panel off', (await ev(`getComputedStyle(document.querySelectorAll('section.exercise')[0].querySelector('.structure-panel')).display`)) === 'none');
await ev(`document.getElementById('structure').click()`);
const blockColours = await ev(`document.querySelectorAll('.theory pre code [class*="cm-rb"]').length`);
check('code blocks in the lesson text get the depth colours too', blockColours > 0, String(blockColours));

// --- keys
await focus(0); await key('Tab', { code: 'Tab', windowsVirtualKeyCode: 9 });
check('Tab inserts two spaces', (await value(0)) === '  ', JSON.stringify(await value(0)));
await focus(0); await typeText('(defn f [x]'); await key('Enter', { code: 'Enter', windowsVirtualKeyCode: 13, text: '\r' });
check('Enter indents the next line', (await ev(`${CM(0)}.getLine(1)`)).startsWith('  '), JSON.stringify(await value(0)));

// --- run, check, ctrl+enter, shift+enter against the real server
const solution = async (path) => (await fetch(`${BASE}/api/solution/${path}`)).text();
await ev(`window.confirm = () => true`);
const s1 = await solution('clojure/01-hello-clojure/01-average');
await ev(`${CM(0)}.setValue(${JSON.stringify(s1)})`);
await ev(`document.querySelectorAll('section.exercise')[0].querySelector('button.check').click()`);
check('the Check button sends the editor text and shows PASS', await waitFor(`!!document.querySelectorAll('section.exercise')[0].querySelector('.output .pass')`));
check('and marks the exercise solved', await ev(`!document.querySelectorAll('section.exercise')[0].querySelector('.badge').hidden`));

const s2 = await solution('clojure/01-hello-clojure/02-whole-hours');
await focus(1, s2);
await key('Enter', { code: 'Enter', windowsVirtualKeyCode: 13, modifiers: 2 });
check('Ctrl+Enter checks the exercise', await waitFor(`!!document.querySelectorAll('section.exercise')[1].querySelector('.output .pass')`));

await focus(2, '(+ 1 2)');
await key('Enter', { code: 'Enter', windowsVirtualKeyCode: 13, modifiers: 8 });
check('Shift+Enter runs the code', await waitFor(`document.querySelectorAll('section.exercise')[2].querySelector('.output')?.textContent.includes('=> 3')`));

await focus(3, '(defn greeting [name] nil)');
await ev(`document.querySelectorAll('section.exercise')[3].querySelector('button.check').click()`);
check('a wrong answer shows "Not yet" with the reason', await waitFor(`document.querySelectorAll('section.exercise')[3].querySelector('.output .fail')?.textContent.includes('expected')`));

// --- Steps
await focus(4, '(->> [1 2 3] (map inc) (reduce +))');
await ev(`document.querySelectorAll('section.exercise')[4].querySelector('button.steps').click()`);
check('Steps shows the value after each stage',
  await waitFor(`[...document.querySelectorAll('section.exercise')[4].querySelectorAll('.steps tr')].map(r => r.cells[1].textContent).join('|') === '[1 2 3]|(2 3 4)|9'`));

// --- hints and solutions are coloured
await ev(`document.querySelectorAll('section.exercise')[0].querySelector('button.solution').click()`);
check('the solution is shown, coloured, with its text intact',
  await waitFor(`document.querySelectorAll('section.exercise')[0].querySelectorAll('.solution-box pre code span[class*="cm-"]').length > 3`)
  && (await ev(`document.querySelectorAll('section.exercise')[0].querySelector('.solution-box code').textContent.trim()`)) === s1.trim());
await ev(`document.querySelectorAll('section.exercise')[0].querySelector('button.hint').click()`);
check('a hint appears', await waitFor(`document.querySelectorAll('section.exercise')[0].querySelectorAll('.hint-list li').length === 1`));

// --- reset, and drafts that survive a reload
await ev(`document.querySelectorAll('section.exercise')[0].querySelector('button.reset').click()`); await sleep(200);
const starter0 = await ev(`document.querySelectorAll('section.exercise')[0].querySelector('textarea.code').dataset.starter`);
check('Reset restores the starter code', (await value(0)) === starter0);
await ev(`${CM(3)}.setValue('(def draft-test 123)')`); await sleep(100);
await load('/lesson/clojure/01-hello-clojure');
check('a draft survives a reload', (await value(3)) === '(def draft-test 123)', JSON.stringify(await value(3)));

// --- the Scratchpad
await load('/scratch');
await ev(`document.querySelector('.scratch .CodeMirror').CodeMirror.setValue('(def a 2)\\n; note\\n(* a 21)')`);
await ev(`document.querySelector('.scratch .run').click()`);
check('the Scratchpad shows a result for every expression',
  await waitFor(`[...document.querySelectorAll('.scratch .output pre.value')].map(e => e.textContent).join('|').endsWith('=> 42')
                 && document.querySelectorAll('.scratch .output .result').length === 2`));
await load('/scratch');
check('and keeps the text between visits',
  (await ev(`document.querySelector('.scratch .CodeMirror').CodeMirror.getValue()`)).startsWith('(def a 2)'));

// --- the other kinds of pages load without errors
const noErrors = () => events.filter((e) => e.method === 'Runtime.exceptionThrown'
  || (e.method === 'Runtime.consoleAPICalled' && e.params.type === 'error')
  || (e.method === 'Log.entryAdded' && e.params.entry.level === 'error'));
await load('/');
check('the contents page loads cleanly', noErrors().length === 0, JSON.stringify(noErrors().map((e) => e.params).slice(0, 1)).slice(0, 200));
await load('/lesson/clojure/core-async');
check('the core.async page has 18 editors and loads cleanly',
  (await ev(`document.querySelectorAll('.CodeMirror').length`)) === 18 && noErrors().length === 0,
  String(await ev(`document.querySelectorAll('.CodeMirror').length`)));
check('its explanations are coloured', (await ev(`document.querySelectorAll('.explanation pre code span[class*="cm-"]').length`)) > 100);
await load('/lesson/clojure/21-conclusion');
check('the Conclusion (no exercises) loads cleanly', noErrors().length === 0 && (await ev(`document.querySelectorAll('.CodeMirror').length`)) === 0);
await load('/lesson/clojure/16-interoperating-with-java');
check('a lesson with Java code blocks keeps them uncoloured and loads cleanly',
  noErrors().length === 0 && (await ev(`document.querySelectorAll('pre code.language-java span[class*="cm-"]').length`)) === 0);

// --- the structural editing drill (keys)
const press = async (code, k, mods = {}) => {
  const modifiers = (mods.alt ? 1 : 0) | (mods.ctrl ? 2 : 0) | (mods.shift ? 8 : 0);
  await send('Input.dispatchKeyEvent', { type: 'rawKeyDown', code, key: k, modifiers });
  await send('Input.dispatchKeyEvent', { type: 'keyUp', code, key: k, modifiers });
};
const pressCommand = async (name) => {
  const c = await ev(`(() => { const c = Paredit.COMMANDS[${JSON.stringify(name)}]; return { code: c.code, ctrl: c.ctrl, alt: c.alt, shift: c.shift }; })()`);
  await press(c.code, c.code.replace(/^Key/, ''), c);
};
const card = (expr) => ev(`(() => { const s = [...document.querySelectorAll('section.card')].find((x) => !x.hidden); return ${expr}; })()`);
const solveCurrent = async () => {
  const commands = (await card('s.dataset.commands')).split(',');
  for (const c of commands) await pressCommand(c);
};
await load('/gym/structural-editing');
await ev(`localStorage.setItem('courseVimKeys', 'no')`); // the first round uses the Cursive shortcuts
await load('/gym/structural-editing');
check('the key drill loads cleanly', noErrors().length === 0, JSON.stringify(noErrors().map((e) => e.params).slice(0, 1)).slice(0, 300));
check('it shows the first card of ten, with the text and its cursor',
  (await ev(`document.querySelector('.position').textContent`)) === 'Card 1 of 10'
  && (await card(`s.querySelector('.CodeMirror').CodeMirror.getValue() === s.dataset.before.replace('|', '')`)));
await card(`s.querySelector('.CodeMirror').CodeMirror.focus()`);
const firstCommands = (await card('s.dataset.commands')).split(',');
for (const c of firstCommands.slice(0, -1)) await pressCommand(c);
check('a command that is not the last step shows its name and leaves the card open',
  firstCommands.length === 1 || (await card(`s.querySelector('.next').hidden`)));
await pressCommand(firstCommands.at(-1));
check('the right keys reach the goal: "Right", and Next appears',
  (await card(`s.querySelector('.output').textContent.startsWith('Right')`)) && !(await card(`s.querySelector('.next').hidden`)));
check('the editor now holds the goal text', await card(`s.querySelector('.CodeMirror').CodeMirror.getValue() === s.dataset.after.replace('|', '')`));
await press('Enter', 'Enter');
check('Enter moves to the next card', (await ev(`document.querySelector('.position').textContent`)) === 'Card 2 of 10');
for (let i = 2; i <= 10; i++) { await card(`s.querySelector('.CodeMirror').CodeMirror.focus()`); await solveCurrent(); await press('Enter', 'Enter'); }
check('ten right cards end the round with 10 of 10',
  (await ev(`document.querySelector('.done').hidden`)) === false
  && (await ev(`document.querySelector('.score').textContent`)).startsWith('10 of 10')
  && (await ev(`document.querySelectorAll('.cheatsheet tr').length`)) === 16,
  await ev(`document.querySelector('.score').textContent`));
const row = async () => ev(`fetch('/gym').then((r) => r.text()).then((t) => t.split('/gym/structural-editing')[1].split('</tr>')[0].replace(/<[^>]+>/g, ' ').replace(/\\s+/g, ' '))`);
check('the hits were kept: ten cards resting, ten new', /\b20 10 10 0\b/.test(await row()) || /\b20 10 0 10\b/.test(await row()), await row());

await load('/gym/structural-editing');
await card(`s.querySelector('.CodeMirror').CodeMirror.focus()`);
const wrongName = (await card('s.dataset.commands')).split(',')[0] === 'raise' ? 'kill' : 'raise';
for (let i = 0; i < (await card('s.dataset.commands.split(",").length')); i++) await pressCommand(wrongName);
check('the wrong keys, used up, are a miss: an error line, and Next appears',
  (await card(`s.querySelector('.output .error') !== null`)) && !(await card(`s.querySelector('.next').hidden`)), await card(`s.querySelector('.output').textContent`));
await press('Enter', 'Enter');
check('a missed card is not finished by Enter (it needs Next)', (await ev(`document.querySelector('.position').textContent`)) === 'Card 1 of 10');
await card(`s.querySelector('.next').click()`);
check('Next goes on, and the missed card has been put back into the round',
  (await ev(`document.querySelector('.position').textContent`)) === 'Card 2 of 11');
await card(`s.querySelector('.peek').click()`);
check('Show keys lists the keys of the card', (await card(`s.querySelector('.peeked').textContent.length > 3`)));
// Vim keys: the round is played by typing characters
const typeVim = async (seq) => {
  for (const ch of seq) {
    const spec = await ev(`JSON.stringify(Paredit.codeOf(${JSON.stringify(ch)}))`).then(JSON.parse);
    await press(spec.code, ch, { shift: spec.shift });
  }
};
const solveVim = async () => {
  const names = (await card('s.dataset.commands')).split(',');
  for (const n of names) {
    const vim = await ev(`Paredit.COMMANDS[${JSON.stringify(n)}].vim`);
    if (vim) await typeVim(vim); else await pressCommand(n); // no Vim key: the Cursive shortcut
  }
};
await load('/gym/structural-editing');
await ev(`localStorage.removeItem('courseVimKeys')`);
await load('/gym/structural-editing');
check('Vim keys are on by default', await ev(`document.getElementById('vimkeys').checked`));
check('the IdeaVim lines are on the page', (await ev(`document.querySelector('.ideavimrc').textContent`)).includes('nmap >) <Action>(:cursive.actions.paredit/slurp-forwards)'));
await card(`s.querySelector('.CodeMirror').CodeMirror.focus()`);
await typeVim('>x');
check('a wrong Vim key is not a command, and says so', (await card(`s.querySelector('.output').textContent`)).includes('no command'), await card(`s.querySelector('.output').textContent`));
await load('/gym/structural-editing');
for (let i = 1; i <= 10; i++) { await card(`s.querySelector('.CodeMirror').CodeMirror.focus()`); await solveVim(); await press('Enter', 'Enter'); }
check('a round played with the Vim keys ends with 10 of 10',
  (await ev(`document.querySelector('.done').hidden`)) === false && (await ev(`document.querySelector('.score').textContent`)).startsWith('10 of 10'),
  await ev(`document.querySelector('.score').textContent`));
await load('/gym/structural-editing');
const keysOf = (c) => ev(`Paredit.commandFor({ code: ${JSON.stringify(c.code)}, ctrlKey: ${c.ctrl}, altKey: ${c.alt}, shiftKey: ${c.shift} })`);
check('physical keys are used: the same key with another letter on it still maps', (await keysOf({ code: 'KeyK', ctrl: false, alt: true, shift: true })) === 'slurp-forward');

// --- a picture
await load('/lesson/clojure/01-hello-clojure');
await ev(`(() => { const cm = ${CM(0)}; cm.setValue(${JSON.stringify(s1)}); cm.focus(); cm.setCursor({line: 1, ch: 2}); document.querySelectorAll('section.exercise')[0].scrollIntoView(); })()`);
await sleep(300);
if (SHOT) {
  const shot = await send('Page.captureScreenshot', { format: 'png' });
  fs.writeFileSync(SHOT, Buffer.from(shot.data, 'base64'));
}

console.log(`\n${passed} passed, ${failed} failed`);
ws.close(); chrome.kill(); fs.rmSync(PROFILE, { recursive: true, force: true });
process.exit(failed ? 1 : 0);
