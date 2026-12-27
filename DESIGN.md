# Clojure Course Server: Design

Status: built and working. The server, worker, editor, 40 lessons and 301 checked exercises exist (see the milestones
below and sections 4.2a and 6). Decisions made: JVM Clojure instead of Klipse; localhost-only v1; Markdown + EDN content;
original lesson text (section 6).

## 1. Where we are and where we're going

**Today:** `course.html` is a single static page with 7 core.async exercises. It
runs **ClojureScript in the browser via Klipse**. Each exercise has theory, a
"How to solve it" hint ladder, starter code, a `check!` call that writes
PASS/"Not yet" into the DOM, and a collapsible solution.

**Goal:** a Clojure server that serves lessons and exercises, starting with
core.async and growing to the whole language. Lesson material is based on
*Getting Clojure* (Russ Olsen, 21 chapters).

**What the move to a server changes.** Klipse forces ClojureScript, so the
current course has no threads, no `<!!`, no `thread`, no blocking ops, and
`cljs.core.async` semantics. A server can run **real JVM Clojure**. That is
required for the "whole language" goal: Java interop, `future`/`promise`,
refs/agents, macros and records are meaningless or different in CLJS.
core.async also becomes accurate (`<!!`, `thread`, `pipeline-blocking`).

## 2. Goals and non-goals

Goals
- Real JVM Clojure evaluation, so learners see the behavior of real Clojure.
- Content (lessons and exercises) is plain files that are easy to write, review
  and version, not code and not a database.
- Exercise checking happens on the server, in a structured way. It replaces the
  DOM-writing `check!` hack and allows clear failure messages.
- Progress is remembered (which exercises are solved, hints used).
- Keep the pedagogy of `course.html`: short theory, one exercise, a graded hint
  ladder, then a solution.

Non-goals (for now)
- Accounts, multi-tenant public hosting, certificates, a grading leaderboard.
  The design leaves room for them (see 5.3) but v1 is **a local tool for one
  learner**.
- A full IDE. A code editor box plus Run/Check is enough.

## 3. Architecture

```
 Browser                          Server JVM (lein run)                 Worker JVM(s)
 ───────                          ─────────────────────                 ─────────────
 lesson page (HTML)  ── GET ──▶   router (reitit)                       prepl / socket REPL
 CodeMirror editor                  ├─ content store  ◀── course/*.md,edn   (clojure + core.async
 [Run] [Check] [Hint] ── POST ─▶    ├─ render (md → html)                     on classpath)
                                    ├─ evaluator ───── eval request ─────▶  ns per attempt
                                    │                ◀─ result/err/out ───   timeout ⇒ kill+restart
                                    └─ progress store (EDN file → SQLite later)
```

Components

| Component | Responsibility | Candidate libs |
|---|---|---|
| HTTP + routing | pages and a small JSON/EDN API | http-kit or ring-jetty, reitit |
| Content store | load and validate lessons at startup, hot-reload in dev | clojure.edn, clojure.spec (we teach it, so use it) |
| Renderer | Markdown → HTML, server-side templates | commonmark-java or markdown-clj, hiccup |
| Evaluator | run learner code in isolation, return value/stdout/error | `clojure.core.server/prepl` over a socket, subprocess |
| Checker | run an exercise's tests against the learner's definitions | runs inside the worker (see 5.2) |
| Progress store | solved/attempts/hints per exercise | one EDN file in v1; SQLite if it grows |

Frontend: server-rendered HTML plus a little vanilla JS and the bundled CodeMirror 5 editor
(section 4.2a). No SPA, no ClojureScript build. This keeps the
project one `lein` build. If we later want instant evaluation for pure-Clojure
lessons, we can add Klipse or SCI as an optional offline mode.

## 4. Content model

### 4.1 Layout

```
course/
  course.edn                       ; tracks, order, prerequisites
  core-async/
    track.edn                      ; title, summary, requires: [clojure/functions ...]
    01-channels/
      lesson.md                    ; theory (Markdown, see 4.2)
      exercise.edn                 ; one or more exercises (see 4.3)
    02-waiting-in-go-blocks/
    ...
  clojure/
    01-hello-clojure/ ...
```

One directory = one lesson = theory + its exercises. This mirrors each
`<h2>` section of the current `course.html`.

### 4.2 `lesson.md`

