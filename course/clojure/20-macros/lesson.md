---
id: clojure/macros
title: Macros
source: original
requires: [clojure/read-and-eval]
---
Functions cannot do everything. There are things you might want to write that are not functions at all: a form
that evaluates its body several times, or only sometimes, or a shorter way to write a pattern you keep repeating.
**Macros** fill that gap. A macro is a function that runs *before* your code is compiled, receives the code as data, and
returns different code to be compiled in its place. This lesson shows why they exist, how to write them, and why you
should write few of them.

## Why a function is not enough

Suppose you want `repeat-n`, which runs some code `n` times:

```clojure
(repeat-n 3 (println "hi"))
```

Try writing it as a function:

```clojure
(defn repeat-n [n action]
  (dotimes [_ n] action))
```

It does not work. Before `repeat-n` even starts, Clojure evaluates **all its arguments**. So `(println "hi")` runs
once, right away, and what the function receives as `action` is its result, `nil`. A function only ever sees the *values*
of its arguments, never the code that produced them, so it cannot decide when, or how often, to run that code.

That rule is the same reason you cannot write `if`, `and` or `when` as plain functions. They must control whether and
when their arguments are evaluated.

## A macro receives code

A macro is called **at compile time**, with its arguments as **unevaluated code**, that is, plain lists, symbols and
numbers. It returns a form, and that form is compiled instead of the call:

```
source text -> read -> data -> macro expansion -> data -> compile -> run
```

Since code is data (the previous lesson), a macro is just a function from forms to forms. Here is `repeat-n`, building
its result with `list`:

```clojure
(defmacro repeat-n [n action]
  (list 'dotimes (vector '_ n) action))
```

When the compiler meets `(repeat-n 3 (println "hi"))` it calls the macro with the list `(println "hi")` as `action`,
gets back `(dotimes [_ 3] (println "hi"))`, and compiles *that*. Now the action sits inside the loop, so it runs three
times. A macro never sees values, only code. In `(print-it (+ 10 20))` the macro receives the list `(+ 10 20)`, not
`30`.

## Syntax quote: writing the template

Building forms with `list` and quotes is awkward. **Syntax quote** (a backquote) lets you write the form you want,
as a template, and **unquote** (`~`) marks the parts to fill in:

