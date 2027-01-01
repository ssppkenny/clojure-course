# Clojure course

An interactive Clojure course that runs on your own machine. Every exercise is checked by running your code on a
real JVM Clojure.

The order of the topics was inspired by the chapters of *Getting Clojure* by Russ Olsen, which is a very good book and
well worth reading alongside. The lessons, the examples and the exercises here are original text written for this
course, and there is a lesson on core.async that the book does not have.

## Run it

```
lein run            # then open http://127.0.0.1:8080/
lein run 9000       # another port
COURSE_RELOAD=1 lein run    # re-read the lessons from disk on every request (for writing content)
```

The server listens on `127.0.0.1` only. **Your code runs unsandboxed** in a separate worker JVM, with the same
rights as you, so don't expose the port to other machines.

Each lesson page has the theory and a set of exercises. For each exercise you can **Run** your code (it shows
what was printed and the value of the last expression), **Check** it (it runs the exercise's checks, each with a
time limit), ask for **hints** one at a time, and look at the **solution**. Your drafts are kept in the browser
and your progress in `progress.edn` (not committed).

The editor colours Clojure code and highlights the bracket next to the cursor and its partner (red when it has
none); double quotes close themselves. **Shift+Enter** runs, **Ctrl+Enter** (or Cmd+Enter) checks, and
**Tab** indents. It is CodeMirror 5, bundled in `resources/public/vendor/` so that the course works offline.

**Steps** shows the value after each stage of your `->` and `->>` pipelines. If your pipeline is inside a function that
your code doesn't call, it uses the calls made by the exercise's checks.

