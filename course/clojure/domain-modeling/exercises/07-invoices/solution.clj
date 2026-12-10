(defmulti ride-cost (fn [rider bike minutes] [(:plan rider) (:model bike)]))
(defmethod ride-cost [:casual :city] [_ _ minutes] (+ 100 (* 15 minutes)))
(defmethod ride-cost [:member :city] [_ _ minutes] (* 10 minutes))
(defmethod ride-cost :default [_ _ minutes] (+ 200 (* 25 minutes)))

(defn invoices [riders bikes rentals]
  (reduce (fn [totals r]
            (let [rider (riders (:rider r))
                  bike (bikes (:bike r))]
              (update totals (:name rider) (fnil + 0) (ride-cost rider bike (:minutes r)))))
          {}
          rentals))
