**Tools:** `binding` gives a dynamic var a temporary value, **in the current thread only**. Inside a new thread, do the
`binding` there. A promise carries the answer back to the caller.

```clojure
(def ^:dynamic *light* :off)
(let [p (promise)]
  (.start (Thread. #(binding [*light* :on] (deliver p *light*))))
  [@p *light*])                  ; => [:on :off]
```

## Steps

1. Define `mood-in-thread` with one parameter, `mood`.
2. Make a promise `result`. Start a thread whose function does `(binding [*mood* mood] (deliver result *mood*))`.
3. Return `@result`.