[Parinfer](https://shaunlebron.github.io/parinfer/) is on in every editor: you indent, and it places the closing
brackets (shown dimmed). **Tab** and **Shift+Tab** move a line into or out of the form above it. The **Parinfer**
checkbox at the top of a page turns it off, and brackets then close themselves as you type them.

**Structure** is on too, and helps you see which bracket goes with which. Every pair of brackets has a colour by its
depth (six colours, repeating), so a `(` and its `)` have the same colour, also in the code blocks of the lessons. The
form around the cursor is shaded yellow, with its two brackets marked, and the form around that is shaded blue. A panel
under the editor says where you are (`defn leaky-relu › if`), what kind of form it is, and lists its parts with their
roles (the test, the then and the else of an `if`; the names and values of a `let`). Point at a part to see it in the
code, click it to select it. The **Structure** checkbox at the top of a page turns it all off. The reading of the
forms is `resources/public/structure.js`, on top of the parser in `paredit.js`.

## The Scratchpad

`http://127.0.0.1:8080/scratch` is for trying small things. **Shift+Enter** runs the pad and every expression shows its
own result and output; **Steps** works as in the exercises. Each run starts fresh and has a time limit of five seconds.
`str/`, `set/` and `doc` are ready to use. The text is kept in the browser.

## Maps

The lesson "Maps: Every Operation" (Part II, after Destructuring) goes through all the operations on maps, grouped by the
job you want done: make, ask, add and remove, change a value, merge, nested maps, walk, reshape, lists of maps, and a map
used as a function. It starts with the rule for where the map goes in the argument list. It has 21 exercises, one function
at a time, and the last one combines them. The Gym has a matching deck, "Maps: one call for each job".

## Transducers

The lesson "Transducers: One Pipeline, Many Uses" (Part II, after the maps lesson) explains a step as "a collection function without the
collection", the runners `into`, `transduce` and `sequence`, and the order of `comp`. It shows the patterns: one recipe
with many results, stopping early on an endless source, reading a file line by line, batching, flattening, counting with your
own reducing function, and writing a step by hand. It has 16 exercises, and the Gym has a matching deck.

## Lazy sequences in practice

The lesson "Lazy Sequences: Patterns and Traps" (Part II, after the first lazy lesson) shows a lazy sequence as a recipe plus a memory,
which functions are lazy and which are not, chunking, and how to force work on purpose. The patterns are generate-and-take,
first match, `iterate` for simulation, `reductions`, sliding windows, `tree-seq`, and reading pages on demand. The traps are late
errors, lost `binding`s, `with-open`, and a `def` that holds the head. It has 14 exercises (two of them fix a buggy function),
and the Gym has a matching deck.

## core.async in use

The lesson "core.async in Use: Patterns and a Pure Core" (Part III, after the core.async lesson) is built from the ideas of the
talk "Core.Async in Use" by Timothy Baldridge; the text and exercises are original. It asks when to use channels and how little
of a program should touch them. It shows the smells (a hand-written loop, callbacks turned into channels, asynchrony that spreads
to every function) and five patterns: do not be asynchronous, one callback with a transducer and a reducing function, components
that declare their data needs, the call stack as a vector of interceptors, and a graph of pure nodes. It has 11 exercises, and the
Gym has no deck for it because the exercises are about design, not argument order.

## The Gym

`http://127.0.0.1:8080/gym` has short drills for remembering argument order. Each card names one function and asks for
one call, typed from memory and run on the JVM. The decks group functions that order their arguments the same way:
thing first, function first, number first, string first, pattern first, reference first, function builders, the
exceptions, and decks on maps (one call for each job), transducers and lazy sequences. A round is 10 cards, from one deck or mixed. **Enter** checks and then moves on, **Shift+Enter** makes a
new line. A missed card comes back a few cards later; a right answer rests the card for 1, 3, 7, 21 and then 60 days.

The cards are in `course/gym/`, one file per deck.

### Structural editing

The last deck, `/gym/structural-editing`, is different: it drills the **keys** of the Cursive editor in IntelliJ
(slurp, barf, splice, raise, split, join, kill, wrap, and moving over forms). A card shows some text with a cursor
(`|`) and the goal, and you press the keys. With **Vim keys** on (the default) they are the keys of
vim-sexp-mappings-for-regular-people (`>)` slurp right, `<)` barf right, `<(` slurp left, `>(` barf left, `dsf` splice,
`\o` raise, `cse(` wrap); the page shows the `~/.ideavimrc` lines that map them to Cursive's actions in IdeaVim. Vim has
no keys for split, join, kill and moving, so those keep Cursive's Linux shortcut (left Alt). Keys are matched by physical
key, so any keyboard layout works. It trains the finger movements only: it is not the IDE, so IdeaVim and
the rest still have to be learned there. Extend Selection (`Ctrl+W`), Copy as Kill (`Alt+Shift+D`) and the REPL keys
are not in it, because the browser (it closes the tab or window on `Ctrl+W`) or Chromium extensions on Omarchy take them. The engine is
`resources/public/paredit.js`.

## Working with data

Part V of the course has six lessons on data work: plain Clojure with `data.csv`, tables with
[Tablecloth](https://scicloj.github.io/noj/noj_book.tablecloth_table_processing.html), grouping and joining,
statistics with kixi.stats, and two on SQL with [HoneySQL](https://github.com/seancorfield/honeysql), run against
SQLite held in memory, so there is no database to install. The Gym has a deck for Tablecloth and one for HoneySQL. In
the Scratchpad, `tc/`, `k/`, `csv/`, `sql/`, `h/`, `jdbc/` and `rs/` are ready as soon as you use them; the first run
that loads a library takes a few seconds.

## Ideas from SICP

Part VI has seven lessons. Six of them take problems from *Structure and Interpretation of Computer Programs* by Abelson and
Sussman, a book written in Scheme, and solve them in Clojure: improving a guess and functions that build functions,
how the work of a function grows, streams as lazy sequences, searching with `for` (permutations, the eight queens),
symbolic differentiation and Huffman trees, and a small Lisp interpreter. SICP is licensed CC BY-SA 4.0; the text,
examples and exercises here are original and only follow its ideas, and each lesson says so.

The seventh lesson, "A Mini Rule Engine", is about the kind of program that [Clara Rules](https://www.clara-rules.org/) is: you
write business rules as separate data (facts, rules, and "given this, then that"), and an engine applies them again and
again until nothing new follows. You write the core of such an engine in about thirty lines (matching with variables,
joining patterns, chaining, `:not`) and then write the rules of a shop's VIP policy. The code is original; Clara is
only the inspiration, and the lesson compares the two.

## The architecture of *The ClojureScript Playbook*

Part VII has 11 lessons on **how apps are built**. They follow the ten chapters of *The ClojureScript Playbook* by Nicolas Modrzyk (Apress), and teach the architecture of each chapter rather than its libraries.
All of them are one idea, a pure core and a thin shell: state is data, change is a pure function, and effects stay at the edge. Each lesson builds a small complete app as plain Clojure that runs on the JVM, so there is no browser to install:
the Pong game loop, animation as a function of time, a Quil-style sketch whose `draw` returns data, a mini Reagent, a mini re-frame with a Pomodoro timer, declarative charts, a video filter pipeline, entities and systems for a shooter,
a training controller for a neural network, and a backend and frontend that talk by messages. The book is under a licence that does not allow reuse of its code in teaching material, so none of its code or text is here: the code and exercises are original, and each lesson only names the book as the source of the idea.

## The contents

The course is a single track in seven parts: the basics (chapters 1 to 9), intermediate Clojure (10 to 15),
Clojure and the wider world (Java interop, threads, state, and a lesson on core.async), the language itself
(`read` and `eval`, macros, and a conclusion), working with data, ideas from SICP, and how apps are built.

## Tests

```
lein test
```

The self-test loads all the content and, for every exercise, checks that the **solution passes** every check and
the **starter fails**, running real code in the worker. It also checks that all the links between lessons point
at something. It takes several minutes.

There is also an optional browser test of the editor and the buttons (it needs Node 22+ and Chromium). Start a
server with a scratch progress file, because the test solves exercises:

```
COURSE_PROGRESS=/tmp/test-progress.edn lein run 8101
node test/browser/editor-test.mjs http://127.0.0.1:8101
```

`lein test` also runs `test/js/paredit-test.mjs` (Node) on the structural editing engine and its cards, and the browser
test plays a round of that deck.

## Writing content

See `DESIGN.md` for the layout of `course/`, how exercises and checks are written, and how the worker isolates
each run. `lein run -m clojure-course.book <book.pdf>` is a small tool that extracts a PDF into `book/` (git-ignored), one text
file per chapter. It is for your own private reading copy and is not used by the course.
