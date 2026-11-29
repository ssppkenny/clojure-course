**Tools:** `(memfn toUpperCase)` turns a method name into a real function. So does a function
literal that calls the method: `#(.toUpperCase %)`.

```clojure
(map (memfn length) ["a" "bcd"])     ; => (1 3)
(map #(.length %) ["a" "bcd"])       ; => (1 3)
```

## Steps

1. Run the code and read the error: Clojure cannot resolve `.toUpperCase` as a value.
2. Wrap the method call in a function: `#(.toUpperCase %)`.
3. Or use `(memfn toUpperCase)` in its place.
