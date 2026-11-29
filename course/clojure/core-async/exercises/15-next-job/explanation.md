In [Timeouts](#05-take-or-late), `alts!` waited for the first of several channels. Two options change how it chooses:

- `:priority true`: when several channels are ready, take the **first one in the list**. Without it `alts!` picks a ready one at random, which is fair but not what you want when some channels matter more.
- `:default value`: if **nothing is ready right now**, don't wait. Return `[value :default]` immediately. The "channel" in that result is the keyword `:default`.

```clojure
(let [h (chan 1) l (chan 1)]
  (offer! l :low)
  (offer! h :high)
  [(a/<!! (go (first (alts! [h l] :priority true))))              ; => :high
   (a/<!! (go (first (alts! [(chan)] :default :nothing))))])      ; => :nothing, at once
```

(The `first` just picks the value out of the `[value channel]` pair.) A typical use: a worker that takes urgent jobs before ordinary ones, and does some housekeeping when there are no jobs at all.

`alts!` also works for **puts**: put `[ch value]` pairs in the list, and the result is `[true ch]` for the put that happened.

In this task you write `next-job`: return a channel that delivers `[:high job]` if the `high` channel has a job ready, otherwise `[:low job]` if `low` has one, otherwise `:none`, and it must never wait.
