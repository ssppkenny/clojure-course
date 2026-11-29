`mult` sends everything to everyone. More often each consumer cares about only **some** of the values: the click handler wants clicks, the keyboard handler wants key presses. `pub` and `sub` **route** values by **topic**.

You give `pub` a function that computes a topic from each value. Then channels `sub`scribe to the topics they want:

```clojure
(let [in (chan 10)
      p (a/pub in :type)                  ; the topic of a value is its :type
      clicks (chan 10)]
  (a/sub p :click clicks)
  (offer! in {:type :click :x 1})
  (offer! in {:type :key :k "a"})         ; nobody subscribed to :key: dropped
  (close! in)
  (a/<!! (a/into [] clicks)))             ; => [{:type :click, :x 1}]
```

Notes:

- A value whose topic has **no subscribers is dropped**.
- Several channels can subscribe to the same topic. Each gets a copy.
- Closing the source closes the subscribed channels. (`(a/unsub p topic ch)` unsubscribes one.)

Think of it as a `mult` per topic: everybody who wants `:click` sees every click, and nobody else does.

In this task you write `split-by-type`: given a source channel of maps like `{:type :a :n 1}` and a collection of types, it returns a map from each type to a channel that receives only the values of that type.
