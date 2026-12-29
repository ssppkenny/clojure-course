**Tools:** `set/map-invert`, `get`.

```clojure
(set/map-invert {:r "red"})                    ; => {"red" :r}
(get {"red" :r} "red")                         ; => :r
(get {"red" :r} "pink")                        ; => nil
```

## Steps

1. Turn the map around: `(set/map-invert codes)`.
2. Look the colour up in it: `(get inverted colour)`. Remember: the map first.