Markdown with front matter and the lesson text (headings are the author's choice):

```markdown
---
id: core-async/channels
title: Channels
source: original        # or: book, for a draft that still follows a source closely (rewrite before publishing)
requires: [clojure/functions, clojure/let]
---
Concept explanation, examples and pitfalls ...
```

### 4.2a As built

A lesson is a directory with `lesson.md` (front matter and theory) and an
`exercises/` directory with one subdirectory per exercise, in name order:

```
course/clojure/03-maps-keywords-and-sets/
  lesson.md
  exercises/05-has-author/
    explanation.md optional: teaching text shown before the task (used by the core.async lesson)
    prompt.md      what to write
    hints.md       "Tools" markdown, then `## Steps` (the hint ladder), optional note
    starter.clj    what the learner starts with
    solution.clj
    exercise.edn   {:id :title :timeout-ms :checks [...]}
```

Code lives in its own files so it needs no string escaping. Checks are
`{:name :expect :actual}` code forms compared with `=`; the learner sees
"expected X, got Y". Print-based exercises are checked with `with-out-str`.
`exercise.edn` is read with the Clojure reader, not EDN, because checks hold
code. The track's `:setup` (requires) lives in `track.edn`; the language track
has none. Progress is per exercise; a lesson is done when all its exercises are.
The editor is CodeMirror 5 (Clojure mode, bracket matching, auto-closing brackets), bundled unmodified in
`resources/public/vendor/codemirror/` and served from `/vendor/` (only that directory, with no path
traversal), so the course works offline. The same Clojure mode colours the code blocks in lessons, hints
and solutions (`runmode`), and the original textarea stays behind the editor as its data source.
`test/browser/editor-test.mjs` drives headless Chromium through the DevTools protocol to test it for real:
colours, matching, auto-closing, Tab/Enter, Run/Check/Ctrl+Enter/Shift+Enter, hints, solutions, Reset, drafts.

Front matter `source: original|book` records where a lesson came from (all lessons are `original`).
A lesson with no exercises says `kind: reading`.

Namespaces: each run starts in a fresh namespace `ex.<exercise-key>`
(`worker/fresh-ns!`). Before it, every namespace the previous run created (the
exercise's own, any made with `ns`, any library the learner loaded with `require`)
is removed and forgotten by `require`, so stale definitions cannot make a later
attempt pass. Checks run in the exercise's own namespace even when the learner's
code ended in another one, and refer to learner namespaces by qualified name.

Printing: the worker prints every value with `worker/show`, which caps collections at
100 items, so running an infinite lazy sequence (lesson 11) cannot hang a Run, and a
check that gets one reports `got (1 2 3 ...)` instead of hanging.

Testing the learner's tests (lesson 14): a learner's `deftest` cannot be graded by
"does it pass", since a trivial test passes too. Checks run the tests with
`worker/run-learner-tests` (silent; returns the counts and the report text) against the real
code, which must pass, and against deliberately broken versions swapped in with
`with-redefs`, which must fail. Each broken version is chosen so that only one kind of
assertion can catch it (for example, one that is right for known titles and wrong for
unknown ones).

Spec (lesson 15): the spec registry is JVM-wide, so `fresh-ns!` also unregisters every spec
added since the previous session began. Exercises can declare their own `:setup`
(for example the `s` and `st` aliases) in `exercise.edn`; the worker preloads spec and
test.check so the first Check is not slow.

Reading-only lessons: a lesson with no exercises must say `kind: reading` in its front matter (the
Conclusion does). Without it the loader reports "no exercises", so a lesson that merely lost its
exercises directory is still caught. The table of contents shows no counter for such a lesson.

`eval` and macros (lessons 19 and 20) need nothing special: learner code defines things in the
exercise's own namespace, which is discarded between runs. The one trap is a bare `(read)`, which would
read from the connection to the page; the lesson says to use `read-string`.

### 4.3 `exercise.edn` (original proposal)

Maps the existing exercise fields one-to-one:

```clojure
{:id        :core-async/fill
 :prompt    "Make `fill` offer every item and return a vector of those not accepted."
 :tools     "offer! returns true if accepted and nil if not. ..."      ; "Tools" block
 :hints     ["The result is a selection of items, so start with remove."
             "Write a test function that offers one item to c."
             "Wrap everything in vec. doseq won't work: it returns nil."]  ; the ladder
 :starter   "(defn fill [c items]\n  nil) ; your code"
 :setup     "(require '[clojure.core.async :as a :refer [...]])"          ; per-exercise prelude
 :checks    [{:name "full channel rejects the tail"
              :expr (= [3 4] (fill (chan 2) [1 2 3 4]))}
             {:name "nothing rejected when there is room"
              :expr (= [] (fill (chan 9) [1 2]))}]
 :timeout-ms 2000
 :solution  "(defn fill [c items]\n  (vec (remove #(offer! c %) items)))"}
```

Notes
- **`:checks` are plain Clojure expressions** that must be truthy. The checker
  reports each by `:name`. Several small checks replace the single hardcoded
  `check!`, and failure messages become specific.
- Async checks use a helper provided in every worker (the server-side version
  of `check-take!`): `(takes-within ch 2000)` returns the value or `:timed-out`,
  so it never hangs a check.
- **Validation at load time**: a spec for lesson and exercise shapes. Beyond
  that, a **CI-style self-test**: for every exercise, run `:solution` through
  the checker and assert all checks pass, and run `:starter` and assert it
  does *not*. This guarantees the content is correct and is the main
  safeguard when we mass-produce lessons.

## 5. Running learner code

### 5.1 Evaluation model

A **worker JVM** is a separate process started with the course classpath
(`clojure`, `core.async`, `spec`, `test.check`, ...), running a prepl
(`clojure.core.server/prepl`) on a localhost socket. The server sends forms and
gets back structured `:ret` / `:out` / `:err` / `:tap` messages.

- One worker per learner session, reused across Run clicks, so evaluation is
  ~milliseconds after warm-up (the current Klipse page takes a long time to
  load).
- Each exercise gets its own **fresh namespace** (`ex.<id>.<n>`), so
  definitions from one exercise never leak into another, and Reset is cheap.
- **Run** = eval the learner's code and print the last value and stdout.
  **Check** = eval learner code, then evaluate `:setup` + `:checks` in the
  same ns and return a structured report.

### 5.2 Why a subprocess instead of eval in the server JVM

Learner code can loop forever, block a thread, call `System/exit`, or
exhaust memory. Threads cannot be killed safely in the JVM. A subprocess can:
on timeout the server kills and respawns the worker (about one second) and
tells the learner "timed out, check for an infinite loop". This also teaches the
point that blocking forever is a real failure mode in core.async.

### 5.3 Security: be explicit about the threat model

| Mode | Assumption | Mitigation |
|---|---|---|
| **v1: local** | Server binds to `127.0.0.1`, learner is the owner | Subprocess isolation and timeouts only. No real sandbox. |
| **Later: hosted** | Strangers run arbitrary JVM code | One container per session (no network, read-only FS, CPU/mem limits, seccomp). A JVM `SecurityManager` is not an option. It is deprecated and removed. |

v1 must bind to localhost by default and print a warning if configured
otherwise. Hosted mode is a deliberately separate piece of work.

## 6. Where the content comes from

Part VI ("Ideas from SICP") follows ideas from *Structure and Interpretation of Computer Programs*, which is
licensed CC BY-SA 4.0. The lessons do not copy its text or code (which is Scheme); they are original Clojure examples
and exercises, and each lesson credits the book.

Part VII ("How apps are built") follows the architecture of the ten chapters of *The ClojureScript Playbook* by Nicolas Modrzyk (Apress, 2026). Its code
licence allows personal use but not reuse in educational material without the author's permission, so none of its code is in this repository. The lessons are original: each one takes the architecture of a chapter, rebuilds it as a small
app in plain Clojure on the JVM with new examples, and credits the book in its introduction for the idea only.

The sequence of topics was inspired by *Getting Clojure* (Russ Olsen), but **all lesson text, examples and
exercises are original**. They were first drafted as condensed notes on the book's chapters and then
**rewritten from scratch**: new structure, new wording, and new examples in different domains (kettles,
plants, parking, weather, playlists) instead of the book's running bookshop example. Every lesson is tagged
`source: original`. The exercises teach the same skills but use their own names, data and strings, and a
self-test verifies that every solution passes and every starter fails.

Practical consequences:
- The book's text and code are never committed. `book/` is git-ignored, and `lein run -m clojure-course.book`
  only extracts a private reading copy.
- `source: book|original` stays a valid front-matter tag, so any future lesson that is drafted close to a
  source can be marked and rewritten before it is published.

## 7. Syllabus (draft)

The topic order follows the 21 chapters of the book that inspired the course. core.async is **not in the
book** (its chapter on threads covers only threads, promises and futures), so that lesson is entirely our own idea.

**One table of contents.** There is a single track, "Clojure, step by step", made of titled parts
(`:parts` in `course/clojure/track.edn`), with numbering that runs through all of them:

| Part | Lessons |
|---|---|
| I: The basics | 9 lessons: functions, collections, logic, `let`, vars, namespaces |
| II: Intermediate Clojure | 6 lessons: sequences, laziness, destructuring, records and protocols, tests, spec |
| III: Clojure and the wider world | chapters 16 (Java), 17 (threads, promises, futures), 18 (state), then **core.async** |
| IV: The language itself | chapters 19 (Read and Eval), 20 (Macros) and 21 (Conclusion, a reading-only page) |

**core.async is one entry in the contents.** It is a single lesson, "core.async: communicating
processes" (`course/clojure/core-async`), with its 18 tasks inside it as sections of one page. The
book has no core.async chapter, so this lesson is original. It comes after State on purpose, since it
builds on threads, futures, promises and atoms, and it links both ways with them.

Every task in that lesson has its own **explanation** (`explanation.md`, 170 to 300 words, with
examples that were run against the real library) shown before the task itself. The lesson's own text
is an introduction (the model, how to read Run and Check) with a small index of the tasks.
`explanation.md` is a general, optional part of any exercise. Each task section has an `id` (its
directory name, such as `08-squares-in-threads`), so any lesson can link straight to it with
`/lesson/clojure/core-async#08-squares-in-threads`, and the explanations link to each other with
`(#05-take-or-late)`.

The tasks, in order: channels, `go` blocks, closing, pipeline stages, timeouts, request/reply,
`pipeline-async`, `thread` and blocking, buffers, `mult`, `pub`/`sub`, `pipeline-blocking`, errors in go
blocks, a worker pool, `alts!` options, `promise-chan`, `mix`, and a rate limiter. Possible later
extras: `a/split`, `a/reduce`, `a/pipe`, `onto-chan!`, transducers on channels, deadlocks.

A self-test checks that every `/lesson/<track>/<lesson>`, `/lesson/<track>/<lesson>#<task>` and
`(#<task>)` link in the content resolves.

Prerequisites: lessons declare `requires` in their front matter. In v1 order of study is the
learner's choice and nothing is enforced.

**The language lessons** (the original outline, kept for reference)

| Part | Chapters |
|---|---|
| Basics | 1 Hello, Clojure · 2 Vectors and Lists · 3 Maps, Keywords, Sets · 4 Logic · 5 More Capable Functions · 6 Functional Things · 7 Let · 8 Def, Symbols, Vars · 9 Namespaces |
| Intermediate | 10 Sequences · 11 Lazy Sequences · 12 Destructuring · 13 Records and Protocols · 14 Tests · 15 Spec |
| Advanced | 16 Java Interop · 17 Threads, Promises, Futures · 18 State (atoms, refs, agents) · 19 Read and Eval · 20 Macros · 21 Conclusion |

Roughly 20 lessons, each with 3 to 6 exercises. **All 21 chapters are done**: the 20 technical chapters as lessons, and chapter 21 as a closing page. Chapters 14 and 15 are meta
(testing and spec): the course's own checker can be explained in terms of
`clojure.test` once the learner gets there. Chapter 17 is the natural bridge
between tracks A and B, and a good candidate for moving earlier.


**Additions beyond the original outline.** A gap check against the table of contents of *The Joy of Clojure* (2nd ed.)
led to four more original lessons: *Collections in Depth*, *Recursion* and *Multimethods and Hierarchies* in Part II, and
*Performance and Transducers* in Part IV (type hints, transients, chunked sequences, transducers). It also added sections
and exercises to existing lessons: number overflow and ratios (1), `re-matches` and `cond->`/`some->`/`as->` (10), `delay`
and head retention (11), `deftype` (13), `doto`, arrays, functions as `Comparator`s, `proxy` and `ex-info` (16), `pcalls`
and reducers `fold` (17), validators, watches, `commute`, `send-off` and `locking` (18), tagged literals (19), and
resource macros (20). Left out on purpose: ClojureScript (needs a JavaScript toolchain), `gen-class` (needs AOT
compilation) and core.logic.

A second gap check, against *Clojure Applied* (Vandgrift and Miller), added two more lessons: *Modeling a Domain* (end
of Part II: constructor functions, relationships by nesting or by id, `Comparable` values, validation with spec,
domain operations) and *Building an Application from Components* (Part III, after core.async: component APIs, state
granularity, a `Lifecycle` protocol, starting a system in dependency order, `mult`/`tap` and `pub`/`sub`, layered
configuration with a deep merge). It also added sections and exercises on sequence tools and sorting (10), custom
collection types (Collections in Depth), fixtures (14), Java work queues and executors (17), three details of state (18)
and JSON (19, using `org.clojure/data.json`). The book's library choices from 2015 (Prismatic Schema, expectations,
environ, Heroku) were deliberately not followed: spec, clojure.test and plain data cover the same ideas.

