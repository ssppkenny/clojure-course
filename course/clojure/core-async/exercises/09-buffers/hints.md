**Tools:** `(chan (a/sliding-buffer n))` and `(chan (a/dropping-buffer n))`.
`offer!` puts without waiting. `(a/<!! (a/into [] c))` collects a closed channel
into a vector.

```clojure
;; a similar function: everything that fits in a fixed buffer
(defn fits [n items]
  (let [c (chan n)]
    (doseq [x items] (offer! c x))
    (close! c)
    (a/<!! (a/into [] c))))
(fits 2 [1 2 3 4])   ; => [1 2]
```

## Steps

1. Make the channel with the right buffer: sliding for `last-n`, dropping for `first-n`.
2. Offer every item with `doseq`.
3. Close the channel, so collecting can finish.
4. Collect with `(a/<!! (a/into [] c))`.

The two functions differ in one word.
