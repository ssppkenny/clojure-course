**Tools:** `reduce`, `reverse`, `:enter` and `:leave` as functions that look into a map (they return `nil` when missing), `if-let`.

```clojure
(:enter {:leave inc})                    ; => nil    missing
(reduce (fn [c f] (f c)) 0 [inc inc])   ; => 2      threading a value through functions
```

## Steps

1. Going down: `reduce` over `chain`, and for each interceptor apply its `:enter` to the context if it has one, else keep the context.
2. Going up: the same with `:leave`, but over `(reverse chain)`, starting from the result of step 1.
