Add the special form `(let [name value ...] body)`. Evaluate the values one after another, each in an environment that already holds the
earlier names, and then evaluate `body` in the final environment. Use `assoc` to extend the environment.
