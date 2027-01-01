Write `rebatcher`. It takes a number `n` and returns a **transducer** (a step with no collection in it). The step receives **chunks** (vectors of items), and it produces **chunks of `n` items**. The last chunk may be shorter.

No loops, no channels, no `concat`: build it from two steps that you already know, joined with `comp`. The first step **joins the chunks into one stream of items**. The second **cuts the stream into groups of `n`**.

```clojure example
(into [] (rebatcher 3) [[1 2] [3] [4 5 6 7]])
; => [[1 2 3] [4 5 6] [7]]

(into [] (rebatcher 2) [[1] [2 3 4] [5]])
; => [[1 2] [3 4] [5]]
```

The checks also put your transducer on a channel, with `(chan 5 (rebatcher 2))`. Because it is a plain transducer, the same function works there without a change.
