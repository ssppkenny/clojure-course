Write `only-in-first`, which takes two vectors and returns the items that are in the first but not in the second, using
`diff` from the `clojure.data` namespace. `diff` returns a vector of three parts: only in the first, only in the second,
in both. `(only-in-first ["apple" "plum"] ["fig" "plum"])` is `["apple"]`.
