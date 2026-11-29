Write `sign-switch`, the same macro as before, but written with **syntax quoting**: a backquote for the template and `~` to
insert the arguments. Its expansion must be exactly
`(clojure.core/cond (clojure.core/neg? n) neg (clojure.core/zero? n) zero :else pos)` for the forms given.