A third check, against *Clojure in Action* (Rathore and Avila, 2nd ed.), found most of that book already covered. It
added sections and exercises on calling Clojure from Java with `clojure.java.api.Clojure` (16), `io!` and agents sent
from transactions (18), and anaphoric macros and work done at compile time (20). Offered but not taken: REPL
documentation tools, stubs and mocks with `with-redefs`, closures as objects, and a macro-built DSL.

### The Gym

Exercises combine many calls; the Gym drills single ones, so that argument order is recalled rather than looked up.
`course/gym/NN-<deck>.edn` holds `{:id :title :rule :setup? :cards [...]}`; a card is `{:id :fn :task :given? :answer
:sig :wrap? :symmetric?}`. `:wrap` is code around the answer (with `%s` for it), for cards where the effect matters more
than the return value, such as `"(do %s @hits)"`.

An answer passes when it is one form, calls `:fn` at the top, and gives the same value as `:answer`; both run in the
worker, each in a fresh namespace. The right value by another function is not counted either way. Spacing is a Leitner
system kept in `progress.edn` under `gym/<deck>/<card>`; practice before a card is due doesn't move it on. The self-test
runs every card's answer, and checks that exchanging its first two arguments fails (unless `:symmetric`), so that each
card really drills the order.

### Structural editing drill

