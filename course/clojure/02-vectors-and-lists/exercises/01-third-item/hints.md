**Tools:** `nth` takes a collection and a **zero-based** index, and works on
vectors and lists. You could also combine `first` and `rest`.

```clojure
(nth ["x" "y" "z"] 0)       ; => "x"
(first (rest ["x" "y" "z"]))  ; => "y"
```

## Steps

1. Define `third-item` with one parameter.
2. Counting from zero, the third item has index 2.
3. Ask for it with `nth`.
