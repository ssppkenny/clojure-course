**Tools:** `(map f coll)` applies `f` to every item. A keyword works as a function. `(comp f g)` makes a function that
applies `g` first and then `f`.

```clojure
(map (comp inc count) ["a" "bb"])     ; => (2 3)
```

## Steps

1. Define `name-lengths` with one parameter, `plants`.
2. The function to map is `(comp count :name)`: first `:name`, then `count`.
3. Call `map` with that function and `plants`.
