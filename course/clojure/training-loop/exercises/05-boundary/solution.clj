(defn boundary [model n]
  (let [step (/ 1.0 (dec n))]
    (vec (for [j (range n)]
           (apply str (for [i (range n)]
                        (if (= 1 (predict model [(* i step) (- 1.0 (* j step))])) "#" ".")))))))
