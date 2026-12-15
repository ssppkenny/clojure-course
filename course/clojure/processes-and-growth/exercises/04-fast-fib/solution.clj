(def fast-fib
  (memoize (fn [n]
             (if (< n 2)
               n
               (+ (fast-fib (- n 1)) (fast-fib (- n 2)))))))