```clojure
(defmacro repeat-n [n action]
  `(dotimes [_# ~n] ~action))
```

Three details matter here:

- Everything in the template is quoted, *except* what follows a `~`. So `~n` and `~action` are replaced with the
  macro's arguments.
- Symbols in a syntax-quoted template are turned into **fully qualified** names (`dotimes` becomes
  `clojure.core/dotimes`), so that a name in your macro cannot be accidentally captured by something at the place
  where it is used.
- A symbol that ends in `#`, like `_#`, becomes a freshly generated **unique** name. That is how a macro makes
  its own local variables without clashing with the user's.

A fourth: when you have a *collection* of forms, such as the body of a macro written with `& body`, unquote-splicing
`~@` inserts the **items** rather than the collection:

```clojure
(defmacro time-it [& body]
  `(let [start# (System/nanoTime)
         result# (do ~@body)]                 ; ~@ splices the body forms in, without extra brackets
     (println "took" (/ (- (System/nanoTime) start#) 1e6) "ms")
     result#))

(time-it (reduce + (range 1000000)))
```

With plain `~body` you would get one extra pair of brackets around the whole body, which is a classic mistake. It
shows up as an error when the macro's result is run.

## Looking at what a macro does

When a macro misbehaves, ask it what code it produces. `macroexpand-1` expands a form once and returns the result
as data. Quote the form, so that it is expanded rather than run:

```clojure
(macroexpand-1 '(repeat-n 3 (println "hi")))
;; => (clojure.core/dotimes [_ 3] (println "hi"))   (the generated name will vary)
```

This should be the first thing you reach for.

## Two moments in time

A macro lives at two moments. Its own body runs once, when the code that uses it is **expanded**. The code it
returns runs later, **every time that code is executed**:

```clojure
(defmacro noisy []
  (println "expanding")              ; runs once, at expansion time
  `(println "running"))              ; runs each time the generated code does

(defn use-it [] (noisy))             ; prints "expanding" now
(use-it)                             ; prints "running"
(use-it)                             ; prints "running" again
```

After expansion the macro is gone, so an error inside generated code mentions the code the macro produced, not the macro.

## Much of Clojure is macros

Macros are not a rare advanced feature: a large part of the language you have used is built with them. `when`, `cond`,
`and`, `or`, `->>`, `defn`, `if-let`, `doseq`, `dotimes` are all macros, and are written in Clojure. A simplified `when`
is only this:

```clojure
(defmacro my-when [test & body]
  `(if ~test (do ~@body)))
```

That is the strength of macros: the language itself can be extended, in the language, by anyone.

## Use them sparingly

Macros are harder than functions: you are writing code that writes code, errors are further from their cause, and
there is a limit on what you can do with them. In particular, a macro is **not a value**, so you cannot pass one to
`map` or `apply`:

```clojure
(map my-when [1 2 3])        ; error: can't take value of a macro
```

So the rule is: **if a function can do the job, write a function.** Reach for a macro only when you must control
evaluation (when, how often or whether code runs), or when you keep repeating boilerplate that nothing else can
remove. And if you find you have to turn data into code at run time, there is always `eval`.

## Macros that look after resources

`with-open` is a macro from `clojure.core`. It binds a resource, runs the body, and closes the resource afterwards, even if the
body throws:

```clojure
(with-open [r (java.io.StringReader. "hello")]
  (.read r))                   ; => 104
```

That "set up, run the body, always clean up" shape is one of the most common reasons to write a macro, because a function can't
take a body to run in the middle of its own code. The heart of such a macro is `try` with `finally`. A timing macro has the same
shape:

```clojure
(defmacro with-timing [label & body]
  `(let [start# (System/nanoTime)
         result# (do ~@body)]
     (println ~label (/ (- (System/nanoTime) start#) 1e6) "ms")
     result#))

(with-timing "sum" (reduce + (range 1000)))   ; => 499500
```

The `start#` and `result#` names get a unique suffix, so they can't clash with names in the caller's code. Within one
syntax-quoted template, every `start#` is the same name. If you need the same generated name in two separate templates, call
`(gensym "start")` yourself and insert the result with `~` in both.

## Capturing a name on purpose

Syntax quote puts a namespace on every bare symbol, and that is usually what you want: a name in your template can't clash
with a name in the caller's code. Sometimes, though, a macro is meant to **give** the caller a name. Such a macro is
called *anaphoric*, after the word for a pronoun that points back to something said earlier. To put a bare symbol into the
expansion, write `~'name`: quote the symbol, then unquote that quoted symbol, so it goes in exactly as written.

```clojure
(defmacro if-it [test then else]
  `(let [~'it ~test]
     (if ~'it ~then ~else)))

(if-it (re-find #"\d+" "order 17") (parse-long it) :none)   ; => 17
```

Use this sparingly. A name that appears from nowhere surprises a reader, and it hides any `it` the caller already had. The
standard library prefers to let the caller choose the name, as in `(if-let [n (re-find ...)] ...)`.

## Doing the work at compile time

A macro's own code runs while the program is compiled. Whatever it computes there ends up in the compiled code as a
constant, so it costs nothing when the program runs. A macro doesn't have to return a list, either. If it returns a map,
the map is compiled as a literal:

```clojure
(defmacro powers-of-two [n]
  (vec (map #(bit-shift-left 1 %) (range n))))

(macroexpand-1 '(powers-of-two 5))   ; => [1 2 4 8 16]
```

This only works for arguments that are known when the code is compiled, such as a literal number. `(powers-of-two k)`
hands the macro the symbol `k`, not its value. For a single fixed table, a plain `def` is just as good, since it also
runs only once. The macro pays off when each place that calls it needs its own table.

## Summary

A function sees the values of its arguments; a macro sees their **code**, and returns code to compile in its place.
Write them with `defmacro` and a syntax-quoted template (`~` to insert, `~@` to splice, `name#` for private names).
Check them with `macroexpand-1`, remember they run at expansion time, and prefer a plain function whenever one will do.
