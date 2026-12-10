**Tools:** instead of calling the next function, return a function that would call it: `#(unlocked more)`.
`(trampoline f arg)` calls `f`, then keeps calling whatever function comes back until it gets a value that is not a
function. `letfn` defines local functions that can call each other.

```clojure
(trampoline (fn [] (fn [] :done)))   ; => :done
```

## Steps

1. In both functions, put `#` in front of the calls to the other state: `#(unlocked (rest events))` and so on.
2. The results `:locked` and `:unlocked` are keywords, not functions, so `trampoline` will stop there.
3. In `final-state`, call `(trampoline locked events)`.
