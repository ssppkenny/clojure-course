**Tools:** `(int-array n)` makes an array of `n` zeros. `(aset arr i value)` sets position `i`. `dotimes` runs its body with
`i` from 0 up to `n`, not including `n`. Return the array itself at the end.

```clojure
(let [a (int-array 2)]
  (aset a 1 7)
  (vec a))         ; => [0 7]
```

## Steps

1. In a `let`, make `arr` with `(int-array n)`.
2. Fill it: `(dotimes [i n] (aset arr i (* i i)))`.
3. Return `arr`.
