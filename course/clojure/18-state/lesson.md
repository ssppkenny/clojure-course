---
id: clojure/state
title: State
source: original
requires: [clojure/threads-promises-and-futures]
---
Clojure steers you away from mutable state, and for good reasons. But some things really do change over time: a
visitor counter, the items in a shopping basket, the balance of an account. A program that models the world has to
represent change somehow. Clojure's answer is to keep the *values* immutable and to put them in a small number of
**containers** whose contents can be replaced, in a controlled and thread-safe way. There are three kinds, each with
a different personality: **atoms**, **refs** and **agents**.

> **Looking ahead:** core.async channels are another way to deal with change over time, by passing messages between
> processes instead of sharing a container. You will meet them in the next lesson,
> [core.async: communicating processes](/lesson/clojure/core-async), starting with its first task,
> [Channels](/lesson/clojure/core-async#01-fill).

## The problem with `def`

You cannot keep a counter in a var that you keep redefining. Vars are meant to hold stable values, and redefining one
from several threads is exactly the race condition from the last lesson. What you want instead is a container that
holds the *current value* of something and lets you move it safely to the next.

## Atoms

An **atom** holds one value. You create it with `atom`, read it with `deref` or `@`, and change it with `swap!`,
giving a function that turns the old value into the new one:

```clojure
(def visits (atom 0))

(swap! visits inc)         ; => 1      the new value
(swap! visits + 10)        ; => 11     extra arguments go to the function: (+ old 10)
@visits                    ; => 11
(reset! visits 0)          ; set it directly, when the new value does not depend on the old
```

What makes `swap!` safe with many threads is how it works. It reads the current value, calls your function to compute
the new one, and then **checks that the atom still holds the value it started from** before storing the result. If another thread got in first, it
simply starts again with the fresh value. It repeats until it succeeds, so no update is ever lost.

Two consequences follow. The function you give `swap!` may be run **more than once**, so it must be free of side
effects: no printing, no sending. And it should be quick.

Atoms can hold any value, including collections, which is where they become genuinely useful:

```clojure
(def basket (atom {}))

(defn add-item [item qty]
  (swap! basket update item (fnil + 0) qty))

(add-item "tea" 2)
(add-item "tea" 1)
@basket                    ; => {"tea" 3}
```

(`fnil` wraps a function so that a `nil` first argument is replaced, here by 0.) For a single changing value, an atom
holding an immutable map is almost always the right design, and it should be **your first choice**.

## Refs: several values that must change together

Each atom stands alone. Suppose you must move money between two accounts: take from one and add to the other. With two
atoms there is a moment when the money has left one but not arrived in the other, and another thread could see that.
**Refs** solve this: you change any number of them inside a **transaction**, `dosync`, and either all the changes
happen, or none, and nobody sees the in-between state.

```clojure
(def checking (ref 100))
(def savings (ref 50))

(defn transfer [from to amount]
  (dosync
    (alter from - amount)
    (alter to + amount)))

(transfer checking savings 30)
[@checking @savings]       ; => [70 80]
```

`alter` is the ref version of `swap!`, and works only inside `dosync`. `ref-set` sets a value directly. Like atoms, a
transaction that conflicts with another is **re-run**, so keep side effects out of it too.

## Agents: changes that happen later, one at a time

What if the change must *do something in the outside world*, such as write to a log, and that something must happen
exactly once? An atom may retry its function, so it is the wrong place. An **agent** takes updates in a different
way. You `send` it a function, which returns **immediately**. The function is queued and run on a background thread,
**once**, one at a time in the order they were sent:

```clojure
(def log (agent []))

(send log conj "started")
(send log conj "working")

(await log)                ; wait until the queued updates have run (mostly for tests)
@log                       ; => ["started" "working"]
```

Because `send` does not wait, an agent also suits slow updates that you would rather not block on. If an update
function throws, the agent enters a **failed** state and rejects further sends until you deal with it:
`(agent-error log)` shows the error, and `(restart-agent log new-value)` revives it. Agents use a thread pool, and
`(shutdown-agents)` stops it when a program is finished.

## Choosing

1. **Is the value stable over the whole program?** Keep it in a var.
2. **Does one value change, and the update has no side effects?** Use an **atom**. This is the common case.
3. **Must several values change together, atomically?** Use **refs** and `dosync`.
4. **Must the update have side effects, or is it slow, and should it happen once and in order?** Use an **agent**.

Often you can reshape the data to need only an atom: instead of two refs holding a map and a total, keep one atom
holding a map that contains both.

## A real example: `memoize`

`memoize` makes a function remember its previous answers. It is a tidy illustration of an atom hiding inside a
closure:

```clojure
(defn my-memoize [f]
  (let [cache (atom {})]                       ; private to the returned function
    (fn [& args]
      (if-let [hit (find @cache args)]
        (val hit)                              ; seen these arguments: return the stored answer
        (let [result (apply f args)]
          (swap! cache assoc args result)      ; remember it
          result)))))
```

Notice what changes and what does not. The function never changes. The map inside the atom is an ordinary
immutable map. What changes is *which* map the atom points at, getting bigger as answers accumulate. (Only memoize
pure functions: a remembered answer for a function that reads the clock would be wrong.)

## A common confusion

`(def counter (atom 0))` creates **two** containers: a var named `counter`, and inside it an atom, which holds
the number. `swap!` changes what is in the atom. The var is untouched and keeps pointing at the same atom.

## Guarding and watching

A **validator** is a function that every new value must pass. If it returns false, the change is refused with an exception
and the old value stays:

```clojure
(def balance (atom 100 :validator (fn [n] (>= n 0))))
(swap! balance - 30)      ; => 70
(swap! balance - 500)     ; throws IllegalStateException: Invalid reference state
@balance                  ; => 70
```

A **watch** is a function that is called after every change, with the old and the new value, which suits logging and
keeping other things up to date:

```clojure
(def changes (atom []))
(add-watch balance :log (fn [key ref old new] (swap! changes conj [old new])))
(swap! balance + 5)       ; => 75
@changes                  ; => [[70 75]]
```

Validators and watches work on atoms, refs, agents and vars alike. `remove-watch` takes a watch away again.

## Three more tools

- `commute` is like `alter` for changes whose order doesn't matter, such as counting. The transaction is retried less often,
  which helps when many threads update the same ref: `(dosync (commute visits inc))`.
- `send-off` is `send` for actions that block, such as writing a file or calling a server. It uses a pool of threads that
  grows as needed, while `send` uses a fixed pool meant for computation.
- `locking` takes a Java lock on an object for the length of its body. It is for protecting a **mutable Java object** that
  several threads share. For Clojure's own values, the reference types above are the better tool.

```clojure
(def text (StringBuilder.))
(locking text (.append text "safe"))
(str text)                ; => "safe"
```

## Three details

- **No side effects inside `swap!`.** When two threads update an atom at the same time, `swap!` may run your function more
  than once. A `println` or a database write inside it can happen twice. Compute the new value in `swap!`, and act on the
  result afterwards, or use an agent.
- **`ensure`** in a transaction reads a ref and also protects it from changes by others until the transaction commits, for
  when your decision depends on a ref that you don't change yourself: `(dosync (when (pos? (ensure stock)) (alter sold inc)))`.
- **`set-validator!`** adds a validator to a reference that already exists, which is handy when the reference is created
  in one place and the rules belong to another.

## Side effects and transactions

A `dosync` transaction can be re-run, so anything it does to the outside world might happen twice, or happen for a
transaction that never commits. Clojure offers two tools for this.

- **`io!`** marks code as a side effect. Outside a transaction it simply runs its body. Inside one it throws an
  `IllegalStateException`, so the mistake shows up at once, not as a rare double charge in production.
- **Agents sent from a transaction wait for it.** A `send` inside `dosync` is held back until the transaction commits.
  If the transaction is retried, the held sends are dropped and the next attempt sends again. If it fails, nothing is sent.
  An agent is therefore the safe way to act on the result of a transaction.

```clojure
(defn save-to-disk! [data] (io! (spit "data.edn" (pr-str data))))

(def stock (ref 5))
(def mail (agent []))

(dosync
  (alter stock dec)
  (send mail conj "stock changed"))   ; delivered only after the commit
```

## Summary

Keep values immutable and change them through containers. **Atoms** are for single independent values (`swap!` may
retry). **Refs** change several values together in a `dosync` transaction. **Agents** apply queued updates one at a
time, once each, in the background, which suits side effects. When in doubt, start with an atom.
