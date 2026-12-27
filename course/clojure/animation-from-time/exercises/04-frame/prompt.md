`scale-fns` is defined (see the last exercise). Write two functions.

**`tile-scale`** takes a `mode` (a keyword), a time `t`, a `tile` (a map with `:cx` and `:cy`) and the `mouse` (a vector `[mx my]`). It finds the function of that mode in `scale-fns`, calls it with `t`, `tile` and `mouse`, and returns the number. A mode that is not in `scale-fns` acts like `:static`.

**`frame`** takes a `mode`, a time `t`, a **vector of tiles** and the `mouse`. It returns a **vector of numbers**: the scale of every tile (with `tile-scale`), in the same order as the tiles.

```clojure example
(tile-scale :horizontal 0.0 {:cx 15.0 :cy 5.0} [5.0 0.0])
; => 0.5792645075960517

(tile-scale :nope 0.0 {:cx 15.0 :cy 5.0} [5.0 0.0])
; => 1.0

(frame :horizontal 0.0 [{:cx 5.0 :cy 5.0} {:cx 15.0 :cy 5.0}] [5.0 0.0])
; => [1.0 0.5792645075960517]
```
