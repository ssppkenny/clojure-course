**Tools:** `merge`, `defaults` (already defined).

```clojure
(merge {:a 1 :b 2} {:b 20})   ; => {:a 1, :b 20}    the second map wins
(merge {:a 1} nil)            ; => {:a 1}           nil counts as an empty map
```

## Steps

1. The map that must lose goes first, the map that must win goes last.
2. The user's choices must win, so `choices` goes last: `(merge defaults choices)`.
