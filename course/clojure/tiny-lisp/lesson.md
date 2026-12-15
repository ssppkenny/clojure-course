---
id: clojure/tiny-lisp
title: A Tiny Lisp in Clojure
source: original
requires: [clojure/read-and-eval, clojure/recursion]
---
The best way to understand a language is to write a small version of it. Clojure code is data, so an interpreter for a small
Lisp, written in Clojure, takes only a page. In this lesson you build one step by step: numbers, variables, calls, `if`, `let`,
functions with closures, and recursion. The ideas in this lesson come from [Structure and Interpretation of Computer Programs](https://mitpress.mit.edu/9780262510875/structure-and-interpretation-of-computer-programs/) by Abelson and Sussman, a book written in Scheme. The examples and exercises here are original, written for Clojure.

## Expressions are data

A program is a number, a symbol, or a list. Reading text gives you that data, and the interpreter's job is to turn each
expression into a value, using an **environment**: a map from symbols to values.

```clojure
(read-string "(+ 1 (* 2 3))")    ; => (+ 1 (* 2 3))
```

Our function is `(evaluate expr env)`. The rules:

1. A number, string or other constant evaluates to itself.
2. A symbol evaluates to what the environment holds for it.
3. A list is a call: evaluate every item, then apply the first (now a function) to the rest.

```clojure
(declare evaluate)

(def primitives {'+ + '- - '* * '< < '= =})

(defn evaluate [expr env]
  (cond
    (symbol? expr) (if (contains? env expr)
                     (env expr)
                     (throw (ex-info (str "Unbound symbol: " expr) {})))
    (seq? expr)    (let [[f & args] (map #(evaluate % env) expr)]
                     (apply f args))
    :else          expr))

(evaluate '(+ 1 (* 2 3)) primitives)    ; => 7
```

## Special forms: if

Calls evaluate **all** their parts. That cannot work for `if`: in `(if (< 1 2) "yes" (explode))`, the `else` part must not be
evaluated at all. To see why `if` cannot be an ordinary function, try one:

```clojure
(defn my-if [test then else]
  (if test then else))

(my-if true "yes" (println "and this ran too"))    ; prints, then returns "yes"
```

All three arguments were evaluated before `my-if` began. So `if` is a **special form**: the interpreter looks at the
first symbol before it evaluates anything. The same goes for `quote`, which must not evaluate its argument at all.

```clojure
(defn evaluate [expr env]
  (cond
    (symbol? expr) (if (contains? env expr)
                     (env expr)
                     (throw (ex-info (str "Unbound symbol: " expr) {})))
    (seq? expr)
    (let [[head & more] expr]
      (case head
        quote (first more)
        if    (let [[test then else] more]
                (if (evaluate test env)
                  (evaluate then env)
                  (evaluate else env)))
        (let [[f & args] (map #(evaluate % env) expr)]
          (apply f args))))
    :else expr))

(evaluate '(if (< 1 2) "yes" boom) primitives)    ; => "yes"
(evaluate '(quote (1 2 3)) primitives)            ; => (1 2 3)
```

The symbol `boom` is not in the environment, and the interpreter doesn't mind, because the `else` branch is never touched.

## Names with let

`(let [x 5 y (+ x 1)] body)` evaluates the values one after the other, adding each name to the environment, and then evaluates
the body in the extended environment. Since the environment is an immutable map, "extended" simply means `assoc`:

```clojure
(let [env (assoc primitives 'x 5)] (env 'x))    ; => 5
```

## Functions and closures

`(fn [x] body)` makes a function. It has to remember its parameters, its body, and **the environment it was created in**, because
the body may use names that were in scope there. We store these in a map called a **closure**. Calling a closure evaluates
its body in its saved environment plus the arguments.

```clojure
(defn apply-fn [f args]
  (if (map? f)
    (evaluate (:body f) (merge (:env f) (zipmap (:params f) args)))
    (apply f args)))
```

Closures are what allow a function to return another function that remembers a value: `(adder 10)` returns a function that
keeps `n` = 10.

## Recursion: a name for the function itself

A closure that is saved in the environment at the moment it is created cannot contain itself, since it does not exist yet. Clojure has
a fix that we copy: an `fn` can have a name, `(fn fact [n] ...)`, and while the function runs, that name refers to the function.
We add the closure itself to the environment when we call it.

Putting it all together:

```clojure
(declare apply-fn)

(defn evaluate [expr env]
  (cond
    (symbol? expr) (if (contains? env expr)
                     (env expr)
                     (throw (ex-info (str "Unbound symbol: " expr) {})))
    (seq? expr)
    (let [[head & more] expr]
      (case head
        quote (first more)
        if    (let [[test then else] more]
                (if (evaluate test env)
                  (evaluate then env)
                  (evaluate else env)))
        let   (let [[bindings body] more]
                (evaluate body
                          (reduce (fn [e [name value]] (assoc e name (evaluate value e)))
                                  env
                                  (partition 2 bindings))))
        fn    (let [[a b c] more]
                (if (symbol? a)
                  {:name a :params b :body c :env env}
                  {:params a :body b :env env}))
        (apply-fn (evaluate head env) (map #(evaluate % env) more))))
    :else expr))

(defn apply-fn [f args]
  (if (map? f)
    (evaluate (:body f)
              (merge (:env f)
                     (when (:name f) {(:name f) f})
                     (zipmap (:params f) args)))
    (apply f args)))

(evaluate '((fn fact [n] (if (< n 2) 1 (* n (fact (- n 1))))) 10) primitives)
; => 3628800
```

About 35 lines, and it can run a recursive factorial. It is missing a lot: `def`, `cond`, strings and collections beyond
the constants, macros, error messages with locations. It is also slow, because it re-reads the structure of the code every time. The
real Clojure compiler does the "reading" once and then runs fast code. But the shape is the same.

## Programs from text

With `read-string` the interpreter can run text:

```clojure
(defn run [text]
  (evaluate (read-string text) primitives))

(run "(let [square (fn [x] (* x x))] (square 12))")    ; => 144
```

## Summary

An interpreter is a function from an expression and an environment to a value. Constants and symbols are simple, calls
evaluate their parts, and **special forms** such as `if`, `quote`, `let` and `fn` look at the code before evaluating it. A closure is
a function together with its environment, and a name on the `fn` gives it recursion.
