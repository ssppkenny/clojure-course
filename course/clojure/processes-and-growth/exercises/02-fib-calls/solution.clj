(defn fib-calls [n]
  (if (< n 2)
    1
    (+ 1 (fib-calls (- n 1)) (fib-calls (- n 2)))))
