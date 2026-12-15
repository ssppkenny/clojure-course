**Tools:** `for` with one name for each person over `(range 1 6)`, and `:when` conditions. A set can test "is this floor already
taken": `(#{1 2} 2)` is truthy. `abs` gives the distance between floors.

```clojure
(for [a (range 1 4), b (range 1 4) :when (not= a b)] [a b])
```

## Steps

1. Write one `for` with `baker`, `cooper`, `fletcher`, `miller` and `smith`.
2. After each name, add a `:when` for the rules about that person, and for floors already used.
3. "Next to" means `(= 1 (abs (- floor-a floor-b)))`.
4. Return the map of the five floors.
