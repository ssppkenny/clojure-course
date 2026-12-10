**Tools:** `(select-keys m [k ...])` keeps only those keys. `(get-in m [k1 k2] default)` follows a path into nested maps and
returns `default` when the path leads nowhere. `assoc` adds a key.

```clojure
(get-in {:a {:b 1}} [:a :b])         ; => 1
(get-in {} [:a :b] :missing)         ; => :missing
```

## Steps

1. Start from `(select-keys user [:name])`.
2. Get the email with `(get-in user [:contact :email] "none")`.
3. `assoc` it onto the result under `:email`.
