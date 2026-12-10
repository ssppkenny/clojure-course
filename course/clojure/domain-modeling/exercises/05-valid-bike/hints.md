**Tools:** a set is a spec for "one of these". `(s/int-in 0 101)` is an integer from 0 up to, but not including, 101.
`s/valid?` checks, and `s/explain-data` describes what is wrong.

```clojure
(s/def :lamp/colour #{:red :green})
(s/valid? :lamp/colour :blue)     ; => false
```

## Steps

1. `(s/def :bike/model #{:city :cargo :e-bike})` and `(s/def :bike/battery (s/int-in 0 101))`.
2. `(s/def :bike/bike (s/keys :req-un [:bike/model :bike/battery]))`.
3. In `make-bike`, build the map in a `let`, check it with `s/valid?`, throw if it fails, and return it otherwise.
