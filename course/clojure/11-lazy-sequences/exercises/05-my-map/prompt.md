Write `my-map`, a one-collection version of `map`, **without** using `map`, `for` or `doseq`. It must be lazy, so it works on
an infinite collection, and it must end when the input ends. Use `cons` and `lazy-seq`, and return `nil` for an empty
collection.
