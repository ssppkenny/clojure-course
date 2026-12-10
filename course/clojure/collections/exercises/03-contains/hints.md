**Tools:** `contains?` asks whether a collection has a **key**. A vector's keys are its positions 0, 1, 2 and so on, so on a
vector `contains?` checks positions, not values. On a **set** the keys are the values themselves.

```clojure
(contains? [:a :b] 0)      ; => true (there is a position 0)
(contains? #{:a :b} :a)    ; => true
```

## Steps

1. Try `(contains? allowed 1)` to see what the vector is being asked.
2. Change `allowed` from a vector to a set: `#{"red" "green" "blue"}`.
3. The function itself can stay as it is.
