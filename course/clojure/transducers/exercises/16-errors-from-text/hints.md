**Tools:** `with-open`, `line-seq`, `into`, `comp`, `map`, `filter`, `keep`, `take`, `str/split`, `second`.

```clojure
(with-open [r (java.io.BufferedReader. (java.io.StringReader. "a\nb"))]
  (into [] (map str/upper-case) (line-seq r)))    ; => ["A" "B"]
(second ["ERROR"])                                ; => nil
```

## Steps

1. Open the reader: `(with-open [r (java.io.BufferedReader. (java.io.StringReader. text))] ...)`.
2. Inside, `(into [] steps (line-seq r))`.
3. The steps: `(comp (map #(str/split % #" " 2)) (filter #(= "ERROR" (first %))) (keep second) (take n))`.
