**Tools:** `clojure.string/lower-case`, `(re-seq #"[a-z]+" s)` for the words, `frequencies` for the counts. A map's entries
are `[key value]` pairs, so `(sort-by val > counts)` sorts them by count, largest first. `take` and `vec` finish the job.

```clojure
(frequencies [:a :b :a])          ; => {:a 2, :b 1}
(sort-by val > {:a 1 :b 3})       ; => ([:b 3] [:a 1])
```

## Steps

1. Lower-case the text, then find the words with `re-seq`.
2. Count them with `frequencies`.
3. Sort the entries with `(sort-by val >)`, take `n`, and make a vector. A `->>` pipeline reads well here.
