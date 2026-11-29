(def size (java.awt.Dimension. 10 20))

(defn area [d]
  (* (.-width d) (.-height d)))
