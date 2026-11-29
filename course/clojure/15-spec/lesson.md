---
id: clojure/spec
title: Spec
source: original
requires: [clojure/tests]
---
Clojure programs pass around ordinary data (vectors, maps, strings), and rarely declare types for them. What
matters is the **shape**: "this is a map with a `:name` string and an `:age` that is a whole number". When data
comes from outside, a file, a form, another service, you want to check its shape before you trust it. `clojure.spec`
is a library for describing shapes and checking values against them. It can also explain *why* a value is wrong,
check function arguments, and generate test data.

> **In this course** the exercises have `clojure.spec.alpha` already required as `s` (and `clojure.spec.test.alpha`
> as `st` where needed). Specs are kept in a registry that is shared by the whole Java process, but whatever you
> register is **discarded before your next Run**, so a stale spec from an earlier attempt can never help you.

## Predicates and `valid?`

The simplest spec is just a **predicate**: a function that returns truthy for good values. `s/valid?` applies one:

```clojure
(s/valid? string? "hello")      ; => true
(s/valid? string? 42)           ; => false
(s/valid? pos-int? 7)           ; => true
```

Hand-written checks like `(and (map? x) (string? (:name x)) (pos-int? (:age x)))` work, but they do not scale
and cannot explain themselves. Specs are composable, so you build up from small ones.

## Combining specs

`s/and` requires all of its parts, in order, and `s/or` accepts any one of them. Because `s/or` will later tell you
*which* branch matched, each alternative needs a **label**:

```clojure
(def small-count (s/and int? #(< 0 % 100)))

(def id (s/or :number int? :text string?))

(s/valid? small-count 50)       ; => true
(s/valid? id "abc-1")           ; => true
(s/valid? id :nope)             ; => false
```

## Collections

`s/coll-of` says "a collection whose items all satisfy this spec". `s/cat` describes a **sequence with a known
pattern**, each part with a label:

```clojure
(s/valid? (s/coll-of string?) ["a" "b"])                   ; => true

(def entry (s/cat :name string? :score number?))
(s/valid? entry ["ana" 9.5])                               ; => true
(s/conform entry ["ana" 9.5])                              ; => {:name "ana", :score 9.5}
```

Regex-style operators let a sequence spec be flexible: `s/?` for optional, `s/*` for zero or more, and `s/+` for one
or more.

## Specs for maps

`s/keys` describes a map by the keys it should contain. This is where specs have a distinctive idea: the keys are
named by **namespaced keywords**, and those names are looked up in a global **registry**. You register a spec for a
name with `s/def`:

```clojure
(s/def :person/name string?)
(s/def :person/age (s/int-in 0 150))        ; a whole number from 0 up to, not including, 150
(s/def :person/email string?)

(s/def :app/person
  (s/keys :req-un [:person/name :person/age]
          :opt-un [:person/email]))

(s/valid? :app/person {:name "Ana" :age 31})                  ; => true
(s/valid? :app/person {:name "Ana"})                          ; => false: age is required
(s/valid? :app/person {:name "Ana" :age 31 :email 12})        ; => false: a present email is checked
```

The `-un` in `:req-un` means that the keys in the actual data are **un**qualified (`:name`), while the specs are named
with qualified keywords (`:person/name`). A key listed under `:opt-un` may be absent, but if present its value is
checked. Extra keys are allowed. Because specs live in a registry, any code in the program can say `:app/person` and
get the same check. (When the current namespace is `app`, `::person` is shorthand for `:app/person`.)

## Why did it fail?

`s/explain` prints the reason a value does not conform. `s/explain-data` returns it as data. `s/conform` returns
the parsed value (or the keyword `:clojure.spec.alpha/invalid`), which for labelled specs shows which branch matched:

```clojure
(s/explain :app/person {:name "Ana" :age 200})
;; 200 - failed: (int-in-range? 0 150 %) in: [:age] at: [:age] spec: :person/age

(s/conform id "abc-1")        ; => [:text "abc-1"]
```

## Specs for functions

`s/fdef` describes a function's arguments (and optionally its return value and the relation between them), separately
from the function:

```clojure
(defn describe-person [person]
  (str (:name person) " (" (:age person) ")"))

(s/fdef describe-person
  :args (s/cat :person :app/person)
  :ret string?)
```

Checking arguments on every call costs time, so it is off by default. `st/instrument` turns it on for a function, so
bad calls throw an exception that says what was wrong, which is excellent during development and in tests:

```clojure
(st/instrument `describe-person)         ; the backquote makes a fully qualified symbol
(describe-person {:name 5})              ; throws: did not conform to spec
```

And because the spec says what valid arguments look like, spec can *generate* them: `st/check` calls the function
with many generated arguments and checks the `:ret` spec and an optional `:fn` spec relating arguments to result.
That gives you a property test without writing the generators.

## Traps

- **A misspelled name makes a spec that checks nothing.** If you register `:person/nmae` but list `:person/name` in
  `s/keys`, there is simply no spec for `:person/name`, and any value passes, with no warning. When a spec is
  strangely permissive, compare the names carefully.
- **The registry is global to the process.** Specs must be loaded (required) in each process that wants them.
- **Specs describe shape, not meaning.** `s/int-in 0 150` accepts 149 for an age, and cannot know it is wrong for your
  case.

## Summary

Specs are values: predicates, or built from `s/and`, `s/or`, `s/coll-of`, `s/cat` and `s/keys`. Register named specs
with `s/def`; check with `s/valid?`, explain with `s/explain`, parse with `s/conform`. `s/fdef` with `st/instrument`
checks calls, and with `st/check` tests the function with generated data.
