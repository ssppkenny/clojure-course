(defn tagged [item]
  (conj item [:tag :new]))

(tagged {:name "lamp"})