A Gym deck with `:kind :keys` (`course/gym/11-structural-editing.edn`) is played in the browser instead of being run as
code. A card is `{:id :task :before :after :commands}`: `:before` and `:after` are text with `|` for the cursor, and
`:commands` are the names of the editing commands that reach `:after`, in order. `resources/public/paredit.js` is a small
engine (a bracket-aware reader, then slurp, barf, splice, raise, split, join, kill, wrap and move over forms) with the
keys of Cursive's default Linux keymap, matched by `event.code`. Each command may also have Vim keys (the table `EXTRA`:
the keys of vim-sexp-mappings-for-regular-people, plus Cursive's action id). The "Vim keys" switch (on by default,
remembered in localStorage) makes a card want those characters, typed one after another and read by physical key as on a
US keyboard; commands without Vim keys keep the Cursive shortcut. `Paredit.ideavimrc()` writes the `~/.ideavimrc`
lines from the same table, so the page can't drift from the drill. They are not yet tried in IntelliJ. `keys.js` plays a round: the learner presses the keys in
a read-only CodeMirror, and the card is done when the text equals `:after`. The result goes to
`/api/gym/result/:deck/:card` (`hit` or `miss`), which uses the same Leitner schedule as the other decks; a missed card
comes back once, three cards later, and that second go records nothing. Showing the keys is a miss. The mixed round
leaves the key deck out.

