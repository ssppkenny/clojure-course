**Tools:** `cons` calls `seq` on its collection argument, so it always returns a sequence, and a sequence no longer works
like a map. `conj` returns the same kind of collection it was given. For a map, `conj` takes a `[key value]` pair.

```clojure
(conj {:a 1} [:b 2])          ; => {:a 1, :b 2}
(map? (cons [:b 2] {:a 1}))   ; => false
```

## Steps

1. Run `(tagged {:name "lamp"})` and look at how the result prints.
2. A map prints with curly braces. This result prints with round parentheses, so it is a sequence.
3. Replace `cons` with the function that keeps the collection a map. Mind the argument order.
