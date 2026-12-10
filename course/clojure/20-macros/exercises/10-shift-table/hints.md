**Tools:** A macro may return any value, not only a list; a map it returns is compiled as a map literal. Inside the macro,
`n` is the number itself, because a literal number is its own code. `(char 97)` is `\a`, and `(int \a)` is `97`.
`(mod 27 26)` is `1`. `(get m k default)` returns `default` when the key is missing.

```clojure
(zipmap [:a :b] [1 2])       ; => {:a 1, :b 2}
```

## Steps

1. The letters are `(map char (range 97 123))`.
2. The shifted letter for code `c` is `(char (+ 97 (mod (+ (- c 97) n) 26)))`.
3. In the macro, build the map with `zipmap` and return it. No syntax quote is needed.
4. For `rot13`: `(apply str (map #(get (shift-table 13) % %) s))`.
