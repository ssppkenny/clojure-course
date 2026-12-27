Write `summary`. It takes a **trainer** (a map with `:epoch`, `:history` (a vector of numbers) and `:running?`) and returns a map with three keys:

- `:epochs`: the epoch count (`:epoch` of the trainer);
- `:accuracy`: the **last** number of `:history`, or `nil` if the history is empty;
- `:status`: `:training` if the trainer is running; otherwise `:converged` if the last accuracy is `1.0`; otherwise `:stopped`.

Nothing is stored: everything is **derived** from the trainer you are given.

```clojure example
(summary {:epoch 2 :history [0.5 0.75] :running? true})
; => {:epochs 2, :accuracy 0.75, :status :training}

(summary {:epoch 5 :history [0.25 0.5 0.75 0.5 1.0] :running? false})
; => {:epochs 5, :accuracy 1.0, :status :converged}

(summary {:epoch 0 :history [] :running? false})
; => {:epochs 0, :accuracy nil, :status :stopped}

(summary {:epoch 1 :history [0.5] :running? false})
; => {:epochs 1, :accuracy 0.5, :status :stopped}
```
