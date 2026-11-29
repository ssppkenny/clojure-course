`a/merge` combines several inputs into one output, once and for all. A **mix** does the same, but you can **change the inputs while it runs**, like a mixing desk:

```clojure
(let [out (chan 10)
      m (a/mix out)
      a1 (chan 5)
      b1 (chan 5)]
  (a/admix m a1)                       ; add an input
  (a/admix m b1)
  (offer! a1 :from-a)
  (offer! b1 :from-b)
  (set [(a/<!! out) (a/<!! out)]))     ; => #{:from-a :from-b}
```

The other operations are `(a/toggle m {in-2 {:mute true}})` to change the state of an input, and `(a/unmix m in-1)` to remove one. The state flags are:

- `:mute`: the input is still read, but its values are **thrown away**.
- `:pause`: the input is **not read**, so its values wait on their channel.
- `:solo`: only soloed inputs are heard.

Two things to remember. A mix never closes `out` by itself, even when all its inputs have closed. And changes made with `toggle` are applied by the mix's own process, so they take a moment to take effect.

In this task you write `mixer`: given a collection of input channels and a collection of channels to mute, it returns the output channel (buffer 10) of a mix with all the inputs added and the chosen ones muted.
