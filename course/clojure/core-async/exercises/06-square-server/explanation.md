Channels carry **values**, and a value can be anything: a number, a map, even *another channel*. That gives processes a way to **ask a question and get an answer**, like a function call between processes: the request carries a channel on which to send the reply.

```clojure
;; a server: takes requests of the form {:name "..." :reply channel}
(defn greet-server [requests]
  (go (let [{:keys [name reply]} (<! requests)]
        (>! reply (str "Hello " name)))))

;; a client
(let [requests (chan 1)
      reply (chan 1)]
  (greet-server requests)
  (offer! requests {:name "Clojure" :reply reply})
  (a/<!! reply))                                    ; => "Hello Clojure"
```

Every request brings its own private reply channel, so many clients can use the same server at the same time without mixing up their answers. A reply channel usually has a buffer of 1, so the server doesn't have to wait for the client.

The request is an ordinary map, and you take it apart with the destructuring you already know (`{:keys [a reply]}`). The classic mistake is to put the answer on the **request** channel instead of the **reply** channel: the client then waits for ever.

In this task you write a server that squares numbers.
