**Tools:** `(alts! [a b] :priority true :default x)` inside a `go` block.
Compare the returned port with `=`, as in the Timeouts task.

```clojure
;; a similar function: prefer the left channel, or say :empty
(defn left-first [left right]
  (go (let [[v port] (alts! [left right] :priority true :default :empty)]
        (cond (= port left)  [:left v]
              (= port right) [:right v]
              :else          :empty))))
```

## Steps

1. Return a `go` block.
2. Call `alts!` on `[high low]` with `:priority true` and `:default :none`.
3. Destructure the result as `[v port]`.
4. If `port` is `high` return `[:high v]`, if it is `low` return `[:low v]`, otherwise `:none`.
