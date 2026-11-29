**Tools:** `(s/valid? spec value)` tells whether the value matches. `(s/and p1 p2 ...)` combines predicates, and every one must
pass, in order. A predicate is a function that returns truthy or falsy, and a function literal will do.

```clojure
(def small-even (s/and int? even? #(< % 10)))
(s/valid? small-even 4)     ; => true
```

## Steps

1. `between-10-and-100` is a `def`.
2. Its value is `(s/and number? ...)`: check that it is a number first.
3. Add two more predicates: `#(> % 10)` and `#(< % 100)`.
