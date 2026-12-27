Write `beat?`. It takes a **history** (a vector of numbers: the energies of the recent frames of sound) and the **energy** of the new frame (a number), and returns `true` or `false`.
It returns `true` only when **both** are true: the history has **at least 3** values, and the energy is **more than 1.3 times the average** of the history. Otherwise (too little history, or not loud enough) it returns `false`. The average is the sum divided by the count (use a double).

```clojure example
(beat? [1 1 1] 2)
; => true

(beat? [1 1] 10)
; => false

(beat? [1 1 1] 1.2)
; => false

(beat? [] 5)
; => false
```
