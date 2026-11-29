---
id: clojure/destructuring
title: Destructuring
source: original
requires: [clojure/lazy-sequences]
---
Data in Clojure is often nested: a vector of pairs, a map holding a vector of maps. Getting a value out of such a
structure with `first`, `nth` and `get`, one step at a time, is tedious and hides what you are really after.
**Destructuring** lets you describe the *shape* of the data in the place where you would normally put a name, and
Clojure binds the parts for you. It works in `let` and in function parameters.

## Taking a sequence apart

Put a vector of names where a single name would go, and the items are bound in order:

```clojure
(def point [3 4 5])

(let [[x y z] point]
  (+ x y z))            ; => 12

(let [[x y] point]      ; fewer names than items: the extra is ignored
  [x y])                ; => [3 4]
```

Missing items give `nil`, so a longer pattern than the data is not an error. Use `_` for a position you don't
care about, by convention a name that means "ignored", and `&` to gather the rest:

```clojure
(let [[_ second-item] [10 20 30]] second-item)        ; => 20
(let [[head & tail] [1 2 3 4]] [head tail])           ; => [1 (2 3 4)]
```

You can nest patterns to match nested data, and mirror the structure of the value:

```clojure
(let [[[a b] [c d]] [[1 2] [3 4]]]
  [a d])                 ; => [1 4]
```

The pattern is written with square brackets even when the data is a list. It stands for "any sequential thing".
Strings work too, as a sequence of characters: `(let [[a b] "hi"] [a b])` gives `[\h \i]`.

## In function parameters

The same patterns work in the parameter list of `fn` and `defn`, with the value supplied by the caller:

```clojure
(defn add-pair [[a b]]
  (+ a b))

(add-pair [3 4])                  ; => 7
```

Note the double brackets: the outer ones are the parameter list, the inner ones are the pattern for the first
argument. You can mix ordinary parameters and patterns freely.

## Taking a map apart

For maps, the pattern is a map too, but **backwards**: you write the *name* first and the *key* second, as in
"bind this name to what is under that key":

```clojure
(def user {:name "Ana" :age 31 :city "Lisbon"})

(let [{n :name, a :age} user]
  (str n " is " a))                   ; => "Ana is 31"
```

Since you almost always want the name to match the key, there is a shortcut, `:keys`:

```clojure
(let [{:keys [name age]} user]
  (str name " is " age))              ; the same, with less repetition
```

Maps nest like vectors do, and the two kinds mix:

```clojure
(def order {:id 7
            :customer {:name "Ana" :address {:city "Lisbon"}}
            :items [{:sku "a1" :qty 2} {:sku "b2" :qty 1}]})

(let [{{name :name {city :city} :address} :customer
       [first-item] :items} order]
  [name city (:sku first-item)])      ; => ["Ana" "Lisbon" "a1"]
```

Read it from the outside in: a map pattern, whose `:customer` entry is matched by another map pattern, and so on.
It is "value, then key", all the way down.

## Two useful extras

Inside a map pattern you can also write:

- `:as whole` to bind the **entire** map as well as its parts. Destructuring consumes the argument, so this is how
  you keep the original, for example to `assoc` onto it.
- `:or {name "stranger"}` to supply **defaults** for keys that are missing.

```clojure
(defn greet [{:keys [name title] :or {title "friend"} :as person}]
  (assoc person :greeting (str "Hello, " title " " name)))

(greet {:name "Bo"})
;; => {:name "Bo", :greeting "Hello, friend Bo"}
```

`:or` only applies when the key is *absent*; a key present with the value `nil` keeps its `nil`.

## Know when to stop

A pattern five levels deep that digs out one value is *shorter* than the alternative, but it is hard to read.
Destructure a level or two, give things names, and do the rest in a second step. Write the pattern that you
could explain to a colleague in one sentence.

Also, destructuring belongs to **local bindings**: `let`, `fn`, `defn`, `loop`. You cannot use it directly in a
`def`. If you need it there, put a `let` inside:

```clojure
(def home-city (let [{{c :city} :address} user] c))
```

## Summary

- Patterns bind names to parts of a collection: `[a b]` for sequences, `{n :key}` or `{:keys [...]}` for maps.
- `_` ignores a position, `& rest` gathers the leftovers, `:as` keeps the whole, `:or` supplies defaults.
- They nest and mix to match nested data, and work in `let` and in parameter lists.
- Keep patterns readable, and use a `let` if you need one inside a `def`.
