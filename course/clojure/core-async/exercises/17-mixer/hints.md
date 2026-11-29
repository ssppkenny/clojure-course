**Tools:** `(a/mix out)`, `(a/admix m ch)` and `(a/toggle m {ch {:mute true}})`.
`toggle` takes **one map** from channels to states, so build it from the list.

```clojure
;; a similar function: build a map from a collection
(into {} (map (fn [x] [x {:mute true}])) [:a :b])
;; => {:a {:mute true}, :b {:mute true}}
```

## Steps

1. Make `out` with `(chan 10)` and the mix `m` with `(a/mix out)`.
2. Add every input with `admix` (use `doseq`, it is only for the side effect).
3. Mute the chosen ones with a single `toggle` call and a map you build from `muted`.
4. Return `out`, not the mix.
