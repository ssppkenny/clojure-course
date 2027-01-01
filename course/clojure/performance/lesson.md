---
id: clojure/performance
title: Performance and Transducers
source: original
requires: [clojure/interoperating-with-java, clojure/lazy-sequences, clojure/macros]
---
Clojure is fast enough for most programs as written. When it isn't, a small number of techniques fix most problems, and this
lesson covers them: measuring, avoiding reflection with type hints, building collections with transients, knowing how lazy
sequences really work, and **transducers**, which describe a series of transformations once and apply it anywhere, without
building the intermediate sequences in between.

## Measure first

Guessing where the time goes is unreliable. `time` runs an expression, prints how long it took and returns its value:

```clojure
(time (reduce + (range 1000000)))    ; => 499999500000 (and prints the elapsed time)
```

The JVM compiles code to machine code while it runs, so the first few runs are slower than the rest. Run a measurement several
times, and for serious work use a benchmarking library such as Criterium, which handles the warm-up and the statistics for you.

## Reflection and type hints

When Clojure compiles `(.length s)` without knowing the class of `s`, it can't pick the Java method in advance. It has to
look the method up by name every time the code runs, which is called **reflection** and is slow. Ask the compiler to tell you
when it happens by putting `(set! *warn-on-reflection* true)` at the top of a file.

A **type hint** tells the compiler the class, so it can call the method directly:

```clojure
(defn len [^String s] (.length s))
(len "hello")                     ; => 5
```

A hint is a promise. If you break it, the call fails at once instead of quietly falling back to reflection:

```clojure
(len (StringBuilder. "hi"))       ; throws ClassCastException
```

Without the hint the same function would accept anything that has a `length` method:

```clojure
(defn any-len [s] (.length s))
(any-len (StringBuilder. "hi"))   ; => 2
```

Hints go on parameters, on `let` names, or on the argument vector for a return type, such as `(defn f ^String [x] ...)`. Only
add them where a reflection warning appears in code that runs often.

### Numbers

Arithmetic on Clojure numbers normally works on boxed objects such as `java.lang.Long`. Inside a `loop` whose values start as
number literals, Clojure already uses primitive `long`s and `double`s, which are much faster. Hints such as `^long` and
`^double` on function parameters extend that to functions. Use them in the innermost loops of numeric code, and nowhere else.

## Transients

Building a large collection with `conj` or `assoc` creates a new persistent collection at every step. A **transient** is a
temporary mutable version that you build in place and then freeze:

```clojure
(defn squares [n]
  (persistent!
    (reduce (fn [v i] (conj! v (* i i))) (transient []) (range n))))

(squares 5)    ; => [0 1 4 9 16]
```

`transient` makes the temporary version, the functions with a `!` (`conj!`, `assoc!`, `dissoc!`, `pop!`) change it, and
`persistent!` turns it back into an ordinary collection. The rules are short:

- **Always use the return value** of `conj!` and `assoc!`, just as with `conj` and `assoc`. They usually return the same
  object, but not always. Code that ignores the return value works for small collections and silently loses data for large
  ones.
- Keep the transient inside one function. Hand out only the persistent result.

`into` already uses a transient internally, so `(into [] ...)` is fast without any of this.

## Chunked sequences

Lazy sequences built from vectors and ranges are realized in **chunks** of 32 items, not one at a time. This makes them much
faster, but it means that side effects in a `map` happen more often than you might expect:

```clojure
(def seen (atom 0))
(first (map (fn [x] (swap! seen inc) x) (range 100)))   ; => 0
@seen                                                   ; => 32
```

Asking for one item ran the function 32 times. This only matters when the function has side effects or is very expensive. If
it does, don't use a lazy sequence to control when work happens.

## Transducers

This is a short version. The lesson [Transducers: One Pipeline, Many Uses](/lesson/clojure/transducers) has the whole story, with
patterns and exercises.

A chain like `(->> coll (filter odd?) (map square) (reduce +))` builds a whole intermediate sequence after the `filter` and
another after the `map`. A **transducer** is a transformation step on its own, without a collection. You get one by calling
`map`, `filter`, `take`, `remove`, `mapcat` and their friends **without** the collection argument, and you combine them with
`comp`:

```clojure
(def odd-squares (comp (filter odd?) (map #(* % %))))
```

Note the order: the steps run from left to right, `filter` first, just as they would in a `->>` pipeline. The same transducer
can now be applied in several ways:

```clojure
(into [] odd-squares (range 10))        ; => [1 9 25 49 81]
(transduce odd-squares + (range 10))    ; => 165
(sequence odd-squares [1 2 3])          ; => (1 9)
(into #{} (map count) ["a" "bb" "cc"])  ; => #{1 2}
```

- `into` pours the results into a collection.
- `transduce` reduces them with a function, here `+`.
- `sequence` makes a lazy sequence.

In each case the items flow through all the steps one at a time, and no intermediate sequences are built. Because a transducer
knows nothing about where its items come from, the same one also works on other sources, such as a core.async channel created
with `(chan 10 odd-squares)`.

### What a transducer is

A transducer is a function that takes a **reducing function** (such as `conj` or `+`) and returns a new reducing function
that does its step and then passes the result on. A reducing function has three arities: no arguments to start, one argument
to finish, and two arguments to add an item to the result. Here is `map` as a transducer, written out by hand:

```clojure
(defn mapping [f]
  (fn [rf]
    (fn
      ([] (rf))
      ([result] (rf result))
      ([result x] (rf result (f x))))))

(into [] (mapping inc) [1 2 3])    ; => [2 3 4]
```

You will rarely need to write one, but seeing the shape makes clear why transducers compose: each step just wraps the next
one.

## Summary

Measure before you change anything. Type hints remove reflection, and `*warn-on-reflection*` finds it. Transients build big
collections quickly, as long as you use the return values. Lazy sequences are realized in chunks of 32. Transducers describe
a pipeline without a collection, combine with `comp` from left to right, and run with `into`, `transduce` or `sequence`,
without building intermediate sequences.
