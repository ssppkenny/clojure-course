Define `plant-gen`, a generator of plant maps with exactly the keys `:name`, `:light` and `:height`. Names must be
**non-empty** alphanumeric strings, `:light` one of `"sun"`, `"shade"` and `"part-shade"`, and `:height` a number greater
than zero. Build it with `gen/hash-map`, `gen/such-that` and `gen/elements`.
