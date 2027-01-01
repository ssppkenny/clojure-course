**Tools:** `def`, `comp`, `map`, `remove`, `str/trim`, `str/blank?`, `str/lower-case`.

```clojure
(def shout (comp (map str/trim) (map str/upper-case)))
(into [] shout [" a " "b"])                     ; => ["A" "B"]
(into [] (remove str/blank?) ["a" " " ""])      ; => ["a"]
```

## Steps

1. `(def clean (comp step1 step2 step3))`.
2. Step 1 is `(map str/trim)`, step 2 is `(remove str/blank?)`, step 3 is `(map str/lower-case)`.
3. Remember: in `comp` of steps, the first one listed runs first.
