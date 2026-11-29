core.async is a library for programs made of independent **processes** that talk to each other by passing values through **channels**, instead of sharing and changing the same data. A channel is like a conveyor belt: one process puts a value on it, another takes it off, and values come out in the order they went in.

**Making a channel.** `(chan)` makes an *unbuffered* channel: a put can only finish when somebody takes the value. `(chan 2)` has a **buffer** with room for two values, so two puts can finish without anybody waiting.

**Looking at a channel without waiting.** The simplest operations never wait at all:

- `(offer! c v)` puts `v` on `c` if that can be done *right now*. It returns `true` when the value was accepted and `nil` when it was refused because the buffer is full (it returns `false` if the channel has been closed).
- `(poll! c)` takes a value if one is there *right now*, and returns `nil` if there is none.

```clojure
(let [c (chan 2)]
  [(offer! c :a) (offer! c :b) (offer! c :c)    ; the third doesn't fit
   (poll! c) (poll! c) (poll! c)])              ; first in, first out
;; => [true true nil :a :b nil]
```

**Run shows only the value of the last expression**, so put what you want to see in a vector, as above.

**Two rules to remember.** Values come out in the order they went in. And you can **never put `nil` on a channel**: `nil` is how a take says "nothing here", so `(offer! c nil)` throws `Can't put nil on channel`.

In this task a channel has less room than you have items. Some `offer!`s will be accepted and some refused, and you must report the ones that were refused.
