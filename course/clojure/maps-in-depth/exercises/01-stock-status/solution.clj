(defn stock-status [inv item]
  (let [n (get inv item)]
    (cond
      (not (contains? inv item)) :unlisted
      (or (nil? n) (zero? n))    :empty
      :else                      :in-stock)))
