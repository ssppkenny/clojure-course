`beat?` is defined. The **analysis state** is a map `{:history [] :beats 0 :beat? false}`: `:history` is a vector of recent energies, `:beats` counts the beats found so far, and `:beat?` says whether the last frame was a beat. Write `analyse`. It takes the state and a **spectrum** (a vector of numbers) and returns the new state.

- The **energy** of the frame is the **sum of the squares** of the numbers in the spectrum.
- The new `:beat?` is `(beat? history energy)`, with the **old** history (before this energy is added).
- The new `:beats` is the old one plus 1 if it is a beat, otherwise the same.
- The new `:history` is the old history with the energy added at the **end**, keeping only the **last 5** values.

```clojure example
(analyse {:history [] :beats 0 :beat? false} [1 1])
; => {:history [2], :beats 0, :beat? false}

(analyse {:history [1 1 1] :beats 2 :beat? false} [2 2])
; => {:history [1 1 1 8], :beats 3, :beat? true}

(analyse {:history [1 2 3 4 5] :beats 0 :beat? false} [3 4])
; => {:history [2 3 4 5 25], :beats 1, :beat? true}
```
