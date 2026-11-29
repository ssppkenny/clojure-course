(defmacro my-or [a b]
  `(let [v# ~a]
     (if v# v# ~b)))
