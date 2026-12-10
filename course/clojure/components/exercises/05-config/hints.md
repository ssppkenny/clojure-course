**Tools:** `(merge-with f m1 m2 ...)` calls `f` on two values with the same key. Make `f` call `deep-merge` again when both
values are maps, and otherwise keep the second. `clojure.edn/read-string` reads the file. `cond->` adds `:port` only when
`"PORT"` is set.

```clojure
(merge-with (fn [a b] b) {:x 1} {:x 2})    ; => {:x 2}
```

## Steps

1. `(defn deep-merge [& maps] (apply merge-with (fn [a b] (if (and (map? a) (map? b)) (deep-merge a b) b)) maps))`.
2. In `load-config`, make `env-config` with `(cond-> {} (env "PORT") (assoc :port (parse-long (env "PORT"))))`.
3. Return `(deep-merge defaults (clojure.edn/read-string text) env-config)`.
