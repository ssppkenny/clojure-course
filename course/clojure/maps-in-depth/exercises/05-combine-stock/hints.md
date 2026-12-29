**Tools:** `merge-with`, `+`.

```clojure
(merge-with + {:a 1 :b 2} {:b 10 :c 3})  ; => {:a 1, :b 12, :c 3}
(merge-with - {:a 10} {:a 3})            ; => {:a 7}     the function gets (old new)
```

## Steps

1. `merge-with` is called for a key that both maps have. It gets the two values and returns the one to keep.
2. You want the sum, so the function is `+`.
3. `(merge-with + a b)`.
