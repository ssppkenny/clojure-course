**Tools:** `case` (with a last default expression), destructuring `[kind arg]`, `assoc`, `inc`, `dec`.

```clojure
(case :b :a 1 :b 2 99)        ; => 2
(case :zzz :a 1 :b 2 99)      ; => 99
(let [[kind arg] [:set-target 25]] [kind arg])    ; => [:set-target 25]
```

## Steps

1. Take the event apart in the argument list: `[state [kind arg]]`.
2. `(case kind :set-target ... :tick ... state)`: the last expression, the one without a key, is the default.
3. For `:tick` first compute `heating?` with `let`, then `assoc` both `:heating?` and the new `:temp`.
