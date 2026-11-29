**Tools:** `conj` knows the strengths of both data structures: it adds to the
front of a list and to the end of a vector. `cons` also adds to the front, but
what it returns is a sequence, not a list. `list?` tells them apart.

```clojure
(list? (conj '(1 2) 0))   ; => true
(list? (cons 0 '(1 2)))   ; => false
```

## Steps

1. Define `push` with two parameters: the stack and the item.
2. Use the function that adds in the right place **and** gives back a list.
