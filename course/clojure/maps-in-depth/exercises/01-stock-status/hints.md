**Tools:** `contains?`, `get`, `nil?`, `zero?`, `cond`.

```clojure
(contains? {:glue nil} :glue)     ; => true    the key is there
(contains? {} :glue)              ; => false
(get {:glue nil} :glue)           ; => nil     the value is nil
(zero? 0)                         ; => true
```

## Steps

1. First ask whether the key is there: `(contains? inv item)`. If it is not, the answer is `:unlisted`.
2. Take the count with `(get inv item)`. If it is `nil` or `0`, the answer is `:empty`.
3. Otherwise the answer is `:in-stock`. A `cond` with three branches says all of this in order.
