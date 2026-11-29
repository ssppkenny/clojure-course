A normal channel hands each value to **one** taker: if two processes take from the same channel, they *share* the values. Often you want the opposite, that **every consumer sees every value**: a log writer and a metrics collector reading the same stream of events.

`mult` does that. Wrap the source channel in a `mult`, and `tap` one channel per consumer:

```clojure
(let [in (chan 10)
      m (a/mult in)
      c1 (chan 10)
      c2 (chan 10)]
  (a/tap m c1)
  (a/tap m c2)
  (offer! in :hello)
  (close! in)
  [(a/<!! c1) (a/<!! c2)])             ; => [:hello :hello]
```

Things to know:

- A mult waits until **every** tap has accepted a value before it takes the next one. One slow consumer slows all of them, so give each tap a small buffer.
- When the source closes, the taps are closed too. (Pass `false` as the third argument of `tap` to prevent that. `(a/untap m c)` removes a tap.)
- A tap only receives the values that are sent **after** it was added.

In this task you write `broadcast`: given a source channel and a number `n`, it returns `n` channels, each of which receives every value from the source.
