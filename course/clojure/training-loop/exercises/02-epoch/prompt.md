`learn-one` is defined: `(learn-one model lr [x target])` returns the **new model** after learning from **one example** (`lr` is the learning rate, a number). One pass over all the examples is called an **epoch**. Write `train-epoch`. It takes a model, the data and the learning rate `lr`, and returns the model after learning from **every** example once, **in order**, each one starting from the model that the one before it left (this is a `reduce`).

```clojure example
(train-epoch {:w [0 0] :b 0} AND 1)
; => {:w [1 1], :b 0}

(train-epoch {:w [0 0] :b 0} [] 1)
; => {:w [0 0], :b 0}

(train-epoch (train-epoch {:w [0 0] :b 0} AND 1) AND 1)
; => {:w [2 1], :b -1}
```
