---
id: clojure/read-and-eval
title: Read and Eval
source: original
requires: [clojure/core-async]
---
Clojure's syntax, all those brackets, is not an accident or a matter of taste. It follows from a design decision
that makes the language unusually powerful: **Clojure code is written in Clojure's own data structures.** This
lesson shows what that means, introduces the two functions that sit at the heart of the language, `read` and `eval`,
and ends with a small experiment, writing your own evaluator.

> **In this course** the exercises run in a namespace of their own, so whatever `eval` defines is discarded before
> your next Run. One thing to avoid: `(read)` with no arguments reads from standard input, which here is the
> connection to this page, so it would swallow the page's own next message and end in a timeout. Use `read-string`,
> which reads from a string.

## Code that looks like data

Compare these two lines:

```clojure
'(+ 1 2 3)
(+ 1 2 3)
```

The first has a quote, so Clojure does not evaluate it. It is simply a list of four items: the symbol `+` and three
numbers. The second is a call that produces `6`. The text is identical. Only the quote differs. So a function call
**is** a list, whose first item names the function. In the same way, the parameters in a `defn` are a vector, and a
map in your code is a map. There is no separate "code" format hidden behind the text: a program is data, which can be
inspected, built and changed like any other data.

A language with this property is called **homoiconic** (roughly, "same representation"). It is why the syntax is so
uniform, and it is the foundation for macros, which come next.

## `read`: text to data

Reading is the first of the two steps that turn program text into action. **`read-string`** takes a string and
returns the first Clojure value it describes, **without running anything**:

```clojure
(read-string "42")                 ; => 42
(read-string "[1 :two \"three\"]") ; => [1 :two "three"]
(read-string "(+ 1 2)")            ; => (+ 1 2), a list: not 3
```

(`read` does the same for a stream of characters, such as a file or the keyboard.) That the code of a program can be
read into ordinary lists and vectors makes tools easy to write: loading a whole source file into a vector of
expressions is a loop around one call to `read`.

## `eval`: data to action

The second step is **`eval`**, which takes data that looks like code and runs it:

```clojure
(eval '(+ 1 2))                    ; => 3
(eval 42)                          ; => 42    numbers, strings and keywords evaluate to themselves

(def city "Oslo")
(eval 'city)                       ; => "Oslo"    a symbol is looked up
(eval '(count city))               ; => 4         a list is a call
```

The point is not how `eval` works but what it accepts: **ordinary data**. So you can build code with ordinary
functions such as `list` and `vector`, and then run it:

```clojure
(def name-sym 'shout)
(def params (vector 'text))
(def body (list 'str 'text "!"))

(eval (list 'defn name-sym params body))     ; defines a function called shout
(shout "hey")                                ; => "hey!"
```

Put them together and a whole interactive session is only a few lines, which is why every Clojure programmer
eventually writes one:

```clojure
(defn my-repl []
  (loop []
    (println (eval (read)))
    (recur)))
```

That is **R**ead, **E**val, **P**rint and **L**oop, and almost no code, because `eval` does the real work.

## Your own evaluator

`eval` is an ordinary function, so you can ask whether you could write one yourself. A toy version is a good way to
see how a language works inside. Start with the rules. Numbers, strings and keywords evaluate to themselves. A symbol
is looked up. A vector evaluates each of its items. A list is a call: evaluate every item, then apply the first (now a
function) to the rest.

```clojure
(declare evaluate)

(defn lookup [sym]
  (deref (ns-resolve *ns* sym)))

(defn evaluate-items [items]
  (map evaluate items))

(defn evaluate [form]
  (cond
    (or (number? form) (string? form) (keyword? form)) form
    (symbol? form)  (lookup form)
    (vector? form)  (vec (evaluate-items form))
    (list? form)    (let [[f & args] (evaluate-items form)]
                      (apply f args))
    :else           :cannot-evaluate))

(evaluate '(+ 1 (* 2 3)))        ; => 7
(evaluate '[1 (inc 1) "x"])      ; => [1 2 "x"]
```

It is only a fraction of Clojure: no `if`, no `def`, no macros, and it is slow compared with the real thing. The real
`eval` is more involved, because Clojure is a **compiled** language: it generates code for a form and runs that,
rather than interpreting it step by step. But writing the toy teaches more about the language than reading about it.

## Metadata: data about data

Because values are plain data, Clojure lets you attach **extra information** to a value without changing the
value. This is **metadata**, a map attached with `with-meta` or the `^` shorthand, and read with `meta`:

```clojure
(def a (with-meta [1 2 3] {:source "sensor-1"}))
(def b (with-meta [1 2 3] {:source "sensor-2"}))

(meta a)          ; => {:source "sensor-1"}
(= a b)           ; => true     metadata does not take part in equality
```

You have already used it: `^:dynamic` on a var, and the docstring of a function, which is stored in the metadata of its
var (`(meta #'some-function)` shows the `:doc`, `:arglists`, `:name`, the namespace and the line number). And of course
metadata is itself just a map, so all the map functions work on it.

## Cautions

**Avoid `eval` in real programs.** `(eval '(+ 1 1))` makes the Clojure compiler run every time it is called, instead
of once at build time as plain `(+ 1 1)` would. And it does not see local names:

```clojure
(def x 1)
(let [x 1000]
  (eval '(+ x 1)))       ; => 2: it uses the var x, not the local one
```

The legitimate uses are tools, such as a REPL, and rare programs that do not know until run time what code they must
run. For everything else, ordinary functions and macros are better.

**`read` can run code.** Under some settings the reader supports a syntax for evaluating code *while reading*:
`(read-string "#=(println \"hello\")")` really prints. So never use `read` or `read-string` on text you do not
trust. Use the reader from `clojure.edn` instead, which reads only plain data (EDN is the name of Clojure's data
notation) and refuses the dangerous syntax:

```clojure
(require '[clojure.edn :as edn])
(edn/read-string "{:a [1 2]}")        ; => {:a [1 2]}
```

## Tagged literals

EDN can be extended with **tags**: a `#` and a name in front of an ordinary value says what the value means. Two tags are built
in. `#inst` is a moment in time and `#uuid` is a unique id:

```clojure
(clojure.edn/read-string "#inst \"2024-05-01T10:00:00Z\"")   ; => #inst "2024-05-01T10:00:00.000-00:00"
```

For your own tags, give `clojure.edn/read-string` a map of `:readers`, from tag symbol to the function that turns the plain
value into what you want. Tags without a namespace are reserved for Clojure, so give yours one:

```clojure
(clojure.edn/read-string {:readers {'shop/money (fn [cents] {:cents cents})}}
                         "[#shop/money 250 #shop/money 99]")   ; => [{:cents 250} {:cents 99}]
```

For tags in source code, rather than in data you read, a file called `data_readers.clj` on the classpath maps tags to
functions for the Clojure reader itself.

## JSON

EDN is the natural format between Clojure programs, but most other programs speak JSON. The `clojure.data.json` library
reads and writes it. Turn object keys into keywords as they are read with `:key-fn`:

```clojure
(require '[clojure.data.json :as json])
(json/read-str "{\"name\":\"Ana\",\"tags\":[\"a\",\"b\"]}" :key-fn keyword)   ; => {:name "Ana", :tags ["a" "b"]}
(json/write-str {:name "Ana" :age 3})                                        ; => "{\"name\":\"Ana\",\"age\":3}"
```

JSON has fewer kinds of value than Clojure, so a round trip loses information. Keywords become strings, sets become arrays,
and dates become strings:

```clojure
(json/read-str (json/write-str {:status :open :tags #{"x"} :at (java.util.Date. 0)}) :key-fn keyword)
;; => {:status "open", :tags ["x"], :at "1970-01-01T00:00:00Z"}
```

So code that reads JSON usually has a small step that restores the types: keywords for statuses, a set for tags,
`java.time.Instant/parse` for dates. EDN keeps all of them, and **Transit**, another format from the Clojure world, carries
Clojure's types over JSON when you need both.

## Summary

Code and data share one representation, so `read` can turn text into data, `eval` can turn data into action, and you
can build programs out of lists with ordinary functions. Metadata attaches extra information to values without changing
them. Reserve `eval` for tools, and use the EDN reader for untrusted data.

## New since the first edition: parsing text safely

To turn text into a number, `read-string` is the wrong tool: it runs the Clojure reader on whatever it is given. Clojure 1.11
added small parsers that return `nil` when the text is not valid, instead of throwing:

```clojure
(parse-long "42")          ; => 42
(parse-long "4x2")         ; => nil
(parse-double "2.5")       ; => 2.5
(parse-boolean "true")     ; => true
(parse-uuid "nope")        ; => nil
```

Clojure 1.10 also added `requiring-resolve`, which loads a namespace if needed and then looks up a symbol in it:
`((requiring-resolve 'clojure.string/upper-case) "dune")`.
