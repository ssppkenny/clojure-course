Processes need a way to say **"no more values are coming"**. That is `(close! c)`.

After a channel is closed:

- values that are already in its buffer can still be taken, in order;
- once it is empty, every take returns `nil`. This is why `nil` can't be a value: `nil` *means* "closed and empty";
- a put is refused: `>!` returns `false`.

```clojure
(a/<!! (go (let [c (chan 1)]
             (>! c 1)
             (close! c)
             [(<! c) (<! c)])))
;; => [1 nil]
```

**Consuming until the end.** Reading a channel until it is closed is a loop that stops on `nil`. `go-loop` is `go` plus `loop`, and `if-some` is like `if-let` but tests for "not `nil`", so that a value such as `false` still counts as a value:

```clojure
(defn count-all [c]
  (go-loop [n 0]
    (if-some [v (<! c)]
      (recur (inc n))     ; got a value: go round again
      n)))                ; closed: this is the answer
```

**The result comes back on a channel.** A `go-loop` is a `go`, so it returns a channel that will receive the loop's final value. `count-all` therefore returns *immediately*, with a channel. You take from it (`a/<!!` outside a go block, `<!` inside one) to get the answer. "Return a channel with the result" is a pattern you will meet in every task from here on.

In this task you sum the numbers on a channel, and the sum is the value the loop ends with.
