**Tools:** `update-in`, `-`.

```clojure
(update-in {:a {:n 10}} [:a :n] inc)       ; => {:a {:n 11}}
(update-in {:a {:n 10}} [:a :n] - 3)       ; => {:a {:n 7}}     (- 10 3), the old value first
(update-in {:a {:n 10}} [:a :n] + 3)       ; => {:a {:n 13}}
```

## Steps

1. The map is `user`, the path is `[:profile :age]`.
2. The function is `-`, and the extra argument is `years`.
3. `(update-in user [:profile :age] - years)`.
