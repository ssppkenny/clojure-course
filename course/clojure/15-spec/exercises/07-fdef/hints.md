**Tools:** `(s/fdef f :args (s/cat :a spec :b spec))` describes the arguments of `f`. It only does something once you
**instrument**: ``(st/instrument `f)``. The backquote turns `f` into a fully qualified symbol, as `instrument` needs. A bad
call then throws an `ExceptionInfo`.

```clojure
(defn double-it [n] (* 2 n))
(s/fdef double-it :args (s/cat :n number?))
(st/instrument `double-it)
(double-it "x")     ; throws: did not conform to spec
```

## Steps

1. Write `(s/fdef find-item ...)` with `:args (s/cat ...)`.
2. The two argument specs are `:name string?` and `:items (s/coll-of map?)`.
3. Then write ``(st/instrument `find-item)`` (note the backquote).
