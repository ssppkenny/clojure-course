Write `all-rows`. It takes `fetch`, a **function** from a page number (`0`, `1`, `2`, ...) to a **vector of rows**. `(fetch 3)` is `[]` (empty) when there are no more pages. Return a **lazy sequence of all the rows** of all the pages, in order. A page must be fetched **only when the reader needs a row from it**, and not before.

The shape, with `lazy-seq` and a helper argument for the page number: `(fn [page] (lazy-seq (let [rows (fetch page)] (when (seq rows) (concat rows (next-page...))))))`. The recursive call is **inside `lazy-seq`**, so the next page is not fetched until somebody reads that far.

Be careful not to write `(mapcat fetch (range))`: `range` is chunked, so it would fetch 32 pages at the first read. The tests count the fetches.

```clojure example
(vec (all-rows (fn [n] (get [[1 2 3] [4 5 6] [7]] n []))))
; => [1 2 3 4 5 6 7]

(vec (take 5 (all-rows (fn [n] [n n]))))
; => [0 0 1 1 2]

(get [[1 2 3]] 5 [])
; => []
```
