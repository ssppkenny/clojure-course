**Tools:** `(atom value :validator f)` refuses any new value for which `f` returns false, by throwing an
`IllegalStateException`. Catch it with `try`/`catch`.

```clojure
(def a (atom 1 :validator pos?))
(try (reset! a -1) (catch IllegalStateException _ :no))   ; => :no
```

## Steps

1. Create the atom with `(atom 100 :validator (fn [b] (>= b 0)))`.
2. In `withdraw!`, wrap the `swap!` in a `try`.
3. Catch `IllegalStateException` and return `:refused`.
