(deftype Bag [counts]
  clojure.lang.Counted
  (count [_] (apply + 0 (vals counts)))
  clojure.lang.ILookup
  (valAt [_ item] (get counts item 0))
  (valAt [_ item default] (get counts item default))
  clojure.lang.Seqable
  (seq [_] (seq (mapcat (fn [[item n]] (repeat n item)) counts))))
