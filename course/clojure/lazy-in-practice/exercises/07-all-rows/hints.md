**Tools:** `lazy-seq`, `concat`, `seq`, `when`, `inc`, a function with two arities (or `letfn`).

```clojure
(defn countdown [n]
  (lazy-seq (when (pos? n) (cons n (countdown (dec n))))))
(countdown 3)                        ; => (3 2 1)
(concat [1 2] [3])                   ; => (1 2 3)
```

## Steps

1. A helper that takes the page number: `(defn all-rows ([fetch] (all-rows fetch 0)) ([fetch page] ...))`.
2. The two-argument body: `(lazy-seq (let [rows (fetch page)] (when (seq rows) ...)))`.
3. Inside the `when`: `(concat rows (all-rows fetch (inc page)))`.
