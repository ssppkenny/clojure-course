**Tools:** `=`, `if`, vectors of vectors.

```clojure
(if (= 1 1) [] [[:heater :on]])        ; => []
```

## Steps

1. Compare `(:heating? old)` and `(:heating? new)`.
2. If they are equal, return `[]`.
3. Otherwise return one command; its second word is `:on` if the new `:heating?` is true and `:off` if not.