Left out on purpose: Extend/Shrink Selection (`Ctrl+W`, which a browser keeps to close the tab or window), Copy as Kill and Load
file (`Alt+Shift+D`, `Alt+Shift+L`, taken by Chromium extensions on Omarchy), and threading. The self-test
(`test/js/paredit-test.mjs`, run by `lein test`) checks the engine on edge cases and every card: its commands reach the
goal, no shorter run does, and no other single command does, so a card really drills its own key.

### Data libraries

`org.clojure/data.csv`, `scicloj/tablecloth`, `kixi/stats`, HoneySQL, next.jdbc and the SQLite driver are course
dependencies (the worker JVM is started with native access allowed, for SQLite); exercises and Gym decks require
them in their `:setup`, which has a generous time limit. They are not preloaded. A dataset prints as a table, not as
data, so checks and Gym cards turn results into row maps first (`rows`, `plain`). Left for later: charts, machine
learning and the Python and R bridges.

### Steps

The **Steps** button runs the code with a tap after every stage of each `->`, `->>`, `some->`, `some->>` and `as->`
(`clojure-course.worker/run-steps`). Only the first pass through a pipeline is recorded. Pipelines that the code itself
doesn't reach are driven by the `:actual` forms of the exercise's checks.

### The Scratchpad

`/scratch` runs a free editor through `clojure-course.worker/run-each`: each top-level form is evaluated in turn, with
its own output, value or error, and evaluation stops at the first error. It uses the same fresh namespace and worker as
the exercises, so definitions last for one run only.

