// Self-test of the structure help (resources/public/structure.js): which form is the cursor in, and what are its parts.
//   node test/js/structure-test.mjs      (lein test runs it)
import { createRequire } from 'node:module';
const S = createRequire(import.meta.url)('../../resources/public/structure.js');

let failures = 0;
const fail = (msg) => { failures++; console.log('FAIL  ' + msg); };
const same = (name, got, want) => { if (JSON.stringify(got) !== JSON.stringify(want)) fail(`${name}\n   got  ${JSON.stringify(got)}\n   want ${JSON.stringify(want)}`); };

// "(a |b)" marks the cursor with |
const at = (marked) => { const i = marked.indexOf('|'); return S.info(marked.slice(0, i) + marked.slice(i + 1), i); };
const roles = (r) => r.form.parts.map((p) => p.role + '=' + p.text);

let r = at('(defn leaky-relu [alpha x]\n  (if (pos? x) x (* alpha |x)))');
same('breadcrumb', r.crumbs.map((c) => c.label), ['defn leaky-relu', 'if', '*']);
same('the form is a call of *', [r.form.kind, r.form.head], ['call', '*']);

r = at('(if (pos? x) |x (* alpha x))');
same('if: roles of the parts', roles(r), ['function=if', 'test=(pos? x)', 'then=x', 'else=(* alpha x)']);
same('if: help', r.form.help, 'picks one of two things, by a test');
same('if: summary', r.form.summary, 'A call of if, with 3 arguments');

r = at('(let [a 1 b (inc a)] (+ a b) |)');
same('let: bindings and body', roles(r), ['function=let', 'bindings=[a 1 b (inc a)]', 'body=(+ a b)']);
same('before a ( the cursor is in the form around it', roles(at('(let [a 1] |(+ a b))')), ['function=let', 'bindings=[a 1]', 'body=(+ a b)']);
r = at('(let [a 1 |b (inc a)] (+ a b))');
same('let bindings vector: names and values', roles(r), ['name=a', 'value=1', 'name=b', 'value=(inc a)']);
same('let bindings: where you are', r.crumbs.map((c) => c.label), ['let', '[ … ]']);
same('inside the let bindings', roles(at('(let [|a 1] (+ a b))')), ['name=a', 'value=1']);
same('the call in the body', roles(at('(let [a 1] (+ a |b))')), ['function=+', 'arg 1=a', 'arg 2=b']);

r = at('(defn add "Adds." [a b] |(+ a b))');
same('defn with a docstring', roles(at('(defn add "Adds." [a b] (+ a b) |)')), ['function=defn', 'name=add', 'docstring="Adds."', 'params=[a b]', 'body=(+ a b)']);
same('defn: params vector', roles(at('(defn add [a| b] (+ a b))')), ['param=a', 'param=b']);
same('fn: roles', roles(at('(fn [x] (* x x) |)')), ['function=fn', 'params=[x]', 'body=(* x x)']);
same('cond: tests and results', roles(at('(cond (< x 0) :neg :else| :pos)')), ['function=cond', 'test=(< x 0)', 'result=:neg', 'test=:else', 'result=:pos']);
same('thread-first', roles(at('(-> m (assoc :a 1) (dissoc :b) |)')).slice(0, 3), ['function=->', 'value=m', 'step=(assoc :a 1)']);

same('a map: keys and values', roles(at('{:a 1 :b |2}')), ['key=:a', 'value=1', 'key=:b', 'value=2']);
same('a map: summary', at('{:a 1 :b |2}').form.summary, 'A map of 2 entries');
same('a vector: items', roles(at('[1 |2 3]')), ['item=1', 'item=2', 'item=3']);
same('a set', at('#{1 |2}').form.kind, 'set');
same('a keyword call', at('(:name |person)').form.kind, 'keyword-call');
same('a quoted list is data', at("'(1 |2)").form.kind, 'quoted');
same('a short function', at('#(inc |%)').form.kind, 'short-fn');
same('an empty pair', at('(|)').form.kind, 'empty');

// where the cursor is
same('before the ( is outside', at('|(a b)').form, null);
same('right after the ( is inside', at('(|a b)').form.kind, 'call');
same('right after the ) still means that form', at('(a b)|').crumbs.length, 1);
same('between two forms is outside', at('(a)| (b)').crumbs.length, 1);
same('in a nested form: right after the inner )', at('(a (b c)|)').crumbs.map((c) => c.label), ['a', 'b']);
same('outside everything', at('|').form, null);

// brackets in strings and comments do not count
same('a ) in a string', at('(str ")" |x)').form.parts.length, 3);
same('a ( in a comment', at('(a ; (\n |b)').form.parts.length, 2);
same('a character literal', at('(f \\( |x)').form.parts.length, 3);

// an unclosed form still works (while typing)
r = at('(if (pos? x) |x');
same('unclosed: it is still the if', [r.form.kind, r.form.head, r.form.close], ['call', 'if', null]);

// the colours: each bracket has the depth of its pair; strings, comments and character literals have none
const depths = (text) => S.brackets(text).map((b) => b.i + ':' + b.d);
same('brackets: depths', depths('(a [b {c}])'), ['0:0', '3:1', '6:2', '8:2', '9:1', '10:0']);
same('brackets: one in a string is skipped', depths('(a ")" b)'), ['0:0', '8:0']);
same('brackets: one in a comment is skipped', S.brackets('(a) ; ((\n(b)').map((b) => b.d), [0, 0, 0, 0]);
same('brackets: a character literal', depths('(f \\( x)'), ['0:0', '7:0']);
same('brackets: an unclosed form has only the opening ones', depths('(a [b'), ['0:0', '3:1']);
same('brackets: a stray closer is skipped', depths('(a)) (b)'), ['0:0', '2:0', '5:0', '7:0']);
same('brackets: a string over two lines', depths('(a "x\n)" b)'), ['0:0', '10:0']);

if (failures) { console.log(failures + ' failed'); process.exit(1); }
console.log('structure: all passed');
