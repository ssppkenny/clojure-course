**Tools:** looking up a missing key gives `nil`, but so does a key whose value is `nil`, so a lookup can't tell them
apart. `contains?` asks only about the key.

```clojure
(:b {:a 1})                    ; => nil
(:b {:a 1 :b nil})             ; => nil   (same answer!)
(contains? {:a 1} :b)          ; => false
(contains? {:a 1 :b nil} :b)   ; => true
```

## Steps

1. Define `has-pot?` with one parameter.
2. Ask `contains?` whether the plant has the key `:pot`.
