A **component** is a map of two pure functions: `:query` takes the component's parameters and returns a vector of **queries** (what data it needs), and `:render` takes the parameters and a **data map** and returns the drawing. Two components, `user-card` and `total-card`, are already defined.

Write `(render-all items fetch)`. `items` is a vector of `[component params]` pairs. `fetch` is a function that takes **a vector of queries** and returns **a map from query to value** (this is the only function that waits: a database, the network).

`render-all` must:
1. collect the queries of **all** the items, in order, **without repeats**,
2. call `fetch` **once** with them,
3. return a vector with the `:render` result of every item, given its own params and the data.

This is what a framework does for the components: each one stays synchronous and pure, and the framework does one bulk request.

```clojure example
(render-all [[user-card {:id 1}] [user-card {:id 2}]]
            (fn [qs] {[:user 1] "Ann" [:user 2] "Bob"}))
; => [[:p "Ann"] [:p "Bob"]]
```
