**Tools:** `#'name` (hash, quote, name) evaluates to the var itself. `deref`, or `@` in front of a var, gets the value
inside it.

```clojure
(def mood "calm")
(def the-mood-var #'mood)
(deref the-mood-var)        ; => "calm"
@the-mood-var               ; => "calm"
```

## Steps

1. `the-var` is `def` of `#'colour`.
2. `the-value` is `def` of `(deref the-var)`.
