(defn make-stock []
  {:items (atom {})})

(defn add-stock! [s item n]
  (swap! (:items s) update item (fnil + 0) n))

(defn stock [s]
  @(:items s))

(defn take-stock! [s item n]
  (let [[before after] (swap-vals! (:items s)
                                   (fn [m]
                                     (if (>= (get m item 0) n)
                                       (update m item - n)
                                       m)))]
    (if (= before after) :not-enough :ok)))
