`offer!` and `poll!` never wait, which is rarely what you want between two processes. A consumer usually has to **wait for a value to show up**, and a producer has to wait for room. Waiting is what `go` blocks are for.

**`go` starts a process.** `(go body)` runs `body` as a lightweight process and returns **at once**, with a channel that will receive the value of the body when it finishes. Inside a `go` block you can use two operations that *wait*:

- `(<! c)` takes a value from `c`, waiting until there is one. It is an expression: its value is whatever was taken.
- `(>! c v)` puts `v` on `c`, waiting until there is room (on an unbuffered channel, until another process takes it).

```clojure
(def c (chan))
(go (>! c 42))          ; this process waits for somebody to take 42
(a/<!! c)               ; => 42
```

`<!` and `>!` work **only inside a `go` block**. Anywhere else the compiler complains `<! used not in (go ...) block`. From outside you can use their blocking twins, `a/<!!` and `a/>!!`, as in the last line, to look at what the processes did. (Task 8 explains the difference.)

**Why not simply use threads?** A go block doesn't hold on to an operating-system thread while it waits. It *parks*: it steps aside and lets another process use the thread. That is why a program can have thousands of go blocks.

**A conversation has two sides.** A go block that takes a value must be matched by another process that puts one, and the other way round. In this task you write the middle of a conversation: take one number from `in`, compute with it, and put the answer on `out`.
