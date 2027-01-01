**Tools:** `iterate`, `take-while`, `not=`, `vec`, `conj`, `concat`.

```clojure
(take-while #(not= 1 %) [4 2 1 5])        ; => (4 2)          stops at the first 1
(conj [4 2] 1)                            ; => [4 2 1]        conj adds at the END of a vector
```

## Steps

1. The endless sequence: `(iterate collatz n)`.
2. Keep the items before the first 1: `(take-while #(not= 1 %) ...)`.
3. Turn it into a vector, and put the 1 at the end: `(conj (vec ...) 1)`.
