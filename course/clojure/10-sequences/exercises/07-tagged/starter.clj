(defn tagged [item]
  (cons [:tag :new] item))

(tagged {:name "lamp"})
