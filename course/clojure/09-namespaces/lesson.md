---
id: clojure/namespaces
title: Namespaces
source: original
requires: [clojure/def-symbols-and-vars]
---
As a program grows you create hundreds of names, and sooner or later two of them collide: one `process` for orders
and another for images. Clojure's answer is the **namespace**: a named container that holds a set of vars, so the
same short name can mean different things in different places. This lesson shows how namespaces work, how to use
code from other ones, and how to keep long names under control.

> **How this course handles namespaces.** Each exercise starts in its own fresh namespace. Namespaces that your
> code creates with `ns`, and libraries it loads with `require`, are thrown away before your next Run, and
> **Check** runs in the exercise's own namespace whichever namespace your code ended in. A stale definition from an
> earlier attempt can therefore never help you.

## A namespace is a table of names

Every `def` puts a var into the **current namespace**, which is a lookup table from symbols to vars. When you use a
name, Clojure looks it up in the current namespace. A fresh session starts in a namespace called `user`.

`ns` creates a namespace and switches to it:

```clojure
(ns weather)

(def freezing 0)
(defn cold? [t] (< t freezing))
```

Now `freezing` and `cold?` belong to `weather`. Calling `(ns user)` switches back, and `(ns weather)` returns to the
existing one, with its contents intact. The vars of one namespace are separate from the vars of another, so you can
have a `cold?` in each.

To reach into another namespace, write a **qualified symbol**: the namespace, a slash, the name:

```clojure
(ns user)
(weather/cold? -5)      ; => true
```

## Using libraries: `require`

Clojure ships with many namespaces that are not loaded until you ask: `clojure.string`, `clojure.set`,
`clojure.data` and more. Use one before loading it and you get an error. `require` loads it:

```clojure
(require 'clojure.string)
(clojure.string/upper-case "hi")      ; => "HI"
```

A subtle point: Clojure compiles a whole top-level form **before** running it. If the `require` is *inside* the
function that uses the library, the compiler has already met the unknown name and fails. Put `require` in its own
form, above the code that needs it.

Qualified names get long, so give the namespace an **alias**:

```clojure
(require '[clojure.string :as string])
(string/upper-case "hi")
```

The alias is yours to choose and applies to the namespace where you wrote it. You can also pull individual names
in with `:refer`:

```clojure
(require '[clojure.string :refer [upper-case]])
(upper-case "hi")
```

Use `:refer` sparingly. It copies names into your namespace and can silently shadow one you already have, or even
one of the core functions. An alias usually reads better, because you can see where each function comes from.

## In a source file

Real programs put their namespaces in files, and the `ns` form at the top declares what the file needs:

```clojure
(ns shop.checkout
  (:require [clojure.string :as string]
            [shop.pricing :as pricing])
  (:import (java.util Date)))
```

Note the differences from the stand-alone version: here it is `:require`, a keyword, **without** quotes, while the
stand-alone form is `require` with a quoted argument. A namespace's name tells Clojure which file to load:
`shop.pricing` lives in `shop/pricing.clj` on the class path, with dots turning into folders, and dashes in a name
turning into underscores in the file name.

## Namespaces are values too

The current namespace is always available as `*ns*`. A few functions inspect namespaces:

```clojure
(find-ns 'weather)          ; the namespace named weather, or nil
(ns-map 'weather)           ; a map of every name it knows, symbol -> var
(namespace 'weather/cold?)  ; => "weather"   the namespace part of a qualified symbol
(name 'weather/cold?)       ; => "cold?"
```

A qualified symbol is just a name with a prefix: `'nowhere/thing` is a fine value even if no such namespace
exists. Keywords can be qualified too. `:weather/freezing` is explicit, and `::freezing` fills in the current
namespace for you, which makes them useful when you need keys that cannot clash with anyone else's.

## Where `println` comes from

Why can you write `println` without a prefix? Because `ns` automatically makes everything from `clojure.core`
available in each new namespace. Those fundamental functions are simply the ones you do not need to qualify.

Namespaces have **no hierarchy**: `shop` and `shop.pricing` are two unrelated names to Clojure. The dots are for
humans, and for mapping to files.

## Reloading in a live session

`require` loads a namespace once; asking again does nothing. While developing you often edit a file and want the
new code, so add `:reload`:

```clojure
(require 'shop.pricing :reload)
```

Reloading does not erase old definitions: a function you renamed in the file still lingers in the live namespace
until you remove it with `(ns-unmap 'shop.pricing 'old-name)`. And for a definition you do *not* want re-run on every
reload, such as one that is slow or has side effects, use `defonce`, which binds a name only the first time.

## Summary

- A namespace is a named table of vars; `ns` creates one and makes it current.
- Qualified symbols `ns/name` reach other namespaces.
- `require` loads libraries (in its own form, first); `:as` gives an alias, `:refer` copies names, sparingly.
- In files, the `ns` form's `:require` and `:import` do the same thing, with keywords and no quotes.
- Namespaces, symbols and keywords can all be inspected and qualified, and `defonce` and `:reload` help in development.
