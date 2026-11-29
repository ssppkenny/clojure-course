---
id: clojure/def-symbols-and-vars
title: Def, Symbols, and Vars
source: original
requires: [clojure/let]
---
You have used `def` since the first lesson without asking what it really does. It turns out to involve three
distinct things: a **symbol**, a **value**, and a **var** that connects them. Understanding the three clears up a
lot of otherwise puzzling behaviour, and leads to one more tool, the *dynamic var*, for values that need to change
temporarily.

## What `def` is for

`def` gives a name to a value in the current namespace, and the name stays until you replace it or the program
ends. That makes it the right tool for **constants** and for the things that hold your program together:

```clojure
(def pi-ish 3.14159)
(def max-retries 3)
(def default-greeting "Hello")

(defn describe-retries []
  (str "will try up to " max-retries " times"))     ; any function can use the names
```

`defn` is `def` combined with `fn`, nothing more. The names are visible everywhere in the namespace, and other
`def`s and functions can use them freely. Use `def` for values that are stable. For temporary names inside a
function, use `let`.

## Symbols are values

The name in `(def pi-ish 3.14159)` is called a **symbol**, and a symbol is a real Clojure value, like a string or a
keyword. Normally when you write a symbol, Clojure evaluates it: it looks it up and gives you the value it names.
A quote stops that and gives you the symbol itself:

```clojure
pi-ish              ; => 3.14159     evaluated: the value
'pi-ish             ; => pi-ish      quoted: the symbol itself
(symbol? 'pi-ish)   ; => true
(str 'pi-ish)       ; => "pi-ish"    you can turn it into text
(= 'a 'a)           ; => true        and compare symbols
```

A symbol need not be defined to exist: `'never-defined` is a perfectly good value. Compare the three kinds of
"name-like" value: a *string* is text, a *keyword* (`:name`) always evaluates to itself, and a *symbol* normally
evaluates to whatever it is bound to.

## Vars: the binding itself

When Clojure evaluates a `def`, it creates a **var**: a little container that links the symbol to its value. You
can get hold of the var itself, rather than the value inside it, with `#'`:

```clojure
(def planet "Mars")

#'planet                    ; => #'user/planet     the var
(deref #'planet)            ; => "Mars"            the value inside it
@#'planet                   ; => "Mars"            @ is short for deref
(var? #'planet)             ; => true
```

So `(def planet "Mars")` involves three values: the symbol `planet`, the string `"Mars"` and the var that joins
them. Metadata such as a function's docstring is attached to the var.

## Vars can be redefined

Vars are mutable: run `(def planet "Venus")` and the same var now holds a new value, and everything that looks
the name up sees it. This is deliberate. While you develop, you are constantly changing and re-running definitions
in a live session, and being able to replace one without restarting is a gift.

In a finished program, though, treat vars as **fixed**. Define things once and leave them alone. If you have
something that really changes over time (a counter, a cache), Clojure has other containers made for that, which a
later lesson introduces. Using `def` as if it were a variable you update is the classic way to go wrong.

## Dynamic vars: a temporary value

Sometimes you want a setting that most code can ignore but that you can change for a stretch of code, such as
turning on logging. Make the var **dynamic**, and override it with `binding`:

```clojure
(def ^:dynamic *verbose* false)       ; the ^:dynamic marker is required

(defn log [message]
  (when *verbose*
    (println message)))

(log "starting")                      ; prints nothing
(binding [*verbose* true]
  (log "starting"))                   ; prints: starting
(log "starting")                      ; prints nothing again
```

`binding` has the same shape as `let`, but it changes a *var*, and the change is visible to every function called
while the body runs, however deep, then undone. By convention dynamic vars are named with **earmuffs**, `*like-this*`,
so you can see which names `binding` may change. Make a var dynamic only if you need to: it has a small cost.

Clojure itself uses them: `*print-length*` limits how many items of a collection get printed, and
`(binding [*print-length* 3] (pr-str (range 100)))` shows the first three. (`set!` changes a dynamic var that is
already bound, which is mostly what a REPL does for you.)

## What `let` does not do

`let` bindings are not vars. They have no `#'` and cannot be redefined or rebound. They are plain local values,
which is exactly why they are safe to use freely.

## Summary

- `def` binds a **symbol** to a value by creating a **var** in the current namespace.
- Symbols are values; quote one to get the symbol itself.
- `#'name` is the var, and `deref` or `@` reads it.
- Redefine freely while developing, but leave vars alone in finished code.
- `^:dynamic` vars plus `binding` give a temporary, call-stack-wide override.
