**Tools:** keep a queue of `[position distance]` pairs, starting with `[[0 0] 0]`, and a set of positions already seen.
`loop` until the queue is empty. Take the front with `peek` and `pop`. Each time, add the unseen neighbours at distance plus
one, and mark them as seen. Because a queue is first in, first out, the first time you reach the goal is the shortest way.

```clojure
(conj clojure.lang.PersistentQueue/EMPTY [[0 0] 0])   ; a queue with one entry
```

## Steps

1. The goal is `[(dec (count grid)) (dec (count (first grid)))]`.
2. Loop with `queue` and `seen`. When the queue is empty, return `nil` (a `when-let` on `(peek queue)` does this).
3. If the front position is the goal, return its distance.
4. Otherwise find `fresh`, the neighbours not in `seen`, and `recur` with `(into (pop queue) (map #(vector % (inc dist)) fresh))` and `(into seen fresh)`.