Between runs the worker removes the namespaces the learner's code created, but not libraries from the classpath:
a precompiled namespace cannot be loaded again once removed.

## 8. Project layout (Leiningen)

```
project.clj                 ; deps: http-kit, reitit, hiccup, markdown lib, core.async
src/clojure_course/
  core.clj                  ; -main: load content, start server (+ worker pool)
  content.clj               ; read/validate course/ (specs here)
  render.clj                ; md → html, hiccup page templates
  server.clj                ; routes: GET /, /t/:track/:lesson, POST /api/run|check|reset
  eval.clj                  ; worker lifecycle, prepl client, timeouts
  check.clj                 ; build the check form for an exercise, parse report
  progress.clj              ; load/save EDN
  worker.clj                ; entry point of the worker JVM (check helpers, takes-within)
resources/public/           ; app.js, style.css (editor CSS from course.html)
course/                     ; content (section 4)
test/clojure_course/
  content_test.clj          ; every exercise: solution passes, starter fails
```

The worker JVM is launched with `java -cp <lein classpath> clojure.main -m
clojure-course.worker`, which keeps it identical to the server's dependencies
without a second project.

HTTP API (EDN or JSON, small):
- `POST /api/run`    `{exercise, code}` → `{:value :out :err :ms}`
- `POST /api/check`  `{exercise, code}` → `{:pass? :checks [{:name :ok? :msg}]}`
- `POST /api/hint`   `{exercise, level}` → hint text (records hint use)
- `GET  /api/solution/:id` → solution (marks exercise "solution viewed")
- `POST /api/reset`  `{exercise}` → starter

## 9. Milestones

1. **Skeleton**: `lein run` serves the existing 7 exercises from `course/`,
   with Run/Check working through one worker JVM. Self-test for all 7 passes.
   This proves the whole pipeline and retires `course.html`.
2. **Progress and navigation**: track/lesson index, solved ticks, hint ladder
   hooked to the API, reset button.
3. **Finish track A** (lessons 8 to 12) with JVM-only content.
4. **Track B basics** (chapters 1 to 9): the authoring workflow from section 6.
5. **Track B intermediate and advanced**.
6. *(Optional)* hosted mode with container sandbox, accounts.

## 10. Decisions I'd like confirmed

1. **JVM Clojure on the server instead of Klipse/ClojureScript.** Recommended:
   required for threads, interop, refs/agents. Cost: existing exercises need
   small edits (`cljs.core.async` → `clojure.core.async`, DOM check removed).
2. **Local single-user v1**, localhost-only. Hosted multi-user is a separate
   later phase. If you actually plan to host it publicly soon, the sandbox work
   moves up and gets much bigger.
3. **Markdown + EDN files** for content, not a database or a CMS.
4. **Original text** (decided, section 6). The first drafts were condensed notes on the book; before the
   project was published every lesson was rewritten from scratch and the exercises were re-themed. The book's text
   lives only in the git-ignored `book/` directory, for private reading.
5. **The order of the topics follows the book that inspired the course**, with core.async as one lesson of its own
   and prerequisites recommended, not enforced.

## 11. Risks

- **Content volume** is the real cost, not the server. Authoring about 20
  lessons with good checks is most of the project. The self-test (4.3) is
  what keeps this tractable.
- **Flaky async checks.** Timing-based tests can fail on slow machines. Use
  generous timeouts (2s+), avoid asserting on wall-clock ordering, and prefer
  deterministic checks (closed channels, `to-chan`).
- **Worker restarts** cost about a second. Acceptable, but warn the learner when
  a timeout kills their session state.
- **Dependency drift.** Pin core.async and Clojure in `project.clj`. Currently
  Clojure 1.12.2, with core.async already in `~/.m2`.
