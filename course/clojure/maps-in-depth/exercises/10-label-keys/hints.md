**Tools:** `update-keys`, `name`, `str/upper-case`, `comp` (or `fn`).

```clojure
(update-keys {:a 1} name)                          ; => {"a" 1}
(update-keys {:a 1} (fn [k] (str/upper-case (name k))))   ; => {"A" 1}
((comp str/upper-case name) :a)                    ; => "A"     comp: the last function runs first
```

## Steps

1. A function for one key: `name` first, then `str/upper-case`. `(comp str/upper-case name)` does both, or write `(fn [k] (str/upper-case (name k)))`.
2. `(update-keys m that-function)`.
