A **model** is a map `{:w [w1 w2] :b b}`: two weights and a bias. `(predict model x)` is defined: `x` is a vector of two numbers, and the answer is `1` or `0`. The **data** is a vector of **examples**; each example is a vector `[x target]`, for example `[[1 1] 1]`: the input `[1 1]` and the right answer `1`. `AND` is such a vector of four examples.
Write `accuracy`. It takes a model and the data and returns the **fraction** of the examples that the model gets right, as a **double**: the number of examples where `(predict model x)` equals the `target`, divided by the number of examples. 3 right out of 4 is `0.75`.

```clojure example
(accuracy {:w [1 1] :b -1.5} AND)
; => 1.0

(accuracy {:w [0 0] :b 0} AND)
; => 0.25

(accuracy {:w [1 1] :b -0.5} AND)
; => 0.5
```
