---
id: clojure/logic
title: Logic
source: original
requires: [clojure/maps-keywords-and-sets]
---
Programs spend much of their time choosing: charge a child's fare or an adult's, warn about a full disk, retry or
give up. This lesson is about how Clojure makes choices. It also contains the most important quirk of the
language's idea of "true", which is worth understanding properly before going any further.

## `if` is an expression

The basic decision has three parts: a test, what to do if it is truthy, and what to do otherwise.

```clojure
(defn describe-temperature [degrees]
  (if (> degrees 25)
    "warm"
    "cool"))

(describe-temperature 30)   ; => "warm"
```

Two things to notice. First, `if` is an **expression**: it produces a value, which is why the function above
needs no `return`. Whichever branch runs, its value is the value of the `if`. Second, the "otherwise" branch is
optional. A one-armed `if` whose test fails produces `nil`:

```clojure
(if (> 10 20) "big")        ; => nil
```

## Asking questions

A function that answers yes or no is called a **predicate**. By convention many of them end in `?`:

```clojure
(= 3 (+ 1 2))               ; => true      equality is a single =
(= 1 1 1 1)                 ; => true      it accepts any number of arguments
(not= "a" "b")              ; => true
(< 1 2 3)                   ; => true      ascending? works with several arguments too
(>= 5 5)                    ; => true

(number? 7)  (string? "x")  (keyword? :k)  (nil? nil)   ; ask about types and nil
(even? 4)    (zero? 0)      (pos? 3)       (neg? -1)    ; ask about numbers
```

`=` compares **values**, not identities: two separate vectors holding the same items are equal.

To combine questions use `not`, `and` and `or`:

```clojure
(defn can-ride? [age height-cm accompanied?]
  (and (>= height-cm 110)
       (or (>= age 8) accompanied?)))
```

`and` and `or` **short-circuit**: they stop as soon as the answer is known, so in `(and false (explode))` the
second part never runs.

## What counts as true

This is the quirk. In a test, Clojure treats exactly **two** values as false: `false` and `nil`. **Everything
else is true**, including things that are false in some other languages:

```clojure
(if 0 "yes" "no")           ; => "yes"
(if "" "yes" "no")          ; => "yes"
(if [] "yes" "no")          ; => "yes"     an empty collection is still true
(if "false" "yes" "no")     ; => "yes"     it is just a non-empty string
(if nil "yes" "no")         ; => "no"
```

People say a value is **truthy** or **falsey** to mean "treated as true/false", and keep the words `true` and
`false` for the two actual booleans.

This has a consequence you must know: `and` and `or` return **one of their arguments**, not necessarily a boolean.

```clojure
(and 1 "two")               ; => "two"        the last value, if all are truthy
(and 1 nil "two")           ; => nil          the first falsey one
(or nil false :fallback)    ; => :fallback    the first truthy one
```

That makes `or` a neat way to supply a default: `(or (:colour plant) "green")`. It also means you should **not**
write tests such as `(if (= (ready?) true) ...)`. The function might return something truthy that is not exactly
`true`, and your test would wrongly say no. Just write `(if (ready?) ...)`.

## Several things at once: `do` and `when`

Each branch of an `if` is a single expression. To run several, group them with `do`, which evaluates its
expressions in order and returns the last:

```clojure
(if (> usage 90)
  (do (println "Disk almost full!")
      :warned)
  :fine)
```

When there is only the "yes" branch, `when` is tidier. It takes a test and any number of body expressions, with no
`do` needed, and returns `nil` if the test fails:

```clojure
(when (> usage 90)
  (println "Disk almost full!")
  (println "Please clean up."))
```

## Many branches: `cond` and `case`

Three or more outcomes written with nested `if`s turn into a staircase. `cond` takes pairs of *test, result* and
returns the result of the first test that is truthy:

```clojure
(defn fare [age]
  (cond
    (< age 5)  0
    (< age 18) 2
    (< age 65) 5
    :else      3))
```

`:else` is not special syntax. It is just a keyword, and any keyword is truthy, so that last pair always matches.
If no pair matches and you have no `:else`, `cond` returns `nil`, so remember the catch-all.

When you are comparing one value against fixed constants, `case` is more direct:

```clojure
(defn day-type [day]
  (case day
    (:sat :sun) "weekend"
    :fri        "almost weekend"
    "weekday"))                 ; a lone last expression is the default
```

The constants in a `case` are **not evaluated** (write them as they are, grouping alternatives in a list), and if
there is no default and nothing matches, `case` throws an exception.

## When things go wrong on purpose: exceptions

Sometimes a function cannot continue and should say so loudly. `throw` raises an exception, and `ex-info` is the
easy way to make one: a message plus a map of details.

```clojure
(defn withdraw [balance amount]
  (when (> amount balance)
    (throw (ex-info "Insufficient funds" {:balance balance :wanted amount})))
  (- balance amount))
```

`try` with `catch` handles one. The `catch` names the type of exception it handles, and for ones made by `ex-info`
that type is `clojure.lang.ExceptionInfo`. `ex-message` and `ex-data` read the message and the map back:

```clojure
(try
  (withdraw 50 80)
  (catch clojure.lang.ExceptionInfo e
    (str "Refused: " (ex-message e))))      ; => "Refused: Insufficient funds"
```

If nothing is thrown, the `try` simply returns the value of its body. (A `finally` clause, which runs either
way, is also available for clean-up.)

## A note on style

When brackets pile up at the end of nested code, close them all on the last line, together. Putting each closing
bracket on its own line is considered noisy, and tools indent your code for you anyway.

## Summary

- `if` and friends are expressions that return values, so you often write them as the *body* of a function.
- Only `false` and `nil` are falsey. Test with the value itself, not with `(= x true)`.
- `and` / `or` return one of their arguments, which makes `(or x default)` a common idiom.
- `do` groups expressions, `when` is a one-armed `if` with a body, `cond` and `case` handle many branches.
- `throw` / `ex-info` and `try` / `catch` deal with failures.
