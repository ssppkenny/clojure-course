**Tools:** `go-loop` is a loop inside `go`. `if-some` takes one branch for a
value and the other for `nil` (closed and empty).

```clojure
;; a similar process: count the values
(defn count-all [c]
  (go-loop [n 0]
    (if-some [v (<! c)]
      (recur (inc n))     ; got a value: continue
      n)))                ; closed: this is the result
```

## Steps

1. Decide what to remember between values: here, a total starting at 0.
2. For each value, `recur` with the new total.
3. When the channel is closed, return the total.
4. Return the `go-loop` itself, replacing `(chan)`.
