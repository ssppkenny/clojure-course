**Tools:** `first`, `filter`, `>`.

```clojure
(first (filter even? [1 3 4 6]))     ; => 4
(first (filter neg? [1 2]))          ; => nil
#(> % 10)                            ; a function: is the argument greater than 10?
```

## Steps

1. The test for one item: `#(> % n)`.
2. Keep only the items that pass: `(filter test xs)`.
3. Take the first: `(first ...)`.
