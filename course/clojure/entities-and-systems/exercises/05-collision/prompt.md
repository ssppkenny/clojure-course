`overlap?` is defined (exercise 1). Write the system `collision-system`: it takes a world and `dt` (which it does not need) and returns the world after the shots have hit.

- Every bullet that overlaps an enemy is removed, and so is every enemy that a bullet overlaps.
- The `:score` grows by `10` for each enemy removed. An enemy that two bullets touch is removed and counted **once**.
- `:bullets` and `:enemies` stay **vectors** (in the same order, without the removed ones). If there are no hits, the world stays as it is.

```clojure example
(select-keys (collision-system (assoc world0 :bullets [{:x 5 :y 1 :w 1 :h 1}]) 1)
             [:bullets :enemies :score])
; => {:bullets [],
;     :enemies [{:x 10, :y 1, :w 1, :h 1} {:x 15, :y 1, :w 1, :h 1}],
;     :score 10}

(select-keys (collision-system (assoc world0 :bullets [{:x 5 :y 1 :w 1 :h 1} {:x 5 :y 1 :w 1 :h 1}]) 1)
             [:bullets :score])
; => {:bullets [], :score 10}

(select-keys (collision-system (assoc world0 :bullets [{:x 0 :y 5 :w 1 :h 1}]) 1)
             [:bullets :score])
; => {:bullets [{:x 0, :y 5, :w 1, :h 1}], :score 0}
```
